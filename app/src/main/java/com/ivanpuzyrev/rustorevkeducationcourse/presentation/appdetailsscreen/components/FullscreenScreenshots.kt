package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ivanpuzyrev.rustorevkeducationcourse.presentation.systemdesign.AppListImage

@Composable
fun FullscreenScreenshots(
    modifier: Modifier = Modifier,
    screenshotsUrls: List<String>,
    initialPage: Int,
    onCloseClick: () -> Unit
) {

    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { screenshotsUrls.size })

    Box(modifier = modifier
        .fillMaxSize()
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {}
        )
        .background(Color.Black.copy(0.85f))) {
        Box(
            modifier = Modifier
                .zIndex(1f)
                .align(Alignment.TopStart)
                .padding(top = 40.dp, start = 20.dp)
                .clickable(onClick = onCloseClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(30.dp),
                imageVector = Icons.Filled.Close,
                tint = MaterialTheme.colorScheme.onPrimary,
                contentDescription = "Close Screenshots"
            )
        }

        HorizontalPager(
            modifier = Modifier.align(Alignment.Center),
            state = pagerState
        ) { pageNumber ->
            AppListImage(
                modifier = Modifier
                    .fillMaxWidth(),
                screenshotsUrls[pageNumber],
                null
            )
        }
    }
}