package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.RecipeEntity
import com.example.ui.theme.*

@Composable
fun RecipeAppMain(viewModel: RecipeViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                is Screen.Login -> LoginScreen(viewModel)
                is Screen.Home -> MainTabScreen(viewModel, Screen.Home)
                is Screen.AiSearch -> MainTabScreen(viewModel, Screen.AiSearch)
                is Screen.Saved -> MainTabScreen(viewModel, Screen.Saved)
                is Screen.Profile -> MainTabScreen(viewModel, Screen.Profile)
                is Screen.Detail -> DetailScreen(viewModel, screen.recipeId, screen.fromScreen)
                is Screen.Guide -> GuideScreen(viewModel, screen.recipeId, screen.stepIndex)
            }
        }
    }
}

fun getRecipeImageModel(recipe: com.example.data.RecipeEntity): Any {
    return if (recipe.id == "salmon_madu_bakar") {
        com.example.R.drawable.img_salmon_madu_bakar_1782382800947
    } else {
        recipe.imageUrl
    }
}

@Composable
fun MainTabScreen(viewModel: RecipeViewModel, activeTab: Screen) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            CustomBottomNavigationBar(
                activeTab = activeTab,
                onTabSelected = { tab ->
                    viewModel.navigateTo(tab, clearStack = true)
                },
                onAddClicked = {
                    showAddDialog = true
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                is Screen.Home -> HomeScreen(viewModel)
                is Screen.AiSearch -> AiSearchScreen(viewModel)
                is Screen.Saved -> SavedScreen(viewModel)
                is Screen.Profile -> ProfileScreen(viewModel)
                else -> HomeScreen(viewModel)
            }
        }
    }

    if (showAddDialog) {
        AddRecipeDialog(
            viewModel = viewModel,
            onDismiss = { showAddDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecipeDialog(viewModel: RecipeViewModel, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var prepTime by remember { mutableStateOf("20m") }
    var difficulty by remember { mutableStateOf("Mudah") }
    var servings by remember { mutableStateOf("2") }
    var calories by remember { mutableStateOf("300") }
    var category by remember { mutableStateOf("Indonesia") }
    var ingredients by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .shadow(12.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Tambah Resep Baru",
                    style = MaterialTheme.typography.titleLarge,
                    color = PinkBrand,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nama Resep") },
                    modifier = Modifier.fillMaxWidth().testTag("add_recipe_title")
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Singkat") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = prepTime,
                        onValueChange = { prepTime = it },
                        label = { Text("Waktu") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Kategori") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = servings,
                        onValueChange = { servings = it },
                        label = { Text("Porsi") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Kalori") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("Bahan-bahan (pisahkan dengan koma atau enter)") },
                    placeholder = { Text("Ayam 500g, Bawang putih 2 siung...") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = steps,
                    onValueChange = { steps = it },
                    label = { Text("Langkah-langkah (pisahkan dengan koma atau enter)") },
                    placeholder = { Text("Bersihkan ayam, Lumuri garam...") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = TextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotEmpty()) {
                                val cleanIngredients = ingredients.split(",", "\n")
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() }
                                    .joinToString(";;;")
                                val cleanSteps = steps.split(",", "\n")
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() }
                                    .joinToString(";;;")

                                val newRecipe = RecipeEntity(
                                    id = "custom_${System.currentTimeMillis()}",
                                    title = title,
                                    description = description.ifEmpty { "Resep buatan sendiri yang lezat." },
                                    imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500", // Fallback
                                    prepTime = prepTime,
                                    difficulty = difficulty,
                                    servings = servings.toIntOrNull() ?: 2,
                                    calories = calories.toIntOrNull() ?: 300,
                                    category = category.ifEmpty { "Kreasiku" },
                                    rating = 5.0f,
                                    ingredientsRaw = cleanIngredients.ifEmpty { "Bahan sesuai selera" },
                                    stepsRaw = cleanSteps.ifEmpty { "Masak sesuai selera" },
                                    isFavorite = false,
                                    isAiGenerated = false
                                )
                                viewModel.navigateTo(Screen.Home) // Ensure we go back to Home
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PinkBrand)
                    ) {
                        Text("Simpan", color = White)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomBottomNavigationBar(
    activeTab: Screen,
    onTabSelected: (Screen) -> Unit,
    onAddClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(White)
            .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Beranda (Home)
            BottomNavItem(
                icon = if (activeTab is Screen.Home) Icons.Filled.Home else Icons.Outlined.Home,
                label = "Beranda",
                isActive = activeTab is Screen.Home,
                onClick = { onTabSelected(Screen.Home) },
                modifier = Modifier.testTag("nav_home")
            )

            // Cari AI (Pencarian AI)
            BottomNavItem(
                icon = if (activeTab is Screen.AiSearch) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                label = "Pencarian AI",
                isActive = activeTab is Screen.AiSearch,
                onClick = { onTabSelected(Screen.AiSearch) },
                modifier = Modifier.testTag("nav_ai")
            )

            // Dummy middle spacer for Add button
            Box(modifier = Modifier.width(64.dp))

            // Tersimpan (Saved)
            BottomNavItem(
                icon = if (activeTab is Screen.Saved) Icons.Filled.Bookmark else Icons.Outlined.Bookmark,
                label = "Tersimpan",
                isActive = activeTab is Screen.Saved,
                onClick = { onTabSelected(Screen.Saved) },
                modifier = Modifier.testTag("nav_saved")
            )

            // Profil (Profile)
            BottomNavItem(
                icon = if (activeTab is Screen.Profile) Icons.Filled.Person else Icons.Outlined.Person,
                label = "Profil",
                isActive = activeTab is Screen.Profile,
                onClick = { onTabSelected(Screen.Profile) },
                modifier = Modifier.testTag("nav_profile")
            )
        }

        // Floating Action Button for Add
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-24).dp)
        ) {
            FloatingActionButton(
                onClick = onAddClicked,
                shape = CircleShape,
                containerColor = PinkBrand,
                contentColor = White,
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                modifier = Modifier
                    .size(56.dp)
                    .testTag("add_recipe_fab")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Tambah Resep",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) PinkBrand else TextMuted,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isActive) PinkBrand else TextMuted
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: RecipeViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PrimaryGradientStart, PrimaryGradientEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Logo circle
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(White)
                    .shadow(4.dp, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Restaurant,
                    contentDescription = "Food Recipe Logo",
                    tint = PinkBrand,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title
            Text(
                text = "Food Recipe",
                style = MaterialTheme.typography.headlineLarge,
                color = PinkBrand,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Selamat datang kembali, Chef!",
                style = MaterialTheme.typography.bodyLarge,
                color = TextDark,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Credentials Card Container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Alamat Email",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("nama@contoh.com") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Email, contentDescription = "Email Icon", tint = TextMuted)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PinkBrand,
                            unfocusedBorderColor = LightGreyBg
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kata Sandi",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                        Text(
                            text = "Lupa Kata Sandi?",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BlueAccent,
                            modifier = Modifier
                                .clickable { /* Simulation */ }
                                .testTag("login_forgot_password")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("........") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Lock, contentDescription = "Lock Icon", tint = TextMuted)
                        },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = "Toggle Password Visibility",
                                    tint = TextMuted
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PinkBrand,
                            unfocusedBorderColor = LightGreyBg
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Masuk button
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.navigateTo(Screen.Home, clearStack = true)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PinkBrand),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "Masuk",
                                color = White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.ArrowForward,
                                contentDescription = "Masuk Arrow",
                                tint = White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Or divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Divider(modifier = Modifier.weight(1f), color = LightGreyBg)
                        Text(
                            text = "atau",
                            color = TextMuted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        Divider(modifier = Modifier.weight(1f), color = LightGreyBg)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Google Login button
                    OutlinedButton(
                        onClick = {
                            viewModel.navigateTo(Screen.Home, clearStack = true)
                        },
                        border = BorderStroke(1.dp, LightGreyBg),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_google")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            // Hand-drawn Google "G" in vector/text representation
                            Text(
                                "G",
                                color = Color(0xFF4285F4),
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Text(
                                "Masuk dengan Google",
                                color = TextDark,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: RecipeViewModel) {
    val recipes by viewModel.allRecipes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var selectedCategory by remember { mutableStateOf("Indonesia") }

    val filteredRecipes = recipes.filter { recipe ->
        val matchesCategory = recipe.category.equals(selectedCategory, ignoreCase = true)
        val matchesSearch = searchQuery.isEmpty() || recipe.title.lowercase().contains(searchQuery.lowercase())
        matchesCategory && matchesSearch
    }

    // Default hero recipe is "Salmon Madu Bakar"
    val heroRecipe = recipes.find { it.id == "salmon_madu_bakar" } ?: recipes.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp)
    ) {
        // App top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { /* Simulation drawer open */ }) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Menu Drawer",
                    tint = PinkBrand,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "Food Recipe",
                style = MaterialTheme.typography.titleLarge,
                color = PinkBrand,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(2.dp, PinkBrand, CircleShape)
                    .clickable { viewModel.navigateTo(Screen.Profile) }
            ) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150",
                    contentDescription = "Profile Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Welcome titles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Halo, Koki!",
                style = MaterialTheme.typography.headlineLarge,
                color = TextDark,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Apa yang kita masak hari ini?",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted
            )
        }

        // Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Cari resep, bahan...", color = TextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search Icon",
                        tint = PinkBrand
                    )
                },
                trailingIcon = {
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryGradientStart)
                            .clickable { /* Filter open simulation */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Filter",
                            tint = PinkBrand,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PinkBrand,
                    unfocusedBorderColor = LightGreyBg,
                    focusedContainerColor = LightWarmBg,
                    unfocusedContainerColor = LightWarmBg
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_search_bar")
            )
        }

        // Recipe of the Day ("Resep Hari Ini")
        heroRecipe?.let { recipe ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Resep Hari Ini",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clickable { viewModel.navigateTo(Screen.Detail(recipe.id, Screen.Home)) }
                        .shadow(6.dp, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = White)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Image
                        AsyncImage(
                            model = getRecipeImageModel(recipe),
                            contentDescription = recipe.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Dark vignette overlay on bottom
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                                        startY = 180f
                                    )
                                )
                        )

                        // Content overlays
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp)
                        ) {
                            // Badges row
                            Row(
                                modifier = Modifier.padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PrimaryGradientStart)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Sehat",
                                        color = PinkBrand,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(White.copy(alpha = 0.25f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.AccessTime,
                                            contentDescription = "Clock",
                                            tint = White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = recipe.prepTime,
                                            color = White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Title
                            Text(
                                text = recipe.title,
                                color = White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Subtitle
                            Text(
                                text = recipe.description,
                                color = White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Horizontal Category Row (Indonesia, Barat, Makanan Penutup)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val categories = listOf("Indonesia", "Barat", "Makanan Penutup")
            items(categories) { category ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) PinkBrand else White)
                        .border(1.dp, if (isSelected) PinkBrand else LightGreyBg, RoundedCornerShape(20.dp))
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = category,
                        color = if (isSelected) White else TextDark,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Resep Populer Grid header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Resep Populer",
                style = MaterialTheme.typography.headlineMedium,
                color = TextDark,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Lihat Semua",
                color = PinkBrand,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { /* Simulation */ }
            )
        }

        // Grid (2 columns)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .heightIn(max = 500.dp) // Bound the height so it works perfectly in vertical scroll
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                userScrollEnabled = false // Let parent handle scrolling
            ) {
                items(filteredRecipes) { recipe ->
                    PopularRecipeCard(recipe = recipe, onClick = {
                        viewModel.navigateTo(Screen.Detail(recipe.id, Screen.Home))
                    }, onFavToggle = {
                        viewModel.toggleFavorite(recipe)
                    })
                }
            }
        }
    }
}

