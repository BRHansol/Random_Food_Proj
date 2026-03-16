package com.example.random_food_proj

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.activity.enableEdgeToEdge

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupCategoryButtons()
        setupBottomBar()

        // เมนูของคุณ → UserListActivity
        findViewById<FrameLayout>(R.id.btnMyMenu)?.setOnClickListener {
            startActivity(Intent(this, UserListActivity::class.java))
        }

        // สุ่มทั้งหมด
        findViewById<Button>(R.id.btnRandom_Ran)?.setOnClickListener {
            val intent = Intent(this, ResultRandomActivity::class.java)
            intent.putExtra("mode", "RANDOM_ALL")
            startActivity(intent)
        }

        // สุ่มจากรายการโปรด
        findViewById<FrameLayout>(R.id.btnFav)?.setOnClickListener {
            val favorites = getFavoriteList()
            if (favorites.isEmpty()) {
                android.widget.Toast.makeText(
                    this,
                    "ยังไม่มีรายการโปรด",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            val intent = Intent(this, ResultRandomActivity::class.java)
            intent.putExtra("mode", "RANDOM_FAV")
            intent.putStringArrayListExtra("selected_foods", ArrayList(favorites))
            startActivity(intent)
        }
    }

    private fun getFavoriteList(): List<String> {
        val prefs = getSharedPreferences("favorite_prefs", MODE_PRIVATE)
        return prefs.getStringSet("favorites", emptySet())
            ?.toList()
            ?.sorted()
            ?: emptyList()
    }

    private fun setupCategoryButtons() {
        val categories = mapOf(
            R.id.btnclean_food   to "อาหารคลีน",
            R.id.btnthai_food    to "อาหารไทย",
            R.id.btnjp_food      to "อาหารญี่ปุ่น",
            R.id.btnvegen_food   to "อาหารเจ",
            R.id.btncn_food      to "อาหารจีน",
            R.id.btnitalian_food to "อาหารอิตาลี"
        )

        for ((id, name) in categories) {
            findViewById<FrameLayout>(id)?.setOnClickListener {
                val intent = Intent(this, RandomActivity::class.java)
                intent.putExtra("category", name)
                startActivity(intent)
            }
        }
    }

    private fun setupBottomBar() {
        findViewById<ImageView>(R.id.btnAdd)?.setOnClickListener {
            startActivity(Intent(this, CreateListActivity::class.java))
        }
        findViewById<ImageView>(R.id.btnHome)?.setOnClickListener {
            // อยู่หน้านี้อยู่แล้ว
        }
        findViewById<ImageView>(R.id.btnProfile)?.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}