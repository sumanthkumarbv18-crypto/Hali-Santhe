package com.mindmatrix.hallisanthe.data

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "products")
@Parcelize
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String = "",
    val price: Double,
    val category: String,
    val imagePath: String,
    val stockQuantity: Int = 1,
    val sellerPhone: String = "1234567890",
    val villageLocation: String = "Rural Karnataka",
    val uploadDate: Long = System.currentTimeMillis()
) : Parcelable
