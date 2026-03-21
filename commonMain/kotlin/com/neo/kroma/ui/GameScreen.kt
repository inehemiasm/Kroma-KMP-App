package com.neo.kroma.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neo.kroma.ui.components.LevelCompleteOverlay
import com.neo.kroma.ui.components.PopUpAnimation
import com.neo.kroma.viewmodel.GameMode
import com.neo.kroma.viewmodel.GameViewModel
import com.neo.kroma.viewmodel.Screen
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    var draggingItem by remember { mutableStateOf<ClothingItem?>(null) }
    var dragPosition by remember { mutableStateOf(Offset.Zero) }
    var itemInitialPositions by remember { mutableStateOf(emptyMap<String, Offset>()) }
    var bearBounds by remember { mutableStateOf(Rect.Zero) }
    var rootPosition by remember { mutableStateOf(Offset.Zero) }

    val dragScale by animateFloatAsState(
        targetValue = if (draggingItem != null) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dragScale"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Dress Up") },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.navigateTo(Screen.START) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .onGloballyPositioned { rootPosition = it.positionInRoot() }
            ) {
                // Background Stage
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)))))

                // Bear and Clothing Container
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 140.dp)
                        .onGloballyPositioned { layoutCoordinates ->
                            val position = layoutCoordinates.positionInRoot() - rootPosition
                            val size = layoutCoordinates.size
                            bearBounds = Rect(position.x, position.y, position.x + size.width, position.y + size.height)
                        }
                ) {
                    // The Bear
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        val scale = minOf(size.width, size.height) / 400f
                        drawBear(centerX, centerY, scale)
                    }

                    // Clothing Layer
                    gameState.selectedClothingItems.forEach { (type, colorInt) ->
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawClothing(type, Color(colorInt), size.width / 2f, size.height / 2f, minOf(size.width, size.height) / 400f)
                        }
                    }

                    // PopUp Animations
                    gameState.activePops.forEach { pop ->
                        key(pop.id) {
                            val alignment = when (pop.type) {
                                ClothingType.HAT -> BiasAlignment(-0.3f, -0.6f)
                                ClothingType.SHIRT, ClothingType.JACKET -> BiasAlignment(0.4f, -0.1f)
                                ClothingType.PANTS -> BiasAlignment(-0.4f, 0.3f)
                                ClothingType.SHOES -> BiasAlignment(0.3f, 0.7f)
                            }
                            PopUpAnimation(
                                modifier = Modifier.align(alignment).offset(y = (-40).dp),
                                onComplete = { viewModel.onPopComplete(pop.id) }
                            )
                        }
                    }
                }

                // Dragging overlay (Icon Preview)
                draggingItem?.let { item ->
                    val animatedOffset by animateOffsetAsState(targetValue = dragPosition, animationSpec = spring(stiffness = Spring.StiffnessHigh), label = "dragOffset")
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((animatedOffset.x - 45.dp.toPx()).roundToInt(), (animatedOffset.y - 45.dp.toPx()).roundToInt()) }
                            .size(90.dp)
                            .scale(dragScale)
                            .zIndex(10f),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawClothing(item.type, Color(item.color), size.width / 2f, size.height / 2f, 0.5f, isPreview = true)
                        }
                    }
                }

                // Shelf
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                        .height(130.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    shadowElevation = 12.dp
                ) {
                    LazyRow(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(gameState.clothingItems) { item ->
                            val itemModifier = if (gameState.gameMode == GameMode.CLICK) {
                                Modifier.clickable { viewModel.toggleClothingItem(item) }
                            } else {
                                Modifier.onGloballyPositioned { 
                                    val pos = it.positionInRoot() - rootPosition
                                    itemInitialPositions = itemInitialPositions + (item.id to pos) 
                                }
                                .pointerInput(item.id) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { offset -> 
                                            draggingItem = item
                                            dragPosition = (itemInitialPositions[item.id] ?: Offset.Zero) + offset 
                                        },
                                        onDrag = { change, dragAmount -> 
                                            change.consume()
                                            dragPosition += dragAmount 
                                        },
                                        onDragEnd = {
                                            if (bearBounds.contains(dragPosition)) {
                                                val centerY = bearBounds.top + bearBounds.height / 2f
                                                val scale = minOf(bearBounds.width, bearBounds.height) / 400f
                                                viewModel.dropClothingItem(item, (dragPosition.y - centerY) / scale)
                                            }
                                            draggingItem = null
                                        },
                                        onDragCancel = { draggingItem = null }
                                    )
                                }
                            }
                            Card(
                                modifier = Modifier
                                    .size(90.dp)
                                    .then(itemModifier)
                                    .graphicsLayer(alpha = if (draggingItem?.id == item.id) 0.3f else 1f),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                        drawClothing(item.type, Color(item.color), size.width / 2f, size.height / 2f, 0.45f, isPreview = true)
                                    }
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Level Complete Overlay
        if (gameState.isLevelComplete) {
            LevelCompleteOverlay(
                onComplete = {
                    viewModel.navigateTo(Screen.START)
                }
            )
        }
    }
}

