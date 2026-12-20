package com.edufy.mujian

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.edufy.mujian.ui.MujianRoot
import com.edufy.mujian.ui.theme.MujianTheme

class MainActivity : ComponentActivity() {

    /**
     * 桌面小组件点击“打开幕间”时带过来的目标 Tab。
     * 处于前台时通过 singleTop + onNewIntent 更新，切到片库。
     */
    private val requestedTab = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        requestedTab.value = intent?.getStringExtra(EXTRA_OPEN_TAB)
        setContent {
            MujianTheme {
                MujianRoot(
                    openTab = requestedTab.value,
                    onOpenTabHandled = { requestedTab.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_OPEN_TAB)?.let { requestedTab.value = it }
    }

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
    }
}
