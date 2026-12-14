package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen

import android.content.Intent
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ivanpuzyrev.rustorevkeducationcourse.R
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components.AppDescription
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components.AppSpec
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components.Developer
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components.FullscreenScreenshots
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components.InstallationProgress
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components.Screenshots
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components.Showcase
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components.FavoriteIcon
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.systemdesign.AppListImage
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.systemdesign.AppListToolBar
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.systemdesign.ErrorMessage
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.utils.toUIText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppDetailsScreen(
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    appId: String,
    onBackTap: () -> Unit,
    onAppTap: (String) -> Unit
) {
    val viewModel = hiltViewModel<AppDetailsViewModel, AppDetailsViewModel.Factory>(
        creationCallback = { factory -> factory.create(appId) }
    )

    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val isPortrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    ObserveEvents(viewModel.events, snackbarHostState)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AppListToolBar(
                actions = {
                    val state = state
                    if (state is AppDetailsState.Content) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FavoriteIcon(
                                modifier = Modifier.size(30.dp),
                                isFavorite = state.appDetails.isInWishlist,
                                onFavoriteChange = { viewModel.toggleWishlistStatus() }
                            )
                            IconButton(
                                onClick = {
                                    viewModel.shareApp(state.appDetails.title)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = stringResource(R.string.share_button),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                onBackTap = onBackTap
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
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
            is AppDetailsState.Content -> {

                BackHandler(enabled = state.isScreenshotFullscreenMode != ScreenshotFullscreenModeState.NotActive) {
                    viewModel.closeFullscreenScreenshotMode()
                }

                if (state.isScreenshotFullscreenMode is ScreenshotFullscreenModeState.Active) {
                    FullscreenScreenshots(
                        screenshotsUrls = state.appDetails.screenshotsUrls,
                        initialPage = state.isScreenshotFullscreenMode.initialPage
                    ) {
                        viewModel.closeFullscreenScreenshotMode()
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(PaddingValues(horizontal = 12.dp))
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(1.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            with(sharedTransitionScope) {
                                Box(
                                    modifier = Modifier
                                        .sharedElement(
                                            sharedContentState = rememberSharedContentState(key = "image-${appId}"),
                                            animatedVisibilityScope = animatedVisibilityScope
                                        )
                                        .size(125.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                ) {
                                    AppListImage(
                                        modifier = Modifier.fillMaxSize(),
                                        model = state.appDetails.iconUrl,
                                        contentDescription = state.appDetails.title
                                    )
                                    state.installationProgress?.let {
                                        InstallationProgress(progress = it)
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                with(sharedTransitionScope) {
                                    Text(
                                        modifier = Modifier.sharedBounds(
                                            sharedContentState = rememberSharedContentState(key = "category-${appId}"),
                                            animatedVisibilityScope = animatedVisibilityScope
                                        ),
                                        text = state.appDetails.category,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Text(
                                        modifier = Modifier.sharedBounds(
                                            sharedContentState = rememberSharedContentState(key = "title-${appId}"),
                                            animatedVisibilityScope = animatedVisibilityScope
                                        ),
                                        text = state.appDetails.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                }
                                Text(
                                    text = state.appDetails.developer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    AppSpec(
                                        spec = "${state.appDetails.ageRating}+",
                                        specTitle = stringResource(R.string.age)
                                    )
                                    AppSpec(
                                        spec = "${state.appDetails.size} ${stringResource(R.string.mb)}",
                                        specTitle = stringResource(R.string.size)
                                    )
                                }
                            }
                        }
                        if (!isPortrait) {
                            with(sharedTransitionScope) {
                                AppDescription(
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .sharedBounds(
                                            sharedContentState = rememberSharedContentState(key = "description-${appId}"),
                                            animatedVisibilityScope = animatedVisibilityScope
                                        ),
                                    collapsedLines = 4,
                                    description = state.appDetails.description
                                )
                            }
                        }
                    }


                    if (state.installationProgress != null) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            onClick = { viewModel.onInstallClick() }
                        ) {
                            Text(
                                modifier = Modifier.padding(4.dp),
                                text = stringResource(R.string.cancel_installation)
                            )
                        }
                    } else {
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            onClick = { viewModel.onInstallClick() }
                        ) {
                            Text(
                                modifier = Modifier.padding(4.dp),
                                text = if (state.appDetails.isInstalled) stringResource(R.string.delete) else stringResource(
                                    R.string.install
                                )
                            )
                        }
                    }

                    Screenshots(
                        modifier = Modifier.requiredWidth(LocalWindowInfo.current.containerDpSize.width),
                        screenshotsUrls = state.appDetails.screenshotsUrls,
                        onScreenshotClick = { viewModel.openFullscreenScreenshotMode(it) }
                    )
                    with(sharedTransitionScope) {
                        Column(
                            modifier = Modifier
                                .then(
                                    if (isPortrait) Modifier.sharedBounds(
                                        sharedContentState = rememberSharedContentState(key = "description-${appId}"),
                                        animatedVisibilityScope = animatedVisibilityScope
                                    ) else Modifier
                                ), verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (isPortrait) {
                                AppDescription(description = state.appDetails.description)
                            }
                            HorizontalDivider(modifier = Modifier.fillMaxWidth())

                            Developer(developer = state.appDetails.developer)

                            HorizontalDivider(modifier = Modifier.fillMaxWidth())

                            Showcase(
                                appList = state.showCaseAppDetails,
                                onAppTap = onAppTap
                            )
                        }
                    }
                }
            }

            is AppDetailsState.Error -> {
                ErrorMessage(message = state.error.toUIText()) {
                    viewModel.loadApp(appId)
                }
            }

            AppDetailsState.Initial -> {}
        }

    }
}

@Composable
private fun ObserveEvents(
    events: Flow<AppDetailsEvents>,
    snackbarHostState: SnackbarHostState,
) {
    val installedMessage = stringResource(R.string.installed)
    val shareAppTemplate = stringResource(R.string.share_app)
    val activity = LocalActivity.current

    LaunchedEffect(Unit) {
        events.collectLatest { event ->
            when (event) {
                is AppDetailsEvents.Installed -> {
                    snackbarHostState.showSnackbar("${event.appName} $installedMessage")
                }

                is AppDetailsEvents.ShareApp -> {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareAppTemplate.format(event.appName))
                    }
                    val chooser = Intent.createChooser(sendIntent, event.appName)
                    activity?.startActivity(chooser)
                }
            }
        }
    }
}