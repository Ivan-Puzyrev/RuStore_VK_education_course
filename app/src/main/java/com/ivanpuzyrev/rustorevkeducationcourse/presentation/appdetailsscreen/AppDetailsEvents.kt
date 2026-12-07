package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen

sealed interface AppDetailsEvents {
    data class Installed(val appName: String): AppDetailsEvents
    data object LogoClicked: AppDetailsEvents
}