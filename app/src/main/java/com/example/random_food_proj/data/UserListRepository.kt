package com.example.random_food_proj.data

import android.content.Context
import android.provider.Settings
import com.google.firebase.firestore.FirebaseFirestore

class UserListRepository(private val context: Context) {

    private val db = FirebaseFirestore.getInstance()

    private val deviceId: String
        get() = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )

    private fun listsCollection() =
        db.collection("userLists").document(deviceId).collection("lists")

    fun getLists(onResult: (List<UserList>) -> Unit) {
        listsCollection().get()
            .addOnSuccessListener { snapshot ->
                val lists = snapshot.map { doc ->
                    doc.toObject(UserList::class.java).also { it.id = doc.id }
                }
                onResult(lists)
            }
            .addOnFailureListener { onResult(emptyList()) }
    }

    fun createList(name: String, onResult: (String) -> Unit) {
        val newList = UserList(name = name, items = emptyList())
        listsCollection().add(newList)
            .addOnSuccessListener { ref -> onResult(ref.id) }
            .addOnFailureListener { onResult("") }
    }

    fun addItem(listId: String, item: String, onDone: () -> Unit) {
        val ref = listsCollection().document(listId)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            val current = snap.toObject(UserList::class.java)?.items?.toMutableList()
                ?: mutableListOf()
            current.add(item)
            tx.update(ref, "items", current)
        }.addOnSuccessListener { onDone() }
    }

    fun removeItem(listId: String, item: String, onDone: () -> Unit) {
        val ref = listsCollection().document(listId)
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            val current = snap.toObject(UserList::class.java)?.items?.toMutableList()
                ?: mutableListOf()
            current.remove(item)
            tx.update(ref, "items", current)
        }.addOnSuccessListener { onDone() }
    }

    fun deleteList(listId: String, onDone: () -> Unit) {
        listsCollection().document(listId).delete()
            .addOnSuccessListener { onDone() }
    }

    fun createListWithItems(name: String, items: List<String>, icon: String, onDone: () -> Unit) {
        val newList = UserList(name = name, items = items, icon = icon)
        listsCollection().add(newList)
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onDone() }
    }

    fun updateList(listId: String, name: String, items: List<String>, icon: String, onDone: () -> Unit) {
        listsCollection().document(listId)
            .update(mapOf("name" to name, "items" to items, "icon" to icon))
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onDone() }
    }
}