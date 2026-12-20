package com.edufy.mujian.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val STUDENT_NAME = "鲁佳城"
const val STUDENT_ID = "202405100114"

fun formatMinutes(minutes: Int): String {
    return if (minutes >= 60) String.format(Locale.US, "%.1f 小时", minutes / 60.0) else "$minutes 分钟"
}

fun formatDateTime(timestamp: Long): String {
    if (timestamp <= 0L) return ""
    return SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}
