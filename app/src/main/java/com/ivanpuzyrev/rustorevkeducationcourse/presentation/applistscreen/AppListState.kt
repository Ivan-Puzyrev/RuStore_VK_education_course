package com.ivanpuzyrev.rustorevkeducationcourse.presentation.applistscreen

import com.ivanpuzyrev.rustorevkeducationcourse.domain.App
import com.ivanpuzyrev.rustorevkeducationcourse.domain.DataError

sealed interface AppListState {
    data object Initial: AppListState
    data object Loading: AppListState
    data class Error(val error: DataError): AppListState
    data class Content(val apps: List<App>, val isWishlistMode: Boolean = false): AppListState
}