@Composable
fun PopularRecipeCard(
    recipe: RecipeEntity,
    onClick: () -> Unit,
    onFavToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(2.dp, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                AsyncImage(
                    model = getRecipeImageModel(recipe),
                    contentDescription = recipe.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Favorite button overlay on card
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(White.copy(alpha = 0.8f))
                        .clickable(onClick = onFavToggle),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Fav",
                        tint = PinkBrand,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = recipe.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Time
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = "Clock",
                            tint = TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = recipe.prepTime,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    // Rating
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Star",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = recipe.rating.toString(),
                            color = TextDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiSearchScreen(viewModel: RecipeViewModel) {
    val aiRecipes by viewModel.aiGeneratedRecipes.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val inputIngredients by viewModel.aiIngredientsInput.collectAsState()

    var activeTimeFilter by remember { mutableStateOf("Semua") }
    var inputText by remember { mutableStateOf("Ayam, Telur, Bawang") }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    val filteredAiRecipes = aiRecipes.filter { recipe ->
        if (activeTimeFilter == "Semua") true
        else if (activeTimeFilter == "< 15m") recipe.prepTime.replace("m", "").toIntOrNull()?.let { it < 15 } ?: true
        else if (activeTimeFilter == "15-30m") recipe.prepTime.replace("m", "").toIntOrNull()?.let { it in 15..30 } ?: true
        else if (activeTimeFilter == "30m+") recipe.prepTime.replace("m", "").toIntOrNull()?.let { it > 30 } ?: true
        else if (activeTimeFilter == "Mudah") recipe.difficulty.equals("Mudah", true)
        else if (activeTimeFilter == "Sedang") recipe.difficulty.equals("Sedang", true)
        else true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp)
    ) {
        // App top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = PinkBrand,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "Pencarian AI",
                style = MaterialTheme.typography.titleLarge,
                color = PinkBrand,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { }) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notification",
                    tint = TextDark,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Top Category Filters Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf("Semua", "< 15m", "15-30m", "30m+", "Mudah", "Sedang")
            items(filters) { filter ->
                val isSelected = activeTimeFilter == filter
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) PinkBrand else White)
                        .border(1.dp, if (isSelected) PinkBrand else LightGreyBg, RoundedCornerShape(16.dp))
                        .clickable { activeTimeFilter = filter }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = filter,
                        color = if (isSelected) White else TextDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // "Apa yang ada di dapurmu?" container card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .shadow(4.dp, RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Kitchen,
                        contentDescription = "Kitchen",
                        tint = PinkBrand,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Apa yang ada di dapurmu?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ayam, Telur, Bawang", color = TextMuted) },
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            viewModel.generateAiRecipes(inputText)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("ai_ingredients_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PinkBrand,
                        unfocusedBorderColor = LightGreyBg
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.generateAiRecipes(inputText)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PinkBrand),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("ai_generate_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Spark",
                                tint = White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Buat Resep",
                                color = White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI is loading states
        if (isGenerating) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = PinkBrand, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "AI sedang meracik resep terbaik...",
                    color = PinkBrand,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Mohon tunggu beberapa detik, Chef!",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }
        } else {
            // AI Results
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = "Kamu bisa membuat...",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (filteredAiRecipes.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LightWarmBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SoupKitchen,
                                contentDescription = "Cook",
                                tint = PinkBrand,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Belum ada rekomendasi.",
                                color = TextDark,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Masukkan bahan masakan di atas dan tekan 'Buat Resep' untuk memulai!",
                                color = TextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        filteredAiRecipes.forEach { recipe ->
                            AiRecipeRowCard(
                                recipe = recipe,
                                onClick = {
                                    viewModel.navigateTo(Screen.Detail(recipe.id, Screen.AiSearch))
                                },
                                onFavToggle = {
                                    viewModel.toggleFavorite(recipe)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiRecipeRowCard(
    recipe: RecipeEntity,
    onClick: () -> Unit,
    onFavToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(4.dp, RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                AsyncImage(
                    model = getRecipeImageModel(recipe),
                    contentDescription = recipe.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Favorite button icon overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(White.copy(alpha = 0.85f))
                        .clickable(onClick = onFavToggle),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Fav",
                        tint = PinkBrand,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = recipe.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Stats Chips row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Time chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(LightGreyBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = "Time",
                                tint = TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = recipe.prepTime, fontSize = 11.sp, color = TextDark, fontWeight = FontWeight.Medium)
                        }
                    }

                    // Difficulty chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(LightGreyBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.RestaurantMenu,
                                contentDescription = "Difficulty",
                                tint = TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = recipe.difficulty, fontSize = 11.sp, color = TextDark, fontWeight = FontWeight.Medium)
                        }
                    }

                    // Match chip (highlighted pink)
                    recipe.matchPercentage?.let { match ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryGradientStart)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = match,
                                color = PinkBrand,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(viewModel: RecipeViewModel, recipeId: String, fromScreen: Screen) {
    val recipeState by viewModel.selectedRecipe.collectAsState()
    var selectedTabIsIngredients by remember { mutableStateOf(true) }

    recipeState?.let { recipe ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 88.dp) // Leave space for Bottom button
            ) {
                // Header image with buttons
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                ) {
                    AsyncImage(
                        model = getRecipeImageModel(recipe),
                        contentDescription = recipe.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Overlay Vignette
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                                    startY = 0f
                                )
                            )
                    )

                    // Top Bar action controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateTo(fromScreen) },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(White.copy(alpha = 0.3f))
                        ) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = White)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { viewModel.toggleFavorite(recipe) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(White.copy(alpha = 0.3f))
                                    .testTag("detail_fav_button")
                            ) {
                                Icon(
                                    imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (recipe.isFavorite) PinkBrand else White
                                )
                            }

                            IconButton(
                                onClick = { /* Share */ },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(White.copy(alpha = 0.3f))
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share", tint = White)
                            }
                        }
                    }

                    // Image bottom badges overlay
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PinkBrand)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (recipe.id.contains("geprek") || recipe.id.contains("balado")) "Pedas" else "Sehat",
                                color = White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BlueAccent)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = recipe.category,
                                color = White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Title and description section
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextDark,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = recipe.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Stats indicators Row (Waktu, Kesulitan, Porsi, Kalori)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(2.dp, RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatIndicator(icon = Icons.Filled.AccessTime, label = "Waktu", value = recipe.prepTime)
                            Divider(modifier = Modifier.height(36.dp).width(1.dp), color = LightGreyBg)
                            StatIndicator(icon = Icons.Filled.RestaurantMenu, label = "Kesulitan", value = recipe.difficulty)
                            Divider(modifier = Modifier.height(36.dp).width(1.dp), color = LightGreyBg)
                            StatIndicator(icon = Icons.Filled.People, label = "Porsi", value = "${recipe.servings}")
                            Divider(modifier = Modifier.height(36.dp).width(1.dp), color = LightGreyBg)
                            StatIndicator(icon = Icons.Filled.LocalFireDepartment, label = "Kalori", value = "${recipe.calories}")
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Tab Toggle (Bahan-bahan vs Langkah-langkah)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(LightGreyBg)
                            .padding(4.dp)
                    ) {
                        TabToggleButton(
                            label = "Bahan-bahan",
                            isSelected = selectedTabIsIngredients,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTabIsIngredients = true }
                        )
                        TabToggleButton(
                            label = "Langkah-langkah",
                            isSelected = !selectedTabIsIngredients,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTabIsIngredients = false }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Content based on selected tab
                    if (selectedTabIsIngredients) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            recipe.getIngredients().forEach { ingredient ->
                                IngredientRowItem(ingredient = ingredient)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            recipe.getSteps().forEachIndexed { index, step ->
                                StepRowItem(index = index + 1, step = step)
                            }
                        }
                    }
                }
            }

            // Big Sticky Bottom Button "Mulai Memasak"
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, White.copy(alpha = 0.9f)),
                            startY = 0f
                        )
                    )
                    .padding(24.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(Screen.Guide(recipe.id, 0)) },
                    colors = ButtonDefaults.buttonColors(containerColor = PinkBrand),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_cooking_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mulai Memasak",
                            color = White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatIndicator(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(imageVector = icon, contentDescription = label, tint = PinkBrand, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, color = TextMuted)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
    }
}

