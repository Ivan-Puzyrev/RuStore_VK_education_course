package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen

import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppDetails
import com.ivanpuzyrev.rustorevkeducationcourse.domain.App
import com.ivanpuzyrev.rustorevkeducationcourse.domain.DataError

sealed interface AppDetailsState {
    data object Initial: AppDetailsState
    data class Error(val error: DataError) : AppDetailsState
    data class Content(
        val appDetails: AppDetails,
        val showCaseAppDetails: List<App>,
        val installationProgress: Int? = null,
        val isScreenshotFullscreenMode: ScreenshotFullscreenModeState = ScreenshotFullscreenModeState.NotActive
    ) : AppDetailsState
}

sealed interface ScreenshotFullscreenModeState {
    data object NotActive: ScreenshotFullscreenModeState
    data class Active(val initialPage: Int = 0): ScreenshotFullscreenModeState
}