private fun DrawScope.drawBear(centerX: Float, centerY: Float, scale: Float) {
    val bearColor = Color(0xFF8D6E63)
    val darkBearColor = Color(0xFF5D4037)
    val highlightColor = Color(0xFFBCAAA4)
    
    // Ears
    drawCircle(bearColor, 32f * scale, Offset(centerX - 60f * scale, centerY - 90f * scale))
    drawCircle(bearColor, 32f * scale, Offset(centerX + 60f * scale, centerY - 90f * scale))
    drawCircle(darkBearColor, 18f * scale, Offset(centerX - 60f * scale, centerY - 90f * scale))
    drawCircle(darkBearColor, 18f * scale, Offset(centerX + 60f * scale, centerY - 90f * scale))
    
    // Body
    drawOval(bearColor, Offset(centerX - 80f * scale, centerY - 20f * scale), Size(160f * scale, 180f * scale))
    
    // Head
    drawCircle(bearColor, 80f * scale, Offset(centerX, centerY - 40f * scale))
    
    // Face highlights
    drawCircle(highlightColor.copy(alpha = 0.3f), 30f * scale, Offset(centerX - 25f * scale, centerY - 70f * scale))
    
    // Eyes
    drawCircle(Color.Black, 10f * scale, Offset(centerX - 30f * scale, centerY - 60f * scale))
    drawCircle(Color.Black, 10f * scale, Offset(centerX + 30f * scale, centerY - 60f * scale))
    drawCircle(Color.White, 3f * scale, Offset(centerX - 32f * scale, centerY - 64f * scale))
    drawCircle(Color.White, 3f * scale, Offset(centerX + 28f * scale, centerY - 64f * scale))
    
    // Muzzle
    drawCircle(Color(0xFFD7CCC8), 28f * scale, Offset(centerX, centerY - 30f * scale))
    drawCircle(Color.Black, 7f * scale, Offset(centerX, centerY - 35f * scale))
    
    // Arms
    drawOval(bearColor, Offset(centerX - 110f * scale, centerY + 20f * scale), Size(45f * scale, 85f * scale))
    drawOval(bearColor, Offset(centerX + 65f * scale, centerY + 20f * scale), Size(45f * scale, 85f * scale))
    
    // Feet
    drawOval(bearColor, Offset(centerX - 75f * scale, centerY + 140f * scale), Size(55f * scale, 45f * scale))
    drawOval(bearColor, Offset(centerX + 20f * scale, centerY + 140f * scale), Size(55f * scale, 45f * scale))
}

