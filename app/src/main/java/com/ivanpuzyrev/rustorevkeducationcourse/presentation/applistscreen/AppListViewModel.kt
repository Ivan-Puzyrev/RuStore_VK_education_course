package com.ivanpuzyrev.rustorevkeducationcourse.presentation.applistscreen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivanpuzyrev.rustorevkeducationcourse.domain.AppRepository
import com.ivanpuzyrev.rustorevkeducationcourse.domain.DataError
import com.ivanpuzyrev.rustorevkeducationcourse.domain.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class AppListViewModel @Inject constructor(val appRepository: AppRepository) : ViewModel() {

    private val _state = MutableStateFlow<AppListState>(AppListState.Initial)
    val state = _state.asStateFlow()

    private val isWihListModeFlow = MutableStateFlow(false)
    private val searchQueryFlow = MutableStateFlow("")
    private val sortingFlow = MutableStateFlow(SortingStatus.NOT_SORTED)

    private val _events = Channel<AppListEvent>()
    val events = _events.receiveAsFlow()

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            _state.update { AppListState.Loading }
            val appsFlow = appRepository.getApps()
            val appsList = appsFlow.first()
            if (appsList.isEmpty() || appsList.any { it.appDetails == null }) {
                val downloadAppsResult = appRepository.downloadApps()
                if (downloadAppsResult is Result.Failure) {
                    _state.update { AppListState.Error(downloadAppsResult.error) }
                }
            }
            combine(
                isWihListModeFlow,
                appsFlow,
                searchQueryFlow,
                sortingFlow
            ) { isWihListMode, apps, searchQuery, sorting ->
                _state.update {
                    val filteredList =
                        if (isWihListMode) apps.filter {
                            it.appDetails?.isInWishlist == true && it.title.lowercase()
                                .contains(searchQuery)
                        } else apps.filter { it.title.lowercase().contains(searchQuery) }
                    val sortedList = when (sorting) {
                        SortingStatus.NOT_SORTED -> filteredList
                        SortingStatus.ASCENDING_SORTED -> filteredList.sortedBy { it.title }
                        SortingStatus.DESCENDING_SORTED -> filteredList.sortedByDescending { it.title }
                    }
                    AppListState.Content(apps = sortedList, isWishlistMode = isWihListMode, sortingStatus = sorting)
                }
            }.catch {
                Log.d("AppList", it.message.toString())
                _state.update { AppListState.Error(DataError.DataBase) }
            }.launchIn(viewModelScope)
        }
    }

    fun toggleWishListMode() {
        isWihListModeFlow.update { !it }
    }

    fun search(query: String) {
        searchQueryFlow.update { query.lowercase() }
    }

    fun sortApps() {
        sortingFlow.update { when(it) {
            SortingStatus.NOT_SORTED -> SortingStatus.ASCENDING_SORTED
            SortingStatus.ASCENDING_SORTED -> SortingStatus.DESCENDING_SORTED
            SortingStatus.DESCENDING_SORTED -> SortingStatus.ASCENDING_SORTED
        } }
    }


}