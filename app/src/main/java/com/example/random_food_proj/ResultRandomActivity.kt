package com.example.random_food_proj

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.random_food_proj.data.FoodViewModel
import com.google.android.material.button.MaterialButton

class ResultRandomActivity : AppCompatActivity() {

    private lateinit var txtFoodName: TextView
    private lateinit var btnRandomRes: MaterialButton
    private lateinit var btnFavoriteRes: MaterialButton
    private lateinit var icBack: ImageView
    private lateinit var txtTitle: TextView
    private lateinit var imgFood: ImageView
    private lateinit var viewModel: FoodViewModel

    private var selectedFoods: ArrayList<String> = arrayListOf()
    private var mode: String? = null
    private var currentResult: String? = null
    private var category: String? = null
    private var listIcon: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result_random)

        init()

        viewModel = ViewModelProvider(this)[FoodViewModel::class.java]

        mode      = intent.getStringExtra("mode")
        category  = intent.getStringExtra("category")
        listIcon  = intent.getStringExtra("icon")

        // ตั้ง icon ตาม mode/category
        imgFood.setImageResource(getIconRes())

        viewModel.randomResult.observe(this) { result ->
            if (result != null) {
                txtFoodName.text         = result
                currentResult            = result
                btnRandomRes.isEnabled   = true
                btnFavoriteRes.isEnabled = true
                saveHistory(result)
            } else {
                txtFoodName.text         = "ไม่พบข้อมูล"
                btnRandomRes.isEnabled   = true
                btnFavoriteRes.isEnabled = false
            }
        }

        when (mode) {
            "RANDOM_ALL" -> setupRandomAll()
            "RANDOM_FAV" -> setupRandomFav()
            "RANDOM_LIST" -> setupRandomList()
            else         -> setupNormalRandom()
        }

        icBack.setOnClickListener { finish() }

        btnRandomRes.setOnClickListener { triggerRandom() }

        btnFavoriteRes.setOnClickListener {
            val food = currentResult
            if (food.isNullOrEmpty()) {
                Toast.makeText(this, "ยังไม่มีรายการให้เพิ่ม", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (saveFavorite(food)) {
                Toast.makeText(this, "เพิ่ม \"$food\" ในรายการโปรดแล้ว", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "\"$food\" อยู่ในรายการโปรดแล้ว", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getIconRes(): Int {
        return when (mode) {
            "RANDOM_ALL"  -> R.drawable.likewomen
            "RANDOM_FAV"  -> R.drawable.fav
            "RANDOM_LIST" -> when (listIcon) {
                "kfc"       -> R.drawable.kfc
                "pizza"     -> R.drawable.pizza
                "rice"      -> R.drawable.rice
                "spaghetti" -> R.drawable.spaghetti
                else        -> R.drawable.noodle
            }
            else -> when (category) {
                "อาหารคลีน"    -> R.drawable.clean
                "อาหารไทย"     -> R.drawable.thai
                "อาหารญี่ปุ่น"  -> R.drawable.japan
                "อาหารเจ"      -> R.drawable.vegen
                "อาหารจีน"     -> R.drawable.china
                "อาหารอิตาลี"   -> R.drawable.italy
                else            -> R.drawable.noodle
            }
        }
    }

    private fun setupRandomAll() {
        txtTitle.text            = "สุ่มทั้งหมด"
        btnFavoriteRes.isEnabled = false
        triggerRandom()
    }

    private fun setupRandomFav() {
        selectedFoods            = intent.getStringArrayListExtra("selected_foods") ?: arrayListOf()
        txtTitle.text            = "สุ่มรายการโปรด"
        btnFavoriteRes.isEnabled = false

        if (selectedFoods.isEmpty()) {
            txtFoodName.text         = "ไม่พบข้อมูล"
            btnRandomRes.isEnabled   = false
            btnFavoriteRes.isEnabled = false
            return
        }
        triggerRandom()
    }

    private fun setupRandomList() {
        selectedFoods            = intent.getStringArrayListExtra("selected_foods") ?: arrayListOf()
        txtTitle.text            = category ?: "สุ่มเมนู"
        btnFavoriteRes.isEnabled = false

        if (selectedFoods.isEmpty()) {
            txtFoodName.text         = "ไม่พบข้อมูล"
            btnRandomRes.isEnabled   = false
            btnFavoriteRes.isEnabled = false
            return
        }
        triggerRandom()
    }

    private fun setupNormalRandom() {
        selectedFoods            = intent.getStringArrayListExtra("selected_foods") ?: arrayListOf()
        txtTitle.text            = category ?: "สุ่มเมนู"
        btnFavoriteRes.isEnabled = false

        if (selectedFoods.isEmpty()) {
            txtFoodName.text         = "ไม่พบข้อมูล"
            btnRandomRes.isEnabled   = false
            btnFavoriteRes.isEnabled = false
            return
        }
        triggerRandom()
    }

    private fun triggerRandom() {
        txtFoodName.text         = "กำลังสุ่ม..."
        btnRandomRes.isEnabled   = false
        btnFavoriteRes.isEnabled = false
        currentResult            = null

        Handler(Looper.getMainLooper()).postDelayed({
            when (mode) {
                "RANDOM_ALL" -> viewModel.randomFromAll()
                else         -> viewModel.randomFromSelected(selectedFoods)
            }
        }, 1000)
    }

    private fun saveFavorite(foodName: String): Boolean {
        val prefs    = getSharedPreferences("favorite_prefs", MODE_PRIVATE)
        val existing = prefs.getStringSet("favorites", mutableSetOf())!!.toMutableSet()
        if (existing.contains(foodName)) return false
        existing.add(foodName)
        prefs.edit().putStringSet("favorites", existing).apply()
        return true
    }

    private fun saveHistory(foodName: String) {
        val prefs    = getSharedPreferences("history_prefs", MODE_PRIVATE)
        val existing = prefs.getStringSet("history", mutableSetOf())!!.toMutableList()
        val timestamp = System.currentTimeMillis()
        existing.add(0, "$foodName||$timestamp")
        prefs.edit().putStringSet("history", existing.take(50).toSet()).apply()
    }

    private fun init() {
        txtFoodName    = findViewById(R.id.txtFoodName)
        btnRandomRes   = findViewById(R.id.btnRandom_Res)
        btnFavoriteRes = findViewById(R.id.btnFavorite_Res)
        icBack         = findViewById(R.id.icBack)
        txtTitle       = findViewById(R.id.txtTitle)
        imgFood        = findViewById(R.id.imgFood)
    }
}