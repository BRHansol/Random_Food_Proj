package com.example.random_food_proj.ui.userlist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.random_food_proj.data.UserListRepository
import com.example.random_food_proj.data.UserList

class UserListViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = UserListRepository(app)

    private val _lists = MutableLiveData<List<UserList>>()
    val lists: LiveData<List<UserList>> = _lists

    private val _currentList = MutableLiveData<UserList?>()
    val currentList: LiveData<UserList?> = _currentList

    fun loadLists() {
        repository.getLists { _lists.postValue(it) }
    }

    fun loadList(listId: String) {
        repository.getLists { all ->
            _currentList.postValue(all.find { it.id == listId })
        }
    }

    fun createList(name: String, onDone: (String) -> Unit) {
        repository.createList(name) { id ->
            loadLists()
            onDone(id)
        }
    }

    fun addItem(listId: String, item: String) {
        repository.addItem(listId, item) { loadList(listId) }
    }

    fun removeItem(listId: String, item: String) {
        repository.removeItem(listId, item) { loadList(listId) }
    }

    fun deleteList(listId: String) {
        repository.deleteList(listId) { loadLists() }
    }

    fun createListWithItems(name: String, items: List<String>, icon: String, onDone: () -> Unit) {
        repository.createListWithItems(name, items, icon) {
            loadLists()
            onDone()
        }
    }

    fun updateList(listId: String, name: String, items: List<String>, icon: String, onDone: () -> Unit) {
        repository.updateList(listId, name, items, icon) {
            loadLists()
            onDone()
        }
    }
}