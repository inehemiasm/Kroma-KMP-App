package com.neo.kroma.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay

/**
 * Animated popup effect that displays when a clothing item is equipped.
 * Shows a "POP!" bubble with spring animation.
 */
@Composable
fun PopUpAnimation(
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {}
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
        delay(800)
        isVisible = false
        delay(200) // wait for exit animation
        onComplete()
    }

    PopupContent(
        modifier = modifier,
        isVisible = isVisible
    )
}

@Composable
private fun PopupContent(
    modifier: Modifier = Modifier,
    isVisible: Boolean
) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1.2f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "alpha"
    )

    Box(
        modifier = modifier
            .zIndex(100f)
            .size(100.dp, 60.dp)
            .scale(scale)
            .graphicsLayer(alpha = alpha),
        contentAlignment = Alignment.Center
    ) {
        // Outer bubble background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = Color(0xFFFFD54F),
                    shape = RoundedCornerShape(20.dp)
                )
                .border(
                    width = 2.dp,
                    color = Color(0xFFFF6F00),
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "POP!",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFFFF6F00)
                )
            )
        }

        // Pointer triangle at bottom
        Canvas(
            modifier = Modifier
                .size(20.dp, 12.dp)
                .align(Alignment.BottomCenter)
                .offset(y = 8.dp)
        ) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width / 2f, size.height)
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path, Color(0xFFFFD54F))
            drawPath(path, Color(0xFFFF6F00), style = Stroke(width = 2f))
        }
    }
}
