package com.example.smartfinance.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "promo_codes")
data class PromoCode(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val storeName: String,     // Магазин или сервис (Самокат, Ozon, Додо)
    val code: String,          // Сам промокод (например, SKIDKA500)
    val discountInfo: String,  // Описание выгоды ("Скидка 500 ₽ от 1500 ₽")
    val expiryDate: String     // Срок действия ("до 31.12.2026")
)