private fun DrawScope.drawClothing(type: ClothingType, color: Color, centerX: Float, centerY: Float, scale: Float, isPreview: Boolean = false) {
    val strokeWidth = 3f * scale
    val adjustedCenterY = if (isPreview) {
        when (type) {
            ClothingType.HAT -> centerY + 100f * scale
            ClothingType.SHOES -> centerY - 140f * scale
            ClothingType.PANTS -> centerY - 100f * scale
            else -> centerY
        }
    } else centerY

    when (type) {
        ClothingType.SHIRT -> {
            val path = Path().apply {
                moveTo(centerX - 60f * scale, adjustedCenterY - 10f * scale)
                lineTo(centerX + 60f * scale, adjustedCenterY - 10f * scale)
                lineTo(centerX + 85f * scale, adjustedCenterY + 20f * scale)
                lineTo(centerX + 80f * scale, adjustedCenterY + 100f * scale)
                quadraticBezierTo(centerX, adjustedCenterY + 110f * scale, centerX - 80f * scale, adjustedCenterY + 100f * scale)
                lineTo(centerX - 85f * scale, adjustedCenterY + 20f * scale)
                close()
            }
            drawPath(path, color)
            drawPath(path, Color.Black, style = Stroke(width = strokeWidth))
        }
        ClothingType.JACKET -> {
            val path = Path().apply {
                moveTo(centerX - 65f * scale, adjustedCenterY - 15f * scale)
                lineTo(centerX + 65f * scale, adjustedCenterY - 15f * scale)
                lineTo(centerX + 95f * scale, adjustedCenterY + 20f * scale)
                lineTo(centerX + 90f * scale, adjustedCenterY + 115f * scale)
                quadraticBezierTo(centerX, adjustedCenterY + 125f * scale, centerX - 90f * scale, adjustedCenterY + 115f * scale)
                lineTo(centerX - 95f * scale, adjustedCenterY + 20f * scale)
                close()
            }
            drawPath(path, color)
            drawLine(Color.Black, Offset(centerX - 5f * scale, adjustedCenterY - 15f * scale), Offset(centerX - 10f * scale, adjustedCenterY + 122f * scale), strokeWidth = strokeWidth)
            drawLine(Color.Black, Offset(centerX + 5f * scale, adjustedCenterY - 15f * scale), Offset(centerX + 10f * scale, adjustedCenterY + 122f * scale), strokeWidth = strokeWidth)
            drawPath(path, Color.Black, style = Stroke(width = strokeWidth))
        }
        ClothingType.PANTS -> {
            val path = Path().apply {
                moveTo(centerX - 80f * scale, adjustedCenterY + 80f * scale)
                lineTo(centerX + 80f * scale, adjustedCenterY + 80f * scale)
                lineTo(centerX + 75f * scale, adjustedCenterY + 155f * scale)
                lineTo(centerX + 20f * scale, adjustedCenterY + 155f * scale)
                lineTo(centerX, adjustedCenterY + 110f * scale)
                lineTo(centerX - 20f * scale, adjustedCenterY + 155f * scale)
                lineTo(centerX - 75f * scale, adjustedCenterY + 155f * scale)
                close()
            }
            drawPath(path, color)
            drawPath(path, Color.Black, style = Stroke(width = strokeWidth))
        }
        ClothingType.HAT -> {
            val path = Path().apply {
                moveTo(centerX - 70f * scale, adjustedCenterY - 95f * scale)
                quadraticBezierTo(centerX, adjustedCenterY - 195f * scale, centerX + 70f * scale, adjustedCenterY - 95f * scale)
                lineTo(centerX + 90f * scale, adjustedCenterY - 85f * scale)
                quadraticBezierTo(centerX, adjustedCenterY - 75f * scale, centerX - 90f * scale, adjustedCenterY - 85f * scale)
                close()
            }
            drawPath(path, color)
            drawPath(path, Color.Black, style = Stroke(width = strokeWidth))
        }
        ClothingType.SHOES -> {
            val leftShoe = Path().apply {
                addOval(Rect(Offset(centerX - 85f * scale, adjustedCenterY + 140f * scale), Size(65f * scale, 45f * scale)))
            }
            val rightShoe = Path().apply {
                addOval(Rect(Offset(centerX + 20f * scale, adjustedCenterY + 140f * scale), Size(65f * scale, 45f * scale)))
            }
            drawPath(leftShoe, color)
            drawPath(rightShoe, color)
            drawPath(leftShoe, Color.Black, style = Stroke(width = strokeWidth))
            drawPath(rightShoe, Color.Black, style = Stroke(width = strokeWidth))
        }
    }
}
