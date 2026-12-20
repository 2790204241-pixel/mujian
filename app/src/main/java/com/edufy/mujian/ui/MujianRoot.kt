package com.edufy.mujian.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.edufy.mujian.ui.detail.DetailScreen
import com.edufy.mujian.ui.home.HomeScreen
import com.edufy.mujian.ui.library.LibraryScreen
import com.edufy.mujian.ui.player.FilmPlayerScreen
import com.edufy.mujian.ui.profile.ProfileScreen
import com.edufy.mujian.ui.search.SearchScreen
import com.edufy.mujian.ui.theme.Gold
import com.edufy.mujian.ui.theme.Ink
import com.edufy.mujian.ui.theme.Ink2
import com.edufy.mujian.ui.theme.TextSub

data class TabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun MujianRoot(
    openTab: String? = null,
    onOpenTabHandled: () -> Unit = {}
) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val tabs = remember {
        listOf(
            TabItem("home", "发现", Icons.Filled.Home),
            TabItem("search", "搜索", Icons.Filled.Search),
            TabItem("library", "片库", Icons.Filled.Favorite),
            TabItem("profile", "我的", Icons.Filled.Person)
        )
    }
    val showBar = tabs.any { it.route == currentRoute }

    // 伴生小组件 / 外部入口：请求打开某个一级 Tab（例如小组件点击进入片库）
    LaunchedEffect(openTab) {
        if (openTab != null) {
            if (openTab in tabs.map { it.route } && currentRoute != openTab) {
                nav.navigateTop(openTab)
            }
            onOpenTabHandled()
        }
    }

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            if (showBar) {
                NavigationBar(
                    containerColor = Ink2,
                    tonalElevation = 0.dp
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) nav.navigateTop(tab.route)
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Gold,
                                selectedTextColor = Gold,
                                indicatorColor = Color(0x33E9B44C),
                                unselectedIconColor = TextSub,
                                unselectedTextColor = TextSub
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") {
                HomeScreen(
                    onOpen = { id -> nav.navigate("detail/$id") },
                    onSearch = { nav.navigateTop("search") },
                    onLibrary = { nav.navigateTop("library") },
                    onFilm = { filmId -> nav.navigate("player/$filmId") }
                )
            }
            composable("search") {
                SearchScreen(
                    onBack = {
                        if (!nav.popBackStack()) nav.navigateTop("home")
                    },
                    onOpen = { id -> nav.navigate("detail/$id") }
                )
            }
            composable("library") {
                LibraryScreen(
                    onOpen = { id -> nav.navigate("detail/$id") },
                    onExplore = { nav.navigateTop("home") }
                )
            }
            composable("profile") {
                ProfileScreen()
            }
            composable(
                route = "detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                DetailScreen(
                    id = entry.arguments?.getInt("id") ?: 0,
                    onBack = { nav.popBackStack() }
                )
            }
            composable(
                route = "player/{filmId}",
                arguments = listOf(navArgument("filmId") { type = NavType.StringType })
            ) { entry ->
                FilmPlayerScreen(
                    filmId = entry.arguments?.getString("filmId") ?: "",
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}

private fun NavHostController.navigateTop(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
