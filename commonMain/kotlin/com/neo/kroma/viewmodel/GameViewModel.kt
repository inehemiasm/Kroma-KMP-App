package com.neo.kroma.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.neo.kroma.ui.ClothingItem
import com.neo.kroma.ui.ClothingType

@Immutable
data class GameState(
    val currentScreen: Screen = Screen.START,
    val gameMode: GameMode = GameMode.CLICK,
    val selectedTool: Tool = Tool.BRUSH,
    val selectedColor: Int = 0xFF000000.toInt(),
    val clothingItems: List<ClothingItem> = emptyList(),
    val selectedClothingItems: Map<ClothingType, Int> = emptyMap()
)

enum class Screen {
    START,
    GAME
}

enum class GameMode {
    CLICK,
    DRAG
}

enum class Tool {
    BRUSH,
    ERASER
}

class GameViewModel : ViewModel() {
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState

    init {
        initializeClothingItems(
            listOf(
                ClothingItem("1", "Red Shirt", 0xFFFF5252.toInt(), ClothingType.SHIRT),
                ClothingItem("2", "Blue Shirt", 0xFF448AFF.toInt(), ClothingType.SHIRT),
                ClothingItem("3", "Green Jacket", 0xFF4CAF50.toInt(), ClothingType.JACKET),
                ClothingItem("4", "Black Jacket", 0xFF212121.toInt(), ClothingType.JACKET),
                ClothingItem("5", "Yellow Hat", 0xFFFFEB3B.toInt(), ClothingType.HAT),
                ClothingItem("6", "Pink Hat", 0xFFE91E63.toInt(), ClothingType.HAT),
                ClothingItem("7", "Blue Pants", 0xFF3F51B5.toInt(), ClothingType.PANTS),
                ClothingItem("8", "Brown Shoes", 0xFF795548.toInt(), ClothingType.SHOES),
                ClothingItem("9", "White Shoes", 0xFFF5F5F5.toInt(), ClothingType.SHOES)
            )
        )
    }

    fun navigateTo(screen: Screen) {
        _gameState.update { it.copy(currentScreen = screen) }
    }

    fun setGameMode(mode: GameMode) {
        _gameState.update { it.copy(gameMode = mode) }
    }

    fun selectTool(tool: Tool) {
        viewModelScope.launch {
            _gameState.update { it.copy(selectedTool = tool) }
        }
    }

    fun selectColor(color: Int) {
        viewModelScope.launch {
            _gameState.update { it.copy(selectedColor = color) }
        }
    }

    fun toggleClothingItem(item: ClothingItem) {
        viewModelScope.launch {
            _gameState.update { state ->
                val currentSelected = state.selectedClothingItems.toMutableMap()
                if (currentSelected[item.type] == item.color) {
                    currentSelected.remove(item.type)
                } else {
                    currentSelected[item.type] = item.color
                }
                state.copy(selectedClothingItems = currentSelected)
            }
        }
    }

    fun dropClothingItem(item: ClothingItem, normalizedY: Float) {
        val isCorrectPart = when (item.type) {
            ClothingType.HAT -> normalizedY < -20f
            ClothingType.SHIRT, ClothingType.JACKET -> normalizedY in -40f..100f
            ClothingType.PANTS -> normalizedY in 60f..160f
            ClothingType.SHOES -> normalizedY > 120f
        }

        if (isCorrectPart) {
            viewModelScope.launch {
                _gameState.update { state ->
                    val currentSelected = state.selectedClothingItems.toMutableMap()
                    currentSelected[item.type] = item.color
                    state.copy(selectedClothingItems = currentSelected)
                }
            }
        }
    }

    fun initializeClothingItems(items: List<ClothingItem>) {
        _gameState.update { it.copy(clothingItems = items) }
    }
}
