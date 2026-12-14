package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ivanpuzyrev.rustorevkeducationcourse.R
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.systemdesign.AppListImage
import kotlinx.coroutines.launch

@Composable
fun FullscreenScreenshots(
    modifier: Modifier = Modifier,
    screenshotsUrls: List<String>,
    initialPage: Int,
    onCloseClick: () -> Unit
) {

    val pagerState =
        rememberPagerState(initialPage = initialPage, pageCount = { screenshotsUrls.size })
    val coroutineScope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.87f))
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {}
        ).zIndex(1f)) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .statusBarsPadding()

        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    modifier = Modifier.size(60.dp),
                    onClick = onCloseClick
                ) {
                    Icon(
                        modifier = Modifier.size(30.dp),
                        imageVector = Icons.Filled.Close,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        contentDescription = stringResource(R.string.close_screenshots)
                    )
                }
                PageIndicator(
                    modifier = Modifier.weight(1f),
                    currentPage = pagerState.currentPage,
                    numberOfPages = screenshotsUrls.size
                )
                Spacer(modifier = Modifier.width(60.dp))
            }
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        modifier = Modifier
                            .width(40.dp)
                            .fillMaxHeight(),
                        onClick = {
                            coroutineScope.launch {
                                pagerState.scrollToPage(pagerState.currentPage - 1)
                            }
                        },
                        enabled = pagerState.currentPage != 0
                    ) {
                        Icon(
                            modifier = Modifier.fillMaxSize(),
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            tint = if (pagerState.currentPage != 0)
                                MaterialTheme.colorScheme.onPrimary.copy()
                            else
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                            contentDescription = stringResource(R.string.show_previous_screenshot)
                        )
                    }

                    HorizontalPager(
                        modifier = Modifier.weight(1f),
                        state = pagerState,
                    ) { pageNumber ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            AppListImage(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .align(Alignment.Center)
                                    .padding(horizontal = 8.dp),
                                model = screenshotsUrls[pageNumber],
                                contentDescription = stringResource(R.string.screenshotCountTemplate).format(
                                    pageNumber + 1
                                )
                            )
                        }
                    }

                    IconButton(
                        modifier = Modifier
                            .width(40.dp)
                            .fillMaxHeight(),
                        onClick = {
                            coroutineScope.launch {
                                pagerState.scrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        enabled = pagerState.currentPage != screenshotsUrls.lastIndex,
                    ) {
                        Icon(
                            modifier = Modifier.fillMaxSize(),
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            tint = if (pagerState.currentPage != screenshotsUrls.lastIndex)
                                MaterialTheme.colorScheme.onPrimary.copy()
                            else
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                            contentDescription = stringResource(R.string.show_next_screenshot)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }

}

@Composable
fun PageIndicator(modifier: Modifier = Modifier, currentPage: Int, numberOfPages: Int) {

    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val sizes = List(numberOfPages) {
        remember { Animatable(10.dp, Dp.VectorConverter) }
    }
    val colors = List(numberOfPages) {
        remember { androidx.compose.animation.Animatable(onPrimary.copy(0.3f)) }
    }

    LaunchedEffect(currentPage) {
        if (currentPage != 0) {
            launch {
                sizes[currentPage - 1].animateTo(10.dp, tween(100))
            }
            launch {
                colors[currentPage - 1].animateTo(onPrimary.copy(alpha = 0.3f), tween(100))
            }
        }
        launch {
            sizes[currentPage].animateTo(15.dp, tween(500))
        }
        launch {
            colors[currentPage].animateTo(onPrimary, tween(500))
        }
        if (currentPage != numberOfPages - 1) {
            launch {
                sizes[currentPage + 1].animateTo(10.dp, tween(100))
            }
            launch {
                colors[currentPage + 1].animateTo(onPrimary.copy(alpha = 0.3f), tween(100))
            }
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(numberOfPages) {
            Box(
                modifier = Modifier.size(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(sizes[it].value)) {
                    drawCircle(color = colors[it].value)
                }
            }
        }
    }
}

@Preview
@Composable
fun PageIndicatorPreview() {
    PageIndicator(currentPage = 0, numberOfPages = 5)
}