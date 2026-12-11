package com.ivanpuzyrev.rustorevkeducationcourse.presentation.applistscreen

sealed interface AppListEvents {
    data object Error: AppListEvents
    data object AppsDownloaded: AppListEvents
}