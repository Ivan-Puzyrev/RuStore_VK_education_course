package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppRepository
import com.ivanpuzyrev.rustorevkeducationcourse.domain.DataError
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@HiltViewModel(assistedFactory = AppDetailsViewModel.Factory::class)
class AppDetailsViewModel @AssistedInject constructor(
    @Assisted val appId: String,
    val appRepository: AppRepository
) : ViewModel() {

    private val initialApp = appRepository.getAppDetailsById(appId)
    private val showCaseApps = appRepository.getShowcaseApps(appId)

    private val _state =
        MutableStateFlow<AppDetailsState>(AppDetailsState.Content(initialApp, showCaseApps))
    val state = _state.asStateFlow()

    private val _events = Channel<AppDetailsEvents>()
    val events = _events.receiveAsFlow()

    private var installJob: Job? = null

    init {
        loadApp(appId)
    }

    fun toggleWishlistStatus() {
        viewModelScope.launch {
            appRepository.toggleWishlistStatus(appId)
        }
    }

    fun loadApp(appId: String) {
        viewModelScope.launch {
            delay(1.seconds)
            try {
                appRepository.getAppDetailsFlowById(appId).collect { appDetails ->
                    _state.update {
                        (it as AppDetailsState.Content).copy(appDetails = appDetails)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.update { AppDetailsState.Error(DataError.DataBase) }
            }
        }
    }

    fun onInstallClick() {
        val currentState = _state.value
        if (currentState !is AppDetailsState.Content) return

        installJob?.cancel()
        _state.update { (it as AppDetailsState.Content).copy(installationProgress = null) }

        if (currentState.appDetails.isInstalled) {
            viewModelScope.launch { appRepository.deinstallApp(appId) }
        } else if (currentState.installationProgress == null) {
            installJob = viewModelScope.launch {
                appRepository.installApp(appId).collect { progress ->
                    _state.update {
                        (it as AppDetailsState.Content).copy(installationProgress = if (progress == 100) null else progress)
                    }
                }
            }
        }
    }

    fun closeFullscreenScreenshotMode() {
        _state.update { (it as AppDetailsState.Content).copy(isFullscreenScreenshotMode = -1) }
    }

    fun openFullscreenScreenshotMode(initialPage: Int) {
        _state.update { (it as AppDetailsState.Content).copy(isFullscreenScreenshotMode = initialPage) }
    }

    @AssistedFactory
    interface Factory {
        fun create(@Assisted appId: String): AppDetailsViewModel
    }
}