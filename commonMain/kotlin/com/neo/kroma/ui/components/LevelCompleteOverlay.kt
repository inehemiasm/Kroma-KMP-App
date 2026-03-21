package com.neo.kroma.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI
import kotlin.random.Random

/**
 * Level complete overlay that shows when a dress-up level is completed.
 * Features animated stars, confetti, and a progress indicator.
 */
@Composable
fun LevelCompleteOverlay(
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {}
) {
    var showOverlay by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showOverlay = true
    }

    if (showOverlay) {
        OverlayContent(
            modifier = modifier,
            showOverlay = showOverlay,
            onDismiss = {
                showOverlay = false
                onComplete()
            }
        )
    }
}

@Composable
private fun OverlayContent(
    modifier: Modifier = Modifier,
    showOverlay: Boolean,
    onDismiss: () -> Unit
) {
    val alpha by animateFloatAsState(
        targetValue = if (showOverlay) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier
            .zIndex(200f)
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .graphicsLayer(alpha = alpha),
        contentAlignment = Alignment.Center
    ) {
        // Main card
        Card(
            modifier = Modifier
                .size(320.dp)
                .scale(if (showOverlay) 1f else 0.8f),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFFBF0)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Animated stars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.scale(1f)
                ) {
                    repeat(5) { index ->
                        StarAnimation(index = index)
                    }
                }

                // Title
                Text(
                    text = "Level Complete!",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Color(0xFF2E7D32)
                    )
                )

                // Progress mini-map placeholder
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 2.dp,
                            color = Color(0xFF4CAF50),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "100%",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF2E7D32)
                        )
                    )
                }

                // Done button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text(
                        text = "Done",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    )
                }
            }
        }

        // Confetti effect
        ConfettiEffect(modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun StarAnimation(
    index: Int
) {
    val scale = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay((index * 150).toLong())
        scale.animateTo(
            targetValue = 1.2f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring()
        )
    }

    Box(
        modifier = Modifier
            .size(32.dp)
            .scale(scale.value)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val starPath = createStarPath(
                size.width / 2f, size.height / 2f,
                innerRadius = size.width * 0.2f,
                outerRadius = size.width * 0.5f
            )
            drawPath(starPath, Color(0xFFFFD700))
            drawPath(starPath, Color(0xFFFFA000), style = Stroke(width = 2f))
        }
    }
}

private fun createStarPath(
    centerX: Float,
    centerY: Float,
    innerRadius: Float,
    outerRadius: Float
): Path {
    val path = Path()
    val points = 5
    val angleStep = (PI * 2) / points
    var angle = -PI / 2

    for (i in 0 until points * 2) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val x = centerX + (radius * cos(angle)).toFloat()
        val y = centerY + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += angleStep / 2.0
    }

    path.close()
    return path
}

@Composable
private fun ConfettiEffect(modifier: Modifier = Modifier) {
    val pieces = remember {
        List(30) {
            ConfettiPiece(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                color = when (Random.nextInt(5)) {
                    0 -> Color(0xFFFFD700)
                    1 -> Color(0xFFFF6347)
                    2 -> Color(0xFF4CAF50)
                    3 -> Color(0xFF2196F3)
                    else -> Color(0xFFFF9800)
                },
                delay = Random.nextLong(1000)
            )
        }
    }

    Box(modifier = modifier) {
        pieces.forEach { piece ->
            ConfettiPieceAnimation(piece = piece)
        }
    }
}

data class ConfettiPiece(
    val x: Float, // Normalized 0..1
    val y: Float, // Normalized 0..1
    val color: Color,
    val delay: Long
)

@Composable
private fun ConfettiPieceAnimation(
    piece: ConfettiPiece
) {
    val alpha = remember { Animatable(0f) }
    val yOffset = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(piece.delay)
        alpha.animateTo(1f, tween(200))
        yOffset.animateTo(1f, tween(2000, easing = LinearEasing))
        alpha.animateTo(0f, tween(500))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val xPos = piece.x * maxWidth.value
        val yPos = (piece.y * maxHeight.value + yOffset.value * 200).dp

        Canvas(
            modifier = Modifier
                .offset { IntOffset(xPos.dp.roundToPx(), yPos.roundToPx()) }
                .size(8.dp)
                .graphicsLayer(alpha = alpha.value)
        ) {
            drawCircle(piece.color)
        }
    }
}
