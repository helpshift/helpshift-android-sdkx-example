package com.helpshift.liteyagami.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween

suspend fun Animatable<Float, AnimationVector1D>.shake() {
    val loop = 5
    repeat(loop) {
        val depth = 4f/(it + 1)
        val list = listOf(depth, -depth, depth)
        list.forEach { item ->
            animateTo(
                targetValue = item,
                animationSpec = tween(50)
            )
        }
    }
    animateTo(
        targetValue = 0f,
        animationSpec = tween(50)
    )
}