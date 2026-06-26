package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiService
import com.example.data.AppDatabase
import com.example.data.RecipeEntity
import com.example.data.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed class Screen {
    object Login : Screen()
    object Home : Screen()
    object AiSearch : Screen()
    object Saved : Screen()
    object Profile : Screen()
    data class Detail(val recipeId: String, val fromScreen: Screen) : Screen()
    data class Guide(val recipeId: String, val stepIndex: Int = 0) : Screen()
}

class RecipeViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "RecipeViewModel"
    private val repository: RecipeRepository

    // Base Database States
    private val _allRecipes = MutableStateFlow<List<RecipeEntity>>(emptyList())
    val allRecipes: StateFlow<List<RecipeEntity>> = _allRecipes.asStateFlow()

    private val _favoriteRecipes = MutableStateFlow<List<RecipeEntity>>(emptyList())
    val favoriteRecipes: StateFlow<List<RecipeEntity>> = _favoriteRecipes.asStateFlow()

    // Screen State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Login)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Navigation Stack for back press support
    private val navigationStack = mutableListOf<Screen>()

    // Detail Screen State
    private val _selectedRecipe = MutableStateFlow<RecipeEntity?>(null)
    val selectedRecipe: StateFlow<RecipeEntity?> = _selectedRecipe.asStateFlow()

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // AI Generation States
    private val _aiIngredientsInput = MutableStateFlow("")
    val aiIngredientsInput: StateFlow<String> = _aiIngredientsInput.asStateFlow()

    private val _aiGeneratedRecipes = MutableStateFlow<List<RecipeEntity>>(emptyList())
    val aiGeneratedRecipes: StateFlow<List<RecipeEntity>> = _aiGeneratedRecipes.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    // Timer state for Cooking Guide
    private val _timerSeconds = MutableStateFlow(900) // Default 15 minutes (15:00)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private var timerJob: Job? = null

    // Recently viewed list
    private val _recentlyViewed = MutableStateFlow<List<RecipeEntity>>(emptyList())
    val recentlyViewed: StateFlow<List<RecipeEntity>> = _recentlyViewed.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = RecipeRepository(database.recipeDao())

        // Collect recipes
        viewModelScope.launch {
            repository.allRecipes
                .catch { e -> Log.e(TAG, "Error collecting all recipes: ${e.message}") }
                .collect { list ->
                    _allRecipes.value = list
                    // Add default recently viewed elements if empty
                    if (_recentlyViewed.value.isEmpty() && list.isNotEmpty()) {
                        val initialRecentlyViewed = list.filter { it.id == "ayam_geprek" || it.id == "sate_ayam" }
                        _recentlyViewed.value = initialRecentlyViewed.ifEmpty { list.take(2) }
                    }
                }
        }

        viewModelScope.launch {
            repository.favoriteRecipes
                .catch { e -> Log.e(TAG, "Error collecting favorites: ${e.message}") }
                .collect { list ->
                    _favoriteRecipes.value = list
                }
        }
    }

    fun navigateTo(screen: Screen, clearStack: Boolean = false) {
        if (clearStack) {
            navigationStack.clear()
        } else {
            navigationStack.add(_currentScreen.value)
        }
        _currentScreen.value = screen

        // Log screen transition
        Log.d(TAG, "Navigated to: $screen")

        // Auto handle special configurations based on screen
        if (screen is Screen.Detail) {
            viewModelScope.launch {
                repository.getRecipeById(screen.recipeId).collect { recipe ->
                    _selectedRecipe.value = recipe
                    // Add to recently viewed if not already in it
                    recipe?.let { r ->
                        val currentList = _recentlyViewed.value.toMutableList()
                        currentList.remove(r)
                        currentList.add(0, r)
                        _recentlyViewed.value = currentList.take(5) // Max 5 items
                    }
                }
            }
        } else if (screen is Screen.Guide) {
            viewModelScope.launch {
                repository.getRecipeById(screen.recipeId).collect { recipe ->
                    _selectedRecipe.value = recipe
                    // Reset timer to 15:00 (900 seconds) or dynamic based on recipe if needed
                    _timerSeconds.value = 900
                    stopTimer()
                }
            }
        }
    }

    fun navigateBack(): Boolean {
        if (navigationStack.isNotEmpty()) {
            val prev = navigationStack.removeAt(navigationStack.size - 1)
            _currentScreen.value = prev
            return true
        }
        return false
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateIngredientsInput(ingredients: String) {
        _aiIngredientsInput.value = ingredients
    }

    fun toggleFavorite(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.updateFavoriteStatus(recipe.id, !recipe.isFavorite)
        }
    }

    fun generateAiRecipes(ingredients: String) {
        if (ingredients.trim().isEmpty()) return
        _isGenerating.value = true
        _aiIngredientsInput.value = ingredients

        viewModelScope.launch {
            try {
                val results = GeminiService.generateRecipesFromIngredients(ingredients)
                _aiGeneratedRecipes.value = results
                // Insert generated recipes to database cache so they can be viewed
                results.forEach { recipe ->
                    repository.insertRecipe(recipe)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error generating AI recipes: ${e.message}")
            } finally {
                _isGenerating.value = false
            }
        }
    }

    // Timer Controls
    fun startTimer() {
        if (_isTimerRunning.value) return
        _isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_timerSeconds.value > 0) {
                delay(1000)
                _timerSeconds.value = _timerSeconds.value - 1
            }
            _isTimerRunning.value = false
        }
    }

    fun stopTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
        timerJob = null
    }

    fun resetTimer() {
        stopTimer()
        _timerSeconds.value = 900 // Reset to 15:00
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}
