package com.ivanpuzyrev.rustorevkeducationcourse.presentation.applistscreen

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ivanpuzyrev.rustorevkeducationcourse.R
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.applistscreen.components.AppCard
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.applistscreen.components.AppListSearchField
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.systemdesign.AppListToolBar
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.systemdesign.ErrorMessage
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.utils.toUIText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.time.delay
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@Composable
fun AppListScreen(
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onCardTap: (String) -> Unit,
) {

    val viewModel = hiltViewModel<AppListViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val lazyListState = rememberLazyListState()
    val lazyGridState = rememberLazyGridState()

    ObserveEvents(viewModel.events, snackbarHostState, lazyListState, lazyGridState)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AppListToolBar(
                actions = {
                    val state = state
                    if (state is AppListState.Content) {
                        Row {
                            IconButton(
                                onClick = { viewModel.toggleWishListMode() }
                            ) {
                                Icon(
                                    modifier = Modifier.size(30.dp),
                                    imageVector = if (state.isWishlistMode) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = stringResource(R.string.share_button),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.sortApps() }
                            ) {
                                Icon(
                                    modifier = Modifier.size(30.dp),
                                    imageVector = ImageVector.vectorResource(R.drawable.sort_alphabetical_variant),
                                    contentDescription = stringResource(R.string.sort),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                },
                title = {
                    if (state is AppListState.Content)
                        AppListSearchField(modifier = Modifier.fillMaxWidth()) {
                            viewModel.search(it)
                        }
                },
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                ) {
                    Text(
                        text = data.visuals.message,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    ) { innerPadding ->

        when (val state = state) {
            is AppListState.Content -> {
                if (state.apps.isEmpty()) {
                    Text(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        text = stringResource(R.string.empty_result),
                        textAlign = TextAlign.Center
                    )
                }
                if (isLandscape) {
                    LazyVerticalGrid(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        state = lazyGridState,
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        items(items = state.apps, key = { it.iconUrl }) {
                            AppCard(
                                modifier = Modifier.animateItem(),
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                app = it,
                                onCardTap = onCardTap
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        state = lazyListState,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        items(items = state.apps, key = { it.iconUrl }) {
                            AppCard(
                                modifier = Modifier.animateItem(),
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                app = it,
                                onCardTap = onCardTap
                            )
                        }
                    }
                }
            }

            AppListState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularWavyProgressIndicator()
                }
            }

            is AppListState.Error -> {
                ErrorMessage(message = state.error.toUIText()) {
                    viewModel.loadApps()
                }
            }

            AppListState.Initial -> {}
        }


    }
}

@Composable
private fun ObserveEvents(
    events: Flow<AppListEvents>,
    snackbarHostState: SnackbarHostState,
    lazyListState: LazyListState,
    lazyGridState: LazyGridState
) {
    val errorMessage = stringResource(R.string.error)
    val appsDownloaded = stringResource(R.string.apps_downloaded)

    LaunchedEffect(Unit) {
        events.collectLatest { event ->
            when (event) {
                AppListEvents.Error -> {
                    snackbarHostState.showSnackbar(errorMessage)
                }

                AppListEvents.AppsDownloaded -> {
                    snackbarHostState.showSnackbar(appsDownloaded)
                }

                AppListEvents.Sorted -> {
                    delay(500.milliseconds)
                    lazyListState.animateScrollToItem(0)
                    lazyGridState.animateScrollToItem(0)
                }
            }
        }
    }
}