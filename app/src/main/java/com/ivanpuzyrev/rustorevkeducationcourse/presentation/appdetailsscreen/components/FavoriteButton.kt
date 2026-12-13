package com.ivanpuzyrev.rustorevkeducationcourse.presentation.appdetailsscreen.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.ivanpuzyrev.rustorevkeducationcourse.R
import kotlinx.coroutines.launch

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onFavoriteChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    IconToggleButton(
        modifier = modifier,
        checked = isFavorite,
        onCheckedChange = { checked ->
            onFavoriteChange(checked)
            scope.launch {
                if (checked) {
                    scale.animateTo(0.3f, tween(durationMillis = 100))
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioHighBouncy,
                            stiffness = Spring.StiffnessMedium,
                        )
                    )
                }
            }
        }
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = stringResource(R.string.favorite),
            tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .fillMaxSize()
        )
    }
}

@Preview
@Composable
fun FavoriteButtonPreview() {
    var isFavorite by rememberSaveable { mutableStateOf(false) }

    FavoriteButton(
        isFavorite = isFavorite,
        onFavoriteChange = { isFavorite = it },
    )
}