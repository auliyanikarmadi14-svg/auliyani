package com.example.data

import kotlinx.coroutines.flow.Flow

class RecipeRepository(private val recipeDao: RecipeDao) {
    val allRecipes: Flow<List<RecipeEntity>> = recipeDao.getAllRecipes()
    val favoriteRecipes: Flow<List<RecipeEntity>> = recipeDao.getFavoriteRecipes()

    fun getRecipeById(id: String): Flow<RecipeEntity?> {
        return recipeDao.getRecipeById(id)
    }

    suspend fun getRecipeByIdSync(id: String): RecipeEntity? {
        return recipeDao.getRecipeByIdSync(id)
    }

    suspend fun insertRecipe(recipe: RecipeEntity) {
        recipeDao.insertRecipe(recipe)
    }

    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean) {
        recipeDao.updateFavoriteStatus(id, isFavorite)
    }

    suspend fun deleteRecipe(id: String) {
        recipeDao.deleteRecipe(id)
    }
}
