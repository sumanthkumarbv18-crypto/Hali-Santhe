package com.mindmatrix.hallisanthe.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun getAllProducts(): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE name LIKE '%' || :searchQuery || '%' ORDER BY id DESC")
    fun searchProducts(searchQuery: String): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE category = :category ORDER BY id DESC")
    fun getProductsByCategory(category: String): LiveData<List<Product>>

    @Insert
    suspend fun insertProduct(product: Product)
}