@Composable
fun TabToggleButton(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) White else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) PinkBrand else TextMuted
        )
    }
}

@Composable
fun IngredientRowItem(ingredient: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                // Circular icon representation for each ingredient type
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LightWarmBg),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when {
                        ingredient.lowercase().contains("ayam") -> Icons.Filled.SoupKitchen
                        ingredient.lowercase().contains("bawang") -> Icons.Filled.Spa
                        ingredient.lowercase().contains("cabai") || ingredient.lowercase().contains("pedas") -> Icons.Filled.LocalFireDepartment
                        ingredient.lowercase().contains("salmon") || ingredient.lowercase().contains("ikan") -> Icons.Filled.SetMeal
                        else -> Icons.Filled.Eco
                    }
                    Icon(imageVector = icon, contentDescription = ingredient, tint = PinkBrand, modifier = Modifier.size(20.dp))
                }

                Spacer(modifier = Modifier.width(16.dp))

                val parts = ingredient.split("(")
                val name = parts.firstOrNull()?.trim() ?: ingredient
                val detail = parts.getOrNull(1)?.replace(")", "")?.trim() ?: ""

                Column {
                    Text(
                        text = name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                    if (detail.isNotEmpty()) {
                        Text(
                            text = detail,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            // Mock quantity right aligned
            val qty = ingredient.split(" ").lastOrNull()?.replace("(", "")?.replace(")", "") ?: ""
            if (qty.isNotEmpty() && qty.any { it.isDigit() }) {
                Text(
                    text = qty,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }
        }
    }
}

@Composable
fun StepRowItem(index: Int, step: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(PinkBrand),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$index",
                color = White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = step,
            fontSize = 14.sp,
            color = TextDark,
            lineHeight = 22.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun GuideScreen(viewModel: RecipeViewModel, recipeId: String, currentStepIdx: Int) {
    val recipeState by viewModel.selectedRecipe.collectAsState()
    val timerSeconds by viewModel.timerSeconds.collectAsState()
    val isTimerRunning by viewModel.isTimerRunning.collectAsState()

    var activeStep by remember { mutableStateOf(currentStepIdx) }
    var showCompletionDialog by remember { mutableStateOf(false) }

    recipeState?.let { recipe ->
        val steps = recipe.getSteps()
        val step = steps.getOrNull(activeStep) ?: "Selesai Memasak!"

        Scaffold(
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.navigateTo(Screen.Detail(recipeId, Screen.Home)) }) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Tutup", tint = TextDark)
                    }

                    Text(
                        text = "Langkah ${activeStep + 1} dari ${steps.size}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    IconButton(onClick = { /* Voice assistant simulation */ }) {
                        Icon(imageVector = Icons.Filled.Mic, contentDescription = "Voice Guidance", tint = PinkBrand)
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Image and description Card
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .shadow(4.dp, RoundedCornerShape(24.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Step Image representation
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            ) {
                                AsyncImage(
                                    model = getRecipeImageModel(recipe),
                                    contentDescription = "Step Image",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Centered Play Button overlay
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(White.copy(alpha = 0.8f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Play instruction",
                                        tint = PinkBrand
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Step details
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = if (activeStep == 0) "Persiapan Bahan" else if (activeStep == steps.size - 1) "Sajikan Hidangan" else "Bersihkan dan Bumbu",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                Text(
                                    text = step,
                                    fontSize = 15.sp,
                                    color = TextMuted,
                                    lineHeight = 24.sp
                                )
                            }

                            // Timer container (if dynamic resting step or general timer)
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = LightWarmBg),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(PrimaryGradientStart),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Timer,
                                                contentDescription = "Timer",
                                                tint = PinkBrand
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(text = "Waktu Istirahat", fontSize = 11.sp, color = TextMuted)
                                            val minutes = timerSeconds / 60
                                            val seconds = timerSeconds % 60
                                            val timeStr = String.format("%02d:%02d", minutes, seconds)
                                            Text(text = timeStr, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PinkBrand)
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            if (isTimerRunning) viewModel.stopTimer() else viewModel.startTimer()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PinkBrand),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(text = if (isTimerRunning) "Jeda" else "Mulai", color = White)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Previous / Next Steps navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Sebelumnya
                        OutlinedButton(
                            onClick = {
                                if (activeStep > 0) activeStep--
                            },
                            enabled = activeStep > 0,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, PinkBrand),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkBrand),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text(text = "Sebelumnya", fontWeight = FontWeight.Bold)
                        }

                        // Langkah Berikutnya
                        Button(
                            onClick = {
                                if (activeStep < steps.size - 1) {
                                    activeStep++
                                } else {
                                    showCompletionDialog = true
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PinkBrand),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(50.dp)
                                .testTag("next_step_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (activeStep == steps.size - 1) "Selesai Memasak!" else "Langkah Berikutnya",
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                                if (activeStep < steps.size - 1) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Filled.ArrowForward, contentDescription = "Next", tint = White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCompletionDialog) {
        AlertDialog(
            onDismissRequest = { showCompletionDialog = false },
            title = { Text("Selamat!", color = PinkBrand, fontWeight = FontWeight.Bold) },
            text = { Text("Anda telah menyelesaikan langkah memasak ini dengan sempurna. Selamat menikmati masakan Anda!") },
            confirmButton = {
                Button(
                    onClick = {
                        showCompletionDialog = false
                        viewModel.navigateTo(Screen.Home, clearStack = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PinkBrand)
                ) {
                    Text("Terima Kasih!", color = White)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun SavedScreen(viewModel: RecipeViewModel) {
    val favorites by viewModel.favoriteRecipes.collectAsState()
    var selectedTabAllFavorites by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp)
    ) {
        // App top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(2.dp, PinkBrand, CircleShape)
            ) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150",
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = "Food Recipe",
                style = MaterialTheme.typography.titleLarge,
                color = PinkBrand,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { }) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notification",
                    tint = TextDark,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Screen title
        Text(
            text = "Tersimpan",
            style = MaterialTheme.typography.headlineLarge,
            color = TextDark,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        // Tab switches (Semua Favorit vs Koleksi Saya)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LightGreyBg)
                .padding(4.dp)
        ) {
            TabToggleButton(
                label = "Semua Favorit",
                isSelected = selectedTabAllFavorites,
                modifier = Modifier.weight(1f),
                onClick = { selectedTabAllFavorites = true }
            )
            TabToggleButton(
                label = "Koleksi Saya",
                isSelected = !selectedTabAllFavorites,
                modifier = Modifier.weight(1f),
                onClick = { selectedTabAllFavorites = false }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid of favorites
        if (!selectedTabAllFavorites) {
            // Collection Empty State
            EmptyStateSaved(title = "Koleksi Kosong", desc = "Anda belum mengelompokkan resep ke dalam folder koleksi khusus.")
        } else if (favorites.isEmpty()) {
            EmptyStateSaved(title = "Belum Ada Favorit", desc = "Klik ikon hati di resep favorit Anda untuk menyimpannya di sini!")
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .heightIn(max = 1000.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    userScrollEnabled = false
                ) {
                    items(favorites) { recipe ->
                        PopularRecipeCard(recipe = recipe, onClick = {
                            viewModel.navigateTo(Screen.Detail(recipe.id, Screen.Saved))
                        }, onFavToggle = {
                            viewModel.toggleFavorite(recipe)
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateSaved(title: String, desc: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.FavoriteBorder,
            contentDescription = "Empty",
            tint = PinkBrand,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextDark,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = desc,
            color = TextMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun ProfileScreen(viewModel: RecipeViewModel) {
    val recentlyViewed by viewModel.recentlyViewed.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp)
    ) {
        // App top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(imageVector = Icons.Filled.Close, contentDescription = "Tutup", tint = TextDark)
            }
            Text(
                text = "Food Recipe",
                style = MaterialTheme.typography.titleLarge,
                color = PinkBrand,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { }) {
                Icon(imageVector = Icons.Outlined.Notifications, contentDescription = "Notification", tint = TextDark)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Center Avatar Profile of Chef Bulan
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(110.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(3.dp, PinkBrand, CircleShape)
                ) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150",
                        contentDescription = "Chef Bulan avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Camera edit floating badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(PinkBrand)
                        .clickable { /* Action edit */ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = "Edit Profile Picture",
                        tint = White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Name
            Text(
                text = "Chef Bulan",
                style = MaterialTheme.typography.titleLarge,
                color = TextDark,
                fontWeight = FontWeight.Bold
            )

            // Subtitle Tagline
            Text(
                text = "Pecinta masakan rumah",
                fontSize = 14.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Outlined edit profile button
            OutlinedButton(
                onClick = { /* Simulation Edit */ },
                border = BorderStroke(1.dp, PinkBrand),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkBrand),
                modifier = Modifier
                    .width(160.dp)
                    .height(40.dp)
            ) {
                Text(text = "Edit Profil", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Stats row (42 resep saya, 1.2k pengikut, 340 mengikuti)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .shadow(2.dp, RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileStatItem(number = "42", label = "RESEP SAYA")
                Divider(modifier = Modifier.height(30.dp).width(1.dp), color = LightGreyBg)
                ProfileStatItem(number = "1.2k", label = "PENGIKUT")
                Divider(modifier = Modifier.height(30.dp).width(1.dp), color = LightGreyBg)
                ProfileStatItem(number = "340", label = "MENGIKUTI")
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Recently Viewed section
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Baru Saja Dilihat",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextDark,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lihat Semua",
                    color = PinkBrand,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { /* Simulation */ }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(recentlyViewed) { recipe ->
                    RecentlyViewedCard(recipe = recipe, onClick = {
                        viewModel.navigateTo(Screen.Detail(recipe.id, Screen.Profile))
                    })
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Menu List Items (Pengaturan Akun, Preferensi Diet, Hubungi Kami, Keluar)
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .shadow(2.dp, RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                ProfileMenuItem(icon = Icons.Filled.Settings, label = "Pengaturan Akun", onClick = {})
                Divider(color = LightGreyBg, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileMenuItem(icon = Icons.Filled.MenuBook, label = "Preferensi Diet", onClick = {})
                Divider(color = LightGreyBg, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileMenuItem(icon = Icons.Filled.Chat, label = "Hubungi Kami", onClick = {})
                Divider(color = LightGreyBg, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileMenuItem(
                    icon = Icons.Filled.ExitToApp,
                    label = "Keluar",
                    tint = PinkBrand,
                    onClick = {
                        viewModel.navigateTo(Screen.Login, clearStack = true)
                    },
                    modifier = Modifier.testTag("logout_button")
                )
            }
        }
    }
}

@Composable
fun ProfileStatItem(number: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = number, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PinkBrand)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
    }
}

@Composable
fun RecentlyViewedCard(recipe: RecipeEntity, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = Modifier
            .width(180.dp)
            .clickable(onClick = onClick)
            .shadow(1.dp, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                AsyncImage(
                    model = getRecipeImageModel(recipe),
                    contentDescription = recipe.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Favorite tiny circle badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(White.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Fav",
                        tint = PinkBrand,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = recipe.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.AccessTime, contentDescription = "Time", tint = TextMuted, modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = recipe.prepTime, fontSize = 10.sp, color = TextMuted)
                }
            }
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = TextDark,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(LightWarmBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = label, tint = if (tint == PinkBrand) PinkBrand else PinkBrand, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, fontSize = 15.sp, color = tint, fontWeight = FontWeight.SemiBold)
        }

        if (tint != PinkBrand) {
            Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = "Go", tint = TextMuted, modifier = Modifier.size(20.dp))
        }
    }
}
