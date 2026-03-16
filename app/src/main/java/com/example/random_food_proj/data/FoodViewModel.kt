package com.example.random_food_proj.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.random_food_proj.model.Food

class FoodViewModel : ViewModel() {

    private val repository = FoodRepository()

    private val _foodList = MutableLiveData<List<Food>>()
    val foodList: LiveData<List<Food>> = _foodList

    private val _filteredList = MutableLiveData<List<Food>>()
    val filteredList: LiveData<List<Food>> = _filteredList

    private val _randomResult = MutableLiveData<String?>()
    val randomResult: LiveData<String?> = _randomResult

    private var currentCategory: String = "ทั้งหมด"

    // Filter state
    // null = ไม่ได้ filter, true = เผ็ด, false = ไม่เผ็ด
    private var filterSpicy: Boolean? = null
    private var selectedMeat: Set<String> = emptySet()
    private var selectedType: Set<String> = emptySet()

    fun loadFoods() {
        repository.getAllFoods { list ->
            _foodList.postValue(list)
            applyFilter(list)
        }
    }

    fun setCategory(category: String) {
        currentCategory = category
        _foodList.value?.let { applyFilter(it) }
    }

    fun setFilter(spicy: Boolean?, meat: Set<String>, type: Set<String>) {
        filterSpicy = spicy
        selectedMeat = meat
        selectedType = type
        _foodList.value?.let { applyFilter(it) }
    }

    private fun applyFilter(list: List<Food>) {
        var result = if (currentCategory == "ทั้งหมด") list
        else list.filter { it.category == currentCategory }

        // spicy: null = ไม่ filter, true/false = filter ตามค่า
        filterSpicy?.let { spicy ->
            result = result.filter { it.spicy == spicy }
        }

        if (selectedMeat.isNotEmpty()) {
            result = result.filter { it.meat in selectedMeat }
        }

        if (selectedType.isNotEmpty()) {
            result = result.filter { it.type in selectedType }
        }

        _filteredList.postValue(result)
    }

    fun randomFromSelected(selectedNames: List<String>) {
        _randomResult.value = selectedNames.randomOrNull()
    }

    fun randomFromAll() {
        repository.getAllFoods { list ->
            _randomResult.postValue(list.randomOrNull()?.name)
        }
    }

    fun deleteFood(foodId: String) {
        repository.deleteFood(foodId)
    }
}