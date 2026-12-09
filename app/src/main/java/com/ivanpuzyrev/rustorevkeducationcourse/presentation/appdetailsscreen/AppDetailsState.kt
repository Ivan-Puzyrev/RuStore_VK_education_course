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
        val isFullscreenScreenshotMode: Int = -1
    ) : AppDetailsState
}