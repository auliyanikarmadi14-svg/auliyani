package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val prepTime: String,
    val difficulty: String,
    val servings: Int,
    val calories: Int,
    val category: String,
    val rating: Float,
    val ingredientsRaw: String, // delimiter separated: "Ayam 500g;;;Bawang Putih 6 pcs"
    val stepsRaw: String,       // delimiter separated: "Langkah 1;;;Langkah 2"
    val isFavorite: Boolean = false,
    val isAiGenerated: Boolean = false,
    val matchPercentage: String? = null
) {
    fun getIngredients(): List<String> {
        if (ingredientsRaw.isEmpty()) return emptyList()
        return ingredientsRaw.split(";;;")
    }

    fun getSteps(): List<String> {
        if (stepsRaw.isEmpty()) return emptyList()
        return stepsRaw.split(";;;")
    }
}
