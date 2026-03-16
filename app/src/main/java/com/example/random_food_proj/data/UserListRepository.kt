package com.example.random_food_proj.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserListRepository(private val context: Context) {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ได้ uid จาก Anonymous Auth
    private fun getUid(onReady: (String) -> Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            onReady(currentUser.uid)
        } else {
            auth.signInAnonymously()
                .addOnSuccessListener { result ->
                    onReady(result.user!!.uid)
                }
                .addOnFailureListener {
                    // fallback ใช้ ANDROID_ID ถ้า auth ล้มเหลว
                    val androidId = android.provider.Settings.Secure.getString(
                        context.contentResolver,
                        android.provider.Settings.Secure.ANDROID_ID
                    )
                    onReady(androidId)
                }
        }
    }

//    ใช้ ANDROID_ID
//    private val deviceId: String
//        get() = Settings.Secure.getString(
//            context.contentResolver,
//            Settings.Secure.ANDROID_ID
//        )

    private fun listsCollection(uid: String) =
        db.collection("userLists").document(uid).collection("lists")

    fun getLists(onResult: (List<UserList>) -> Unit) {
        getUid { uid ->
            listsCollection(uid).get()
                .addOnSuccessListener { snapshot ->
                    val lists = snapshot.map { doc ->
                        doc.toObject(UserList::class.java).also { it.id = doc.id }
                    }
                    onResult(lists)
                }
                .addOnFailureListener { onResult(emptyList()) }
        }
    }

    fun createList(name: String, onResult: (String) -> Unit) {
        getUid { uid ->
            val newList = UserList(name = name, items = emptyList())
            listsCollection(uid).add(newList)
                .addOnSuccessListener { ref -> onResult(ref.id) }
                .addOnFailureListener { onResult("") }
        }
    }

    fun createListWithItems(name: String, items: List<String>, icon: String, onDone: () -> Unit) {
        getUid { uid ->
            val newList = UserList(name = name, items = items, icon = icon)
            listsCollection(uid).add(newList)
                .addOnSuccessListener { onDone() }
                .addOnFailureListener { onDone() }
        }
    }

    fun updateList(listId: String, name: String, items: List<String>, icon: String, onDone: () -> Unit) {
        getUid { uid ->
            listsCollection(uid).document(listId)
                .update(mapOf("name" to name, "items" to items, "icon" to icon))
                .addOnSuccessListener { onDone() }
                .addOnFailureListener { onDone() }
        }
    }

    fun addItem(listId: String, item: String, onDone: () -> Unit) {
        getUid { uid ->
            val ref = listsCollection(uid).document(listId)
            db.runTransaction { tx ->
                val snap    = tx.get(ref)
                val current = snap.toObject(UserList::class.java)?.items?.toMutableList()
                    ?: mutableListOf()
                current.add(item)
                tx.update(ref, "items", current)
            }.addOnSuccessListener { onDone() }
        }
    }

    fun removeItem(listId: String, item: String, onDone: () -> Unit) {
        getUid { uid ->
            val ref = listsCollection(uid).document(listId)
            db.runTransaction { tx ->
                val snap    = tx.get(ref)
                val current = snap.toObject(UserList::class.java)?.items?.toMutableList()
                    ?: mutableListOf()
                current.remove(item)
                tx.update(ref, "items", current)
            }.addOnSuccessListener { onDone() }
        }
    }

    fun deleteList(listId: String, onDone: () -> Unit) {
        getUid { uid ->
            listsCollection(uid).document(listId).delete()
                .addOnSuccessListener { onDone() }
        }
    }
}