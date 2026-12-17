package com.app.foodcustomer.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun <T> AnimatedSlideFade(
    targetKey: T,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    AnimatedContent(
        targetState = targetKey,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 6 })
                .togetherWith(
                    fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 6 }
                )
        },
        label = "slideFade"
    ) { state ->
        content(state)
    }
}