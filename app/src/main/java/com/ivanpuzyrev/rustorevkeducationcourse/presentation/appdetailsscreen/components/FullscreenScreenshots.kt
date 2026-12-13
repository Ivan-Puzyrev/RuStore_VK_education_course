package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .background(Color.Black.copy(0.90f))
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
                        contentDescription = stringResource(R.string.show_previous_screnshot)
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
                            contentDescription = stringResource(R.string.screenshotCountTemplate).format(pageNumber + 1)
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
            Spacer(modifier = Modifier.height(120.dp))
        }
    }

}

@Composable
fun PageIndicator(modifier: Modifier = Modifier, currentPage: Int, numberOfPages: Int) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            16.dp,
            alignment = Alignment.CenterHorizontally
        ),
    ) {
        val color = MaterialTheme.colorScheme.onPrimary
        repeat(currentPage) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(color.copy(alpha = 0.3f))
            }
        }
        Canvas(modifier = Modifier.size(10.dp)) {
            drawCircle(color)
        }
        repeat(numberOfPages - currentPage - 1) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(color.copy(alpha = 0.3f))
            }
        }
    }
}

@Preview
@Composable
fun PageIndicatorPreview() {
    PageIndicator(currentPage = 0, numberOfPages = 5)
}