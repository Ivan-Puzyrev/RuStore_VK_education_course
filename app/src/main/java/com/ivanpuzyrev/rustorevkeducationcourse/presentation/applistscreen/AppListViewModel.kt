package com.ivanpuzyrev.rustorevkeducationcourse.presentation.applistscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppRepository
import com.ivanpuzyrev.rustorevkeducationcourse.domain.DataError
import com.ivanpuzyrev.rustorevkeducationcourse.domain.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppListViewModel @Inject constructor(val appRepository: AppRepository) : ViewModel() {

    private val _state = MutableStateFlow<AppListState>(AppListState.Initial)
    val state = _state.asStateFlow()

    private val isWihListModeFlow = MutableStateFlow(false)

    private val _events = Channel<AppListEvent>()
    val events = _events.receiveAsFlow()

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            try {
                _state.update { AppListState.Loading }
                val appsFlow = appRepository.getApps()
                combine(isWihListModeFlow, appsFlow) { isWihListMode, apps ->
                    _state.update { currentState ->
                        if (apps.isEmpty() || apps.any { it.appDetails == null }) {
                            val downloadAppsResult = appRepository.downloadApps()
                            if (downloadAppsResult is Result.Failure) {
                                AppListState.Error(downloadAppsResult.error)
                            } else currentState
                        } else {
                            val filteredList =
                                if (isWihListMode) apps.filter { it.appDetails?.isInWishlist == true } else apps
                            AppListState.Content(filteredList, isWihListMode)
                        }
                    }
                }.launchIn(viewModelScope)
            } catch (_: Exception) {
                _state.update { AppListState.Error(DataError.DataBase) }
            }
        }
    }

    fun toggleWishListMode() {
        isWihListModeFlow.update { !it }
    }

    fun clickLogo() {
        _events.trySend(AppListEvent.LogoClicked)
    }
}