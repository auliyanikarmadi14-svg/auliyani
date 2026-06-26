package com.example.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.RecipeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateRecipesFromIngredients(ingredients: String): List<RecipeEntity> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or default placeholder!")
            return@withContext getMockAiRecipes(ingredients)
        }

        val prompt = """
            Buatkan saya resep makanan dalam bahasa Indonesia berdasarkan bahan-bahan berikut: $ingredients.
            Berikan hasilnya dalam format JSON murni (jangan bungkus dengan markdown ```json ... ```, berikan teks JSON mentah saja) berupa sebuah objek dengan satu properti 'recipes' yang berisi array of resep.
            Setiap resep harus memiliki properti berikut:
            - "id": String unik (misal: "ai_ayam_bumbu_rujak")
            - "title": String nama resep (contoh: "Ayam Bumbu Rujak Pedas")
            - "description": String penjelasan resep yang singkat namun menggugah selera
            - "prepTime": String waktu pengerjaan (contoh: "25m")
            - "difficulty": String tingkat kesulitan ("Mudah", "Sedang", atau "Sulit")
            - "servings": Int porsi (contoh: 2)
            - "calories": Int kalori per porsi (contoh: 380)
            - "rating": Float rating (contoh: 4.8)
            - "ingredients": Array of String bahan-bahan rinci dengan takaran (misal: ["Paha ayam 500g", "Bawang putih 3 siung"])
            - "steps": Array of String langkah-langkah memasak runut (misal: ["Bersihkan ayam...", "Tumis bumbu..."])
            - "matchPercentage": String kecocokan (contoh: "95% Cocok", sesuaikan berdasarkan ketersediaan bahan utama)
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            put("contents", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
            // Force JSON output
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
            })
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonRequest.toString().toRequestBody(mediaType)
        val request = Request.Builder()
            .url("$BASE_URL?key=$apiKey")
            .post(requestBody)
            .build()

        try {
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e(TAG, "API call failed with code: ${response.code}, body: ${response.body?.string()}")
                return@withContext getMockAiRecipes(ingredients)
            }

            val responseBody = response.body?.string() ?: return@withContext getMockAiRecipes(ingredients)
            Log.d(TAG, "Response: $responseBody")

            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.getJSONArray("candidates")
            if (candidates.length() == 0) return@withContext getMockAiRecipes(ingredients)

            val contentObj = candidates.getJSONObject(0).getJSONObject("content")
            val parts = contentObj.getJSONArray("parts")
            if (parts.length() == 0) return@withContext getMockAiRecipes(ingredients)

            val rawText = parts.getJSONObject(0).getString("text")
            Log.d(TAG, "Raw text from AI: $rawText")

            val parsedJson = JSONObject(rawText)
            val recipesArray = parsedJson.getJSONArray("recipes")
            val resultList = mutableListOf<RecipeEntity>()

            for (i in 0 until recipesArray.length()) {
                val recipeObj = recipesArray.getJSONObject(i)
                val id = recipeObj.optString("id", "ai_recipe_${System.currentTimeMillis()}_$i")
                val title = recipeObj.getString("title")
                val description = recipeObj.optString("description", "")
                val prepTime = recipeObj.optString("prepTime", "25m")
                val difficulty = recipeObj.optString("difficulty", "Mudah")
                val servings = recipeObj.optInt("servings", 2)
                val calories = recipeObj.optInt("calories", 350)
                val rating = recipeObj.optDouble("rating", 4.8).toFloat()
                val matchPercentage = recipeObj.optString("matchPercentage", "100% Cocok")

                val ingredientsArr = recipeObj.getJSONArray("ingredients")
                val ingredientsList = mutableListOf<String>()
                for (j in 0 until ingredientsArr.length()) {
                    ingredientsList.add(ingredientsArr.getString(j))
                }

                val stepsArr = recipeObj.getJSONArray("steps")
                val stepsList = mutableListOf<String>()
                for (j in 0 until stepsArr.length()) {
                    stepsList.add(stepsArr.getString(j))
                }

                // Choose a high-quality food image based on ingredients
                val imageUrl = getFoodImageUrlForTitle(title)

                resultList.add(
                    RecipeEntity(
                        id = id,
                        title = title,
                        description = description,
                        imageUrl = imageUrl,
                        prepTime = prepTime,
                        difficulty = difficulty,
                        servings = servings,
                        calories = calories,
                        category = "AI Recommend",
                        rating = rating,
                        ingredientsRaw = ingredientsList.joinToString(";;;"),
                        stepsRaw = stepsList.joinToString(";;;"),
                        isFavorite = false,
                        isAiGenerated = true,
                        matchPercentage = matchPercentage
                    )
                )
            }
            resultList
        } catch (e: Exception) {
            Log.e(TAG, "Error calling Gemini API: ${e.message}", e)
            getMockAiRecipes(ingredients)
        }
    }

    private fun getFoodImageUrlForTitle(title: String): String {
        val lowercaseTitle = title.lowercase()
        return when {
            lowercaseTitle.contains("ayam") -> "https://images.unsplash.com/photo-1562967914-608f82629710?w=500" // fried chicken
            lowercaseTitle.contains("telur") -> "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500" // telur balado
            lowercaseTitle.contains("nasi") -> "https://images.unsplash.com/photo-1512058564366-18510be2db19?w=500" // fried rice
            lowercaseTitle.contains("daging") || lowercaseTitle.contains("steak") || lowercaseTitle.contains("sapi") -> "https://images.unsplash.com/photo-1544025162-d76694265947?w=500" // steak
            lowercaseTitle.contains("sayur") || lowercaseTitle.contains("salad") -> "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=500" // salad
            lowercaseTitle.contains("ikan") || lowercaseTitle.contains("salmon") -> "https://images.unsplash.com/photo-1485921325814-a5341a971f7a?w=600" // salmon
            lowercaseTitle.contains("roti") || lowercaseTitle.contains("roti bakar") -> "https://images.unsplash.com/photo-1484723091739-30a097e8f929?w=500" // French toast
            else -> "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500" // generic salad/food bowl
        }
    }

    private fun getMockAiRecipes(ingredients: String): List<RecipeEntity> {
        // Safe, beautiful fallback mock data when API Key is missing or error occurs
        val normalized = ingredients.lowercase()
        val list = mutableListOf<RecipeEntity>()

        if (normalized.contains("ayam")) {
            list.add(
                RecipeEntity(
                    id = "mock_ayam_geprek_ai",
                    title = "Ayam Geprek Krispi dengan Sambal",
                    description = "Ayam goreng renyah digeprek dengan sambal bawang segar yang gurih nan pedas berlevel.",
                    imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=500",
                    prepTime = "25m",
                    difficulty = "Sedang",
                    servings = 2,
                    calories = 490,
                    category = "AI Recommend",
                    rating = 4.8f,
                    ingredientsRaw = "Paha Ayam Goreng Tepung (2 potong);;;Bawang Putih (4 siung);;;Cabai Rawit Merah (10 buah);;;Minyak Goreng Panas (2 sdm);;;Garam & Penyedap (secukupnya)",
                    stepsRaw = "Ulek kasar bawang putih, cabai rawit, garam, dan penyedap di cobek.;;;Siram dengan minyak goreng panas bekas menggoreng ayam.;;;Geprek ayam goreng tepung di atas sambal ulek kasar hingga bumbu merata.;;;Sajikan hangat dengan nasi putih dan irisan timun.",
                    isFavorite = false,
                    isAiGenerated = true,
                    matchPercentage = "90% Cocok"
                )
            )
        }

        if (normalized.contains("telur")) {
            list.add(
                RecipeEntity(
                    id = "mock_telur_balado_ai",
                    title = "Telur Balado Pedas",
                    description = "Telur rebus goreng dibalut dengan sambal merah balado khas Minang yang sedap nan kaya rasa.",
                    imageUrl = "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500",
                    prepTime = "15m",
                    difficulty = "Mudah",
                    servings = 3,
                    calories = 280,
                    category = "AI Recommend",
                    rating = 4.7f,
                    ingredientsRaw = "Telur Ayam Rebus (4 butir);;;Cabai Merah Keriting (8 buah);;;Bawang Merah (4 siung);;;Bawang Putih (2 siung);;;Tomat Merah (1/2 buah);;;Garam & Gula Merah (secukupnya);;;Daun Jeruk Purut (2 lembar)",
                    stepsRaw = "Kupas kulit telur rebus lalu goreng sebentar dalam minyak panas hingga berkulit kecokelatan, angkat.;;;Haluskan cabai merah, bawang merah, bawang putih, dan tomat.;;;Tumis bumbu halus bersama daun jeruk hingga matang harum dan berminyak.;;;Bumbui dengan garam dan sedikit gula merah. Masukkan telur rebus goreng, aduk rata hingga bumbu meresap.;;;Sajikan hangat sebagai lauk pendamping.",
                    isFavorite = false,
                    isAiGenerated = true,
                    matchPercentage = "100% Cocok"
                )
            )
        }

        if (list.isEmpty()) {
            list.add(
                RecipeEntity(
                    id = "mock_nasi_goreng_dapur_ai",
                    title = "Nasi Goreng Sederhana Dapur",
                    description = "Nasi goreng praktis dengan bumbu seadanya di dapur, sangat cocok untuk sarapan cepat.",
                    imageUrl = "https://images.unsplash.com/photo-1512058564366-18510be2db19?w=500",
                    prepTime = "15m",
                    difficulty = "Mudah",
                    servings = 1,
                    calories = 420,
                    category = "AI Recommend",
                    rating = 4.6f,
                    ingredientsRaw = "Nasi Putih Dingin (1 piring);;;Bawang Putih (2 siung, cincang);;;Bawang Merah (2 siung, iris);;;Kecap Manis (2 sdm);;;Garam, Lada & Kaldu Bubuk (secukupnya);;;Minyak Goreng (secukupnya)",
                    stepsRaw = "Tumis bawang putih cincang dan bawang merah iris hingga harum layu.;;;Masukkan nasi putih dingin, aduk cepat menggunakan api besar.;;;Tambahkan kecap manis, garam, lada, dan kaldu bubuk, aduk rata hingga nasi berasap.;;;Sajikan hangat di piring saji.",
                    isFavorite = false,
                    isAiGenerated = true,
                    matchPercentage = "85% Cocok"
                )
            )
        }

        return list
    }
}
