package com.neo.kroma.ui

import androidx.compose.runtime.Immutable

enum class ClothingType {
    SHIRT,
    JACKET,
    PANTS,
    HAT,
    SHOES
}

@Immutable
data class ClothingItem(
    val id: String,
    val name: String,
    val color: Int,
    val type: ClothingType
)
