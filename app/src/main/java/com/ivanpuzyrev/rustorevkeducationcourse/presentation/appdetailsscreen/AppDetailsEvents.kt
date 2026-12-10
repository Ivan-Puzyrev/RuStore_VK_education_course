package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen

sealed interface AppDetailsEvents {
    data class Installed(val appName: String): AppDetailsEvents
    data class ShareApp(val appName: String): AppDetailsEvents
}