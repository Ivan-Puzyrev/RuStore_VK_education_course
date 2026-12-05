package com.ivanpuzyrev.rustorevkeducationcourse.presentation.applistscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppRepository
import com.ivanpuzyrev.rustorevkeducationcourse.domain.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppListViewModel @Inject constructor(val appRepository: AppRepository) : ViewModel() {

    private val _state = MutableStateFlow<AppListState>(AppListState.Initial)
    val state = _state.asStateFlow()

    private val isWihListMode = MutableStateFlow(false)

    private val _events = Channel<AppListEvent>()
    val events = _events.receiveAsFlow()

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            _state.update { AppListState.Loading }
            combine(isWihListMode, appRepository.getApps()) {
                isWihListMode, appsResult ->
                _state.update {
                    when (appsResult) {
                        is Result.Failure -> AppListState.Error((appsResult.error))
                        is Result.Success -> {
                            val appList = if (isWihListMode) appsResult.data.filter { it.appDetails?.isInWishlist == true } else appsResult.data
                            AppListState.Content(appList, isWihListMode)
                        }
                    }
                }
            }.launchIn(viewModelScope)
        }
    }

    fun toggleWishListMode() {
        isWihListMode.update { !it }
    }

    fun clickLogo() {
        _events.trySend(AppListEvent.LogoClicked)
    }
}