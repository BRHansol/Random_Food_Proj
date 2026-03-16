package com.example.random_food_proj

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.random_food_proj.model.Food
import com.example.random_food_proj.data.FoodViewModel

class RandomActivity : AppCompatActivity() {

    private lateinit var btnRandom: Button
    private lateinit var icBack: ImageView
    private lateinit var menuContainer: LinearLayout
    private lateinit var txtCategoryTitle: TextView
    private lateinit var icFilter: ImageView
    private lateinit var viewModel: FoodViewModel

    private var category: String = "ทั้งหมด"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_random)

        init()

        viewModel = ViewModelProvider(this)[FoodViewModel::class.java]

        category = intent.getStringExtra("category") ?: "ทั้งหมด"
        txtCategoryTitle.text = category
        viewModel.setCategory(category)

        viewModel.filteredList.observe(this) { list ->
            if (list == null || list.isEmpty()) showEmpty()
            else showFoods(list)
        }

        btnRandom.setOnClickListener {
            val selectedNames = getSelectedFoods()
            if (selectedNames.isEmpty()) {
                Toast.makeText(this, "โปรดเลือกอย่างน้อย 1 รายการ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, ResultRandomActivity::class.java)
            intent.putStringArrayListExtra("selected_foods", ArrayList(selectedNames))
            intent.putExtra("category", category)
            // ไม่ส่ง food_name — ให้ ResultRandomActivity สุ่มผ่าน ViewModel
            startActivity(intent)
        }

        icBack.setOnClickListener { finish() }

        icFilter.setOnClickListener {
            startActivity(Intent(this, FilterActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        applyFilterFromPrefs()
        viewModel.loadFoods()
    }

    private fun applyFilterFromPrefs() {
        val prefs = getSharedPreferences("filter_prefs", MODE_PRIVATE)

        val wantSpicy    = prefs.getBoolean("spicy", false)
        val wantNotSpicy = prefs.getBoolean("not_spicy", false)
        val filterSpicy: Boolean? = when {
            wantSpicy && !wantNotSpicy -> true
            !wantSpicy && wantNotSpicy -> false
            else                       -> null
        }

        val meat = mutableSetOf<String>()
        if (prefs.getBoolean("pork", false))        meat.add("หมู")
        if (prefs.getBoolean("chicken", false))     meat.add("ไก่")
        if (prefs.getBoolean("beef", false))        meat.add("เนื้อ")
        if (prefs.getBoolean("shrimp", false))      meat.add("กุ้ง")
        if (prefs.getBoolean("squid", false))       meat.add("หมึก")
        if (prefs.getBoolean("fish", false))        meat.add("ปลา")
        if (prefs.getBoolean("seafood", false))     meat.add("รวมทะเล")
        if (prefs.getBoolean("vegetarian", false))  meat.add("ไม่มีเนื้อสัตว์") // Matches FilterActivity.kt

        val type = mutableSetOf<String>()
        if (prefs.getBoolean("rice", false))     type.add("ข้าว")
        if (prefs.getBoolean("noodle", false))   type.add("เส้น")
        if (prefs.getBoolean("soup", false))     type.add("ซุป")
        if (prefs.getBoolean("fried", false))    type.add("ทอด")
        if (prefs.getBoolean("stir_fry", false)) type.add("ผัด")
        if (prefs.getBoolean("grilled", false))  type.add("ย่าง")
        if (prefs.getBoolean("other", false)) type.add("อื่นๆ")

        viewModel.setFilter(filterSpicy, meat, type)
    }

    private fun init() {
        btnRandom        = findViewById(R.id.btnRandom_Ran)
        icBack           = findViewById(R.id.icBack)
        menuContainer    = findViewById(R.id.menuContainer)
        txtCategoryTitle = findViewById(R.id.txtCategoryTitle)
        icFilter         = findViewById(R.id.icFilter)
    }

    private fun showFoods(list: List<Food>) {
        menuContainer.removeAllViews()
        list.forEach { food ->
            val cardLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(32, 32, 32, 32)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 24) }
                setBackgroundResource(R.drawable.bg_food_card)
                elevation = 8f
            }
            val checkBox = CheckBox(this).apply {
                text = food.name
                textSize = 18f
                isChecked = true
                setPadding(16, 0, 0, 0)
            }
            cardLayout.addView(checkBox)
            menuContainer.addView(cardLayout)
        }
    }

    private fun showEmpty() {
        menuContainer.removeAllViews()
        menuContainer.addView(TextView(this).apply {
            text = "ไม่พบข้อมูลในหมวดหมู่นี้"
            textSize = 16f
            setPadding(32, 32, 32, 32)
        })
    }

    private fun getSelectedFoods(): List<String> {
        val selected = mutableListOf<String>()
        for (i in 0 until menuContainer.childCount) {
            val view = menuContainer.getChildAt(i)
            if (view is ViewGroup) {
                // Find CheckBox inside the cardLayout
                for (j in 0 until view.childCount) {
                    val inner = view.getChildAt(j)
                    if (inner is CheckBox && inner.isChecked) {
                        selected.add(inner.text.toString())
                    }
                }
            }
        }
        return selected
    }
}