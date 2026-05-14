package com.mindmatrix.hallisanthe.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Product::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "halli_santhe_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(SeedDatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database.productDao())
                }
            }
        }

        suspend fun populateDatabase(productDao: ProductDao) {
            val pkg = "com.mindmatrix.hallisanthe"
            val sampleProducts = listOf(
                Product(
                    name = "Channapatna Wooden Toys",
                    description = "Handcrafted lacquerware toys from the heritage town of Channapatna. Made using traditional ivory wood and natural vegetable dyes, these GI-tagged toys are safe for children and perfect as gifts.",
                    price = 450.0,
                    category = "Toys",
                    imagePath = "android.resource://$pkg/drawable/product_toys",
                    stockQuantity = 12,
                    sellerPhone = "9876543210",
                    villageLocation = "Channapatna, Ramanagara"
                ),
                Product(
                    name = "Mysore Silk Saree",
                    description = "Authentic Mysore silk saree with pure gold zari work. Handwoven by master weavers using traditional pit looms passed down through generations.",
                    price = 8500.0,
                    category = "Clothes",
                    imagePath = "android.resource://$pkg/drawable/product_clothes",
                    stockQuantity = 3,
                    sellerPhone = "9876543211",
                    villageLocation = "T. Narasipura, Mysuru"
                ),
                Product(
                    name = "Terracotta Water Pot",
                    description = "Traditional clay water pot hand-shaped by village potters. Keeps water naturally cool and adds an earthy flavor. Eco-friendly alternative to plastic.",
                    price = 320.0,
                    category = "Pottery",
                    imagePath = "android.resource://$pkg/drawable/product_pottery",
                    stockQuantity = 25,
                    sellerPhone = "9876543212",
                    villageLocation = "Kundapur, Udupi"
                ),
                Product(
                    name = "Organic Turmeric Powder",
                    description = "Pure organic turmeric grown without pesticides in the fertile lands of Sakleshpur. Sun-dried and stone-ground for maximum flavour and health benefits.",
                    price = 180.0,
                    category = "Organic",
                    imagePath = "android.resource://$pkg/drawable/product_organic",
                    stockQuantity = 50,
                    sellerPhone = "9876543213",
                    villageLocation = "Sakleshpur, Hassan"
                ),
                Product(
                    name = "Bamboo Craft Basket",
                    description = "Intricately woven bamboo basket by tribal artisans of Western Ghats. Eco-friendly and perfect for storage, home décor, or gifting.",
                    price = 280.0,
                    category = "Handicrafts",
                    imagePath = "android.resource://$pkg/drawable/product_handicrafts",
                    stockQuantity = 18,
                    sellerPhone = "9876543214",
                    villageLocation = "Siddapur, Uttara Kannada"
                ),
                Product(
                    name = "Hand-woven Cotton Rug",
                    description = "Traditional Dharwad hand-woven cotton rug with vibrant geometric patterns using natural dyes. A masterpiece of Karnataka's textile heritage.",
                    price = 1200.0,
                    category = "Handicrafts",
                    imagePath = "android.resource://$pkg/drawable/product_rug",
                    stockQuantity = 7,
                    sellerPhone = "9876543215",
                    villageLocation = "Gadag-Betageri, Gadag"
                ),
                Product(
                    name = "Ragi Mudde Mix",
                    description = "Ready-to-cook finger millet flour sourced directly from Mandya farmers. Rich in calcium, iron, and fiber. A staple of Karnataka cuisine.",
                    price = 120.0,
                    category = "Food Items",
                    imagePath = "android.resource://$pkg/drawable/product_food",
                    stockQuantity = 40,
                    sellerPhone = "9876543216",
                    villageLocation = "Mandya"
                ),
                Product(
                    name = "Sandalwood Figurine",
                    description = "Hand-carved sandalwood figurine by master Mysore artisans. Each piece is unique with intricate detailing and carries the divine fragrance of pure sandalwood.",
                    price = 2200.0,
                    category = "Handicrafts",
                    imagePath = "android.resource://$pkg/drawable/product_sandalwood",
                    stockQuantity = 5,
                    sellerPhone = "9876543217",
                    villageLocation = "Arakere, Mysuru"
                )
            )

            for (product in sampleProducts) {
                productDao.insertProduct(product)
            }
        }
    }
}
