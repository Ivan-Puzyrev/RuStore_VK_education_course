package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivanpuzyrev.rustorevkeducationcourse.R
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppRepository
import com.ivanpuzyrev.rustorevkeducationcourse.domain.DataError
import com.ivanpuzyrev.rustorevkeducationcourse.domain.Result
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = AppDetailsViewModel.Factory::class)
class AppDetailsViewModel @AssistedInject constructor(
    @Assisted val appId: String,
    val appRepository: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Initial)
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
            try {
                val showCaseApps = appRepository.getShowcaseApps(appId)
                appRepository.getAppDetailsById(appId).collect { appDetails ->
                    _state.update { if (it is AppDetailsState.Content) it.copy(appDetails = appDetails) else AppDetailsState.Content(appDetails, showCaseApps) }
                }
            } catch (_: Exception) {
                _state.update { AppDetailsState.Error(DataError.DataBase) }
            }
        }
    }

    fun onInstallClick() {
        if (_state.value !is AppDetailsState.Content) return

        when ((_state.value as AppDetailsState.Content).installState) {
            InstallState.Installed -> _state.update {
                (_state.value as AppDetailsState.Content).copy(
                    installState = InstallState.NotInstalled
                )
            }

            is InstallState.Installing -> {
                installJob?.cancel()
                _state.update { (_state.value as AppDetailsState.Content).copy(installState = InstallState.NotInstalled) }
            }

            InstallState.NotInstalled -> {
                installJob = viewModelScope.launch {
                    appRepository.installApp().collect { progress ->
                        if (progress != 100) {
                            _state.update {
                                (_state.value as AppDetailsState.Content).copy(
                                    installState = InstallState.Installing(
                                        progress
                                    )
                                )
                            }
                        } else {
                            _state.update {
                                _events.trySend(AppDetailsEvents.Installed((_state.value as AppDetailsState.Content).appDetails.title))
                                (_state.value as AppDetailsState.Content).copy(
                                    installState = InstallState.Installed
                                )

                            }
                        }
                    }
                }
            }
        }
    }


    @AssistedFactory
    interface Factory {
        fun create(@Assisted appId: String): AppDetailsViewModel
    }
}