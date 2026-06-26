package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [RecipeEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "food_recipe_database"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.recipeDao())
                }
            }
        }

        suspend fun populateDatabase(recipeDao: RecipeDao) {
            val defaultRecipes = listOf(
                RecipeEntity(
                    id = "salmon_madu_bakar",
                    title = "Salmon Madu Bakar",
                    description = "Keseimbangan manis dan gurih yang sempurna, hidangan salmon cepat saji yang kaya akan omega-3 dan dilapisi madu yang mengkilap.",
                    imageUrl = "https://images.unsplash.com/photo-1485921325814-a5341a971f7a?w=600",
                    prepTime = "35m",
                    difficulty = "Mudah",
                    servings = 2,
                    calories = 450,
                    category = "Barat",
                    rating = 4.9f,
                    ingredientsRaw = "Paha Salmon Fillet (300g);;;Madu Murni (2 sdm);;;Kecap Manis Rendah Natrium (1 sdm);;;Bawang Putih (2 siung, parut);;;Jeruk Nipis (1 pcs);;;Mentega Leleh (1 sdm);;;Garam & Merica Bubuk (secukupnya)",
                    stepsRaw = "Bersihkan fillet salmon dan keringkan seluruh permukaannya secara menyeluruh dengan tisu dapur.;;;Campurkan madu, kecap manis, bawang putih parut, garam, merica bubuk, dan mentega leleh dalam mangkuk kecil.;;;Oleskan bumbu madu tersebut ke permukaan salmon hingga merata. Diamkan selama 10 menit agar bumbu meresap.;;;Panggang di oven dengan suhu 200 derajat C selama 15-20 menit atau pan-sear di atas teflon hingga kecokelatan.;;;Sajikan hangat dengan kucuran jeruk nipis segar di atasnya."
                ),
                RecipeEntity(
                    id = "nasi_goreng_autentik",
                    title = "Nasi Goreng Autentik",
                    description = "Nasi goreng tradisional Indonesia yang harum dengan kecap manis aromatik, disajikan dengan telur mata sapi setengah matang yang lumer.",
                    imageUrl = "https://images.unsplash.com/photo-1512058564366-18510be2db19?w=500",
                    prepTime = "20m",
                    difficulty = "Mudah",
                    servings = 2,
                    calories = 550,
                    category = "Indonesia",
                    rating = 4.9f,
                    ingredientsRaw = "Nasi Putih Dingin (2 piring);;;Bawang Merah (4 siung);;;Bawang Putih (3 siung);;;Kecap Manis Premium (3 sdm);;;Telur Ayam (2 butir);;;Cabai Merah Keriting (2 buah);;;Garam & Kaldu Jamur (secukupnya);;;Minyak Goreng (secukupnya)",
                    stepsRaw = "Haluskan bawang merah, bawang putih, dan cabai merah keriting menggunakan cobek atau blender.;;;Panaskan sedikit minyak, lalu tumis bumbu halus tersebut hingga berbau harum dan matang sempurna.;;;Masukkan satu butir telur ayam ke dalam wajan, lalu buat orak-arik kasar bersama bumbu tumis.;;;Masukkan nasi putih dingin (sebaiknya nasi sisa semalam agar tidak terlalu lembek). Aduk merata.;;;Tambahkan kecap manis, garam, dan kaldu jamur. Aduk cepat dengan api besar hingga bumbu meresap.;;;Sajikan nasi goreng hangat di piring dengan hiasan telur mata sapi goreng di atasnya."
                ),
                RecipeEntity(
                    id = "mangkuk_sayuran_segar",
                    title = "Mangkuk Sayuran Segar",
                    description = "Mangkuk penuh nutrisi dengan sayuran hijau segar, ubi jalar panggang, edamame manis, kol ungu, dan siraman saus kacang gurih.",
                    imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=500",
                    prepTime = "15m",
                    difficulty = "Mudah",
                    servings = 1,
                    calories = 320,
                    category = "Barat",
                    rating = 4.8f,
                    ingredientsRaw = "Bayam Segar Muda (50g);;;Ubi Jalar (100g, potong dadu & panggang);;;Edamame Kupas Rebus (50g);;;Kol Ungu (30g, iris tipis);;;Kacang Polong Rebus (30g);;;Saus Wijen Sangrai (2 sdm);;;Kacang Mete Panggang (1 sdm, hancurkan kasar)",
                    stepsRaw = "Cuci bersih bayam segar muda dan tiriskan hingga benar-benar kering.;;;Susun bayam segar di bagian dasar mangkuk saji sebagai fondasi utama.;;;Letakkan ubi jalar panggang, edamame manis rebus, kacang polong, dan irisan tipis kol ungu secara berdampingan di atas bayam agar terlihat cantik.;;;Taburi bagian atasnya dengan kacang mete panggang yang telah dihancurkan kasar untuk menambah tekstur renyah.;;;Siram dengan saus wijen sangrai secara merata sesaat sebelum disajikan."
                ),
                RecipeEntity(
                    id = "kue_lava_cokelat",
                    title = "Kue Lava Cokelat",
                    description = "Kue cokelat panggang lembut di luar dengan cokelat hangat melimpah meleleh di dalamnya yang memanjakan lidah.",
                    imageUrl = "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=500",
                    prepTime = "45m",
                    difficulty = "Sedang",
                    servings = 2,
                    calories = 480,
                    category = "Makanan Penutup",
                    rating = 4.9f,
                    ingredientsRaw = "Dark Cooking Chocolate (100g, cincang);;;Mentega Butter (50g);;;Tepung Terigu Protein Sedang (3 sdm);;;Gula Pasir Halus (3 sdm);;;Telur Ayam Utuh (2 butir);;;Cokelat Bubuk Premium (1 sdm);;;Garam Halus (sejumput)",
                    stepsRaw = "Tim cincangan cokelat hitam dan mentega butter di atas air panas hingga meleleh sepenuhnya, sisihkan.;;;Kocok telur ayam utuh dan gula pasir halus menggunakan whisk atau mixer hingga memucat dan mengembang.;;;Tuang lelehan cokelat hangat perlahan ke dalam kocokan telur sambil diaduk lipat (aduk balik) secara perlahan.;;;Tambahkan tepung terigu, cokelat bubuk, dan sejumput garam sambil diayak. Aduk rata menggunakan spatula.;;;Olesi cetakan aluminium foil dengan mentega dan taburi sedikit cokelat bubuk agar tidak lengket. Tuang adonan hingga 3/4 penuh.;;;Panggang dalam oven yang sudah dipanaskan pada suhu 200 derajat C selama 10-12 menit hingga bagian pinggir kokoh namun tengah bergoyang.;;;Balik kue ke piring saji secara perlahan, taburi gula halus, dan sajikan segera selagi hangat."
                ),
                RecipeEntity(
                    id = "steak_ribeye_klasik",
                    title = "Steak Ribeye Klasik",
                    description = "Steak ribeye premium yang dipanggang dengan mentega butter berkualitas tinggi, bawang putih, dan rosemary segar untuk rasa gurih yang mendalam.",
                    imageUrl = "https://images.unsplash.com/photo-1544025162-d76694265947?w=500",
                    prepTime = "30m",
                    difficulty = "Sedang",
                    servings = 1,
                    calories = 620,
                    category = "Barat",
                    rating = 4.7f,
                    ingredientsRaw = "Daging Ribeye Steak Premium (250g);;;Mentega Butter Gurih (2 sdm);;;Bawang Putih (3 siung, geprek kasar);;;Rosemary Segar (2 tangkai);;;Garam Kasar (secukupnya);;;Merica Hitam Butiran (secukupnya, tumbuk kasar)",
                    stepsRaw = "Keringkan daging ribeye dengan tisu dapur hingga permukaannya benar-benar kering. Taburi garam kasar dan merica hitam butiran di kedua sisi.;;;Panaskan wajan anti lengket tebal (pan cast iron) dengan api besar hingga benar-benar panas dan mulai sedikit berasap.;;;Letakkan daging steak di wajan, panggang selama 2-3 menit tanpa digeser agar terbentuk kerak (searing) kecokelatan yang gurih.;;;Balik daging steak, lalu masukkan mentega butter, bawang putih geprek kasar, dan tangkai rosemary segar ke dalam wajan.;;;Miringkan sedikit wajan, lalu sendokkan (baste) mentega cair berbusa ke atas permukaan steak secara terus menerus selama 2 menit.;;;Angkat steak dari wajan dan biarkan beristirahat (resting) di atas talenan selama 5 menit agar jus daging terkunci di dalam sebelum diiris."
                ),
                RecipeEntity(
                    id = "ayam_geprek",
                    title = "Ayam Geprek",
                    description = "Kuliner populer Indonesia berupa ayam goreng tepung renyah yang digeprek bersama sambal bawang putih cabai rawit melimpah yang ekstra pedas.",
                    imageUrl = "https://images.unsplash.com/photo-1562967914-608f82629710?w=500",
                    prepTime = "45m",
                    difficulty = "Sedang",
                    servings = 4,
                    calories = 520,
                    category = "Indonesia",
                    rating = 4.8f,
                    ingredientsRaw = "Paha Ayam Fillet (500g);;;Siung Bawang Putih (6 pcs);;;Cabai Rawit Merah (15 pcs);;;Tepung Terigu Serbaguna (150g);;;Tepung Maizena (2 sdm);;;Susu Cair Dingin (100ml, untuk adonan basah);;;Garam, Lada & Kaldu Bubuk (secukupnya);;;Minyak Goreng Melimpah (secukupnya)",
                    stepsRaw = "Bumbui paha ayam dengan sedikit garam, lada, dan bawang putih halus. Diamkan selama 15 menit agar bumbu meresap.;;;Bagi tepung terigu, maizena, garam, lada, dan kaldu bubuk menjadi dua bagian: adonan kering dan adonan basah (dicampur susu cair dingin).;;;Gulingkan paha ayam dalam adonan kering, celupkan ke adonan basah, lalu gulingkan kembali ke adonan kering sambil dicubit-cubit agar kriting.;;;Goreng ayam dalam minyak panas melimpah (deep fry) hingga berwarna kuning keemasan, tiriskan.;;;Ulek kasar bawang putih, cabai rawit merah, garam, dan kaldu bubuk di cobek. Siram dengan 2 sendok makan minyak goreng panas mendidih.;;;Letakkan ayam goreng renyah panas di atas cobek sambal bawang tersebut, lalu tumbuk/geprek hingga hancur merata."
                ),
                RecipeEntity(
                    id = "sate_ayam",
                    title = "Sate Ayam",
                    description = "Sate ayam panggang arang khas Madura yang disajikan dengan bumbu kacang gurih manis, irisan bawang merah, cabai rawit, dan kecap manis.",
                    imageUrl = "https://images.unsplash.com/photo-1529042410759-befb1204b468?w=500",
                    prepTime = "45m",
                    difficulty = "Sedang",
                    servings = 3,
                    calories = 490,
                    category = "Indonesia",
                    rating = 4.8f,
                    ingredientsRaw = "Daging Dada Ayam (400g, potong dadu);;;Tusuk Sate (secukupnya);;;Kacang Tanah Goreng (150g, haluskan);;;Bawang Putih (3 siung);;;Bawang Merah (5 siung);;;Kemiri Sangrai (2 butir);;;Gula Merah Sisir (1 sdm);;;Kecap Manis (5 sdm);;;Garam (secukupnya)",
                    stepsRaw = "Tusuk potongan daging ayam dadu ke tusuk sate yang sudah disiapkan (masing-masing 4-5 potong).;;;Haluskan bawang putih, bawang merah, kemiri sangrai, dan garam. Campurkan dengan kacang tanah goreng yang sudah dihaluskan air, gula merah, dan kecap manis.;;;Masak bumbu kacang tersebut dengan sedikit air di atas api kecil hingga mengeluarkan minyak dan mengental, angkat.;;;Ambil 2 sdm bumbu kacang, campurkan dengan 1 sdm kecap manis untuk bumbu olesan sate.;;;Oles sate ayam dengan bumbu olesan, lalu bakar di atas panggangan hingga matang kecokelatan dan harum.;;;Sajikan sate ayam dengan siraman sisa bumbu kacang gurih, taburan bawang merah iris, dan kecap manis."
                )
            )
            recipeDao.insertRecipes(defaultRecipes)
        }
    }
}
