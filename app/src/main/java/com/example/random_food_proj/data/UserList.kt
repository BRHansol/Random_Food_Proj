package com.example.random_food_proj.data

data class UserList(
    var id: String = "",
    var name: String = "",
    var items: List<String> = emptyList(),
    var icon: String = "noodle"
)