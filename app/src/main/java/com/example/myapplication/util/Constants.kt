package com.example.myapplication.util

object Constants {
    const val PAGE_SIZE = 20
    const val SIMULATION_INTERVAL = 5000L // 5秒
    const val NETWORK_TIMEOUT = 5000L // 5秒超时
    const val SEARCH_DEBOUNCE = 300L // 搜索防抖

    // SharedPreferences Keys
    const val PREFS_NAME = "douyin_messages_prefs"
    const val KEY_LAST_SYNC_TIME = "last_sync_time"
    const val KEY_CLOUD_SYNC_ENABLED = "cloud_sync_enabled"
}