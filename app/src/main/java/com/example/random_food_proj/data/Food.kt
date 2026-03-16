package com.example.random_food_proj.model

data class Food(
    var id: String = "",
    var name: String = "",
    var category: String = "",
    var spicy: Boolean = false,
    var meat: String = "",
    var type: String = ""     // "ข้าว", "เส้น", "ซุป", "ทอด", "ผัด", "ย่าง"
)