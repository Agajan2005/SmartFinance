package com.example.smartfinance.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscriptions")
data class Subscription(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,          // Название (Яндекс Плюс, Spotify, VPN)
    val price: Double,         // Стоимость списания
    val billingDay: Int,       // Число месяца, когда списываются деньги (от 1 до 31)
    val category: String       // Категория (Развлечения, Связь и т.д.)
)