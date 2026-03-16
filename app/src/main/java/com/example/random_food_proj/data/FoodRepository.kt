package com.example.random_food_proj.data

import com.example.random_food_proj.model.Food
import com.google.firebase.firestore.FirebaseFirestore

class FoodRepository {

    private val db = FirebaseFirestore.getInstance()

    fun getAllFoods(onResult: (List<Food>) -> Unit) {
        db.collection("foods")
            .get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.map { doc ->
                    doc.toObject(Food::class.java).also { it.id = doc.id }
                }
                onResult(list)
            }
            .addOnFailureListener {
                onResult(emptyList())
            }
    }

    fun addFood(food: Food) {
        db.collection("foods").add(food)
    }

    fun deleteFood(foodId: String) {
        db.collection("foods").document(foodId).delete()
    }

    fun updateFood(food: Food) {
        db.collection("foods").document(food.id).set(food)
    }
}