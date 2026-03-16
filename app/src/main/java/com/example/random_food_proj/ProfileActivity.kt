package com.example.random_food_proj

import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.random_food_proj.data.UserList
import com.example.random_food_proj.model.HistoryItem
import com.example.random_food_proj.ui.userlist.UserListViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private lateinit var btnMenu: Button
    private lateinit var btnFavorite: Button
    private lateinit var btnHistory: Button
    private lateinit var historyContainer: LinearLayout
    private lateinit var scrollHistory: ScrollView
    private lateinit var favoriteContainer: LinearLayout
    private lateinit var scrollFavorite: ScrollView
    private lateinit var scrollMenu: ScrollView
    private lateinit var menuContainer: LinearLayout
    private lateinit var txtSectionTitle: TextView
    private lateinit var viewModel: UserListViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        init()
        setupBottomBar()

        viewModel = ViewModelProvider(this)[UserListViewModel::class.java]

        viewModel.lists.observe(this) { lists ->
            showMenuList(lists)
        }

        btnMenu.setOnClickListener     { showMenuTab() }
        btnFavorite.setOnClickListener { showFavoriteTab() }
        btnHistory.setOnClickListener  { showHistoryTab() }

        val startTab = intent.getStringExtra("tab") ?: "menu"
        when (startTab) {
            "history"  -> showHistoryTab()
            "favorite" -> showFavoriteTab()
            else       -> showMenuTab()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadLists()
    }

    private fun init() {
        btnMenu           = findViewById(R.id.btnMenu)
        btnFavorite       = findViewById(R.id.btnFavorite)
        btnHistory        = findViewById(R.id.btnHistory)
        historyContainer  = findViewById(R.id.historyContainer)
        scrollHistory     = findViewById(R.id.scrollHistory)
        favoriteContainer = findViewById(R.id.favoriteContainer)
        scrollFavorite    = findViewById(R.id.scrollFavorite)
        scrollMenu        = findViewById(R.id.scrollMenu)
        menuContainer     = findViewById(R.id.menuContainer)
        txtSectionTitle   = findViewById(R.id.txtSectionTitle)
    }

    private fun showMenuTab() {
        setTabHighlight(btnMenu)
        txtSectionTitle.text      = "ลิสต์ของคุณ"
        scrollMenu.visibility     = View.VISIBLE
        scrollFavorite.visibility = View.GONE
        scrollHistory.visibility  = View.GONE
        viewModel.loadLists()
    }

    private fun showFavoriteTab() {
        setTabHighlight(btnFavorite)
        txtSectionTitle.text      = "รายการโปรด"
        scrollMenu.visibility     = View.GONE
        scrollFavorite.visibility = View.VISIBLE
        scrollHistory.visibility  = View.GONE
        loadFavorites()
    }

    private fun showHistoryTab() {
        setTabHighlight(btnHistory)
        txtSectionTitle.text      = "ประวัติการสุ่มของคุณ"
        scrollMenu.visibility     = View.GONE
        scrollFavorite.visibility = View.GONE
        scrollHistory.visibility  = View.VISIBLE
        loadHistory()
    }

    private fun setTabHighlight(activeBtn: Button) {
        listOf(btnMenu, btnFavorite, btnHistory).forEach {
            it.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#DDDDDD"))
            it.setTextColor(Color.BLACK)
        }
        activeBtn.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E08A5B"))
        activeBtn.setTextColor(Color.BLACK)
    }

    private fun showMenuList(lists: List<UserList>) {
        menuContainer.removeAllViews()

        // ปุ่มสร้างลิสใหม่
        val btnCreate = com.google.android.material.button.MaterialButton(this).apply {
            text = "+ สร้างลิสใหม่"
            setTextColor(Color.WHITE)
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E08A5B"))
            cornerRadius = 48
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 16) }
        }
        btnCreate.setOnClickListener {
            startActivity(Intent(this, CreateListActivity::class.java))
        }
        menuContainer.addView(btnCreate)

        if (lists.isEmpty()) {
            menuContainer.addView(TextView(this).apply {
                text = "ยังไม่มีลิส"
                textSize = 16f
                setPadding(0, 16, 0, 0)
            })
            return
        }

        lists.forEach { userList ->
            val cardLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(32, 24, 32, 24)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 16) }
                setBackgroundResource(R.drawable.bg_food_card)
                elevation = 4f
            }

            // icon
            val iconRes = when (userList.icon) {
                "kfc"       -> R.drawable.kfc
                "pizza"     -> R.drawable.pizza
                "rice"      -> R.drawable.rice
                "spaghetti" -> R.drawable.spaghetti
                else        -> R.drawable.noodle
            }
            cardLayout.addView(ImageView(this).apply {
                setImageResource(iconRes)
                layoutParams = LinearLayout.LayoutParams(56, 56).apply {
                    setMargins(0, 0, 16, 0)
                    gravity = Gravity.CENTER_VERTICAL
                }
            })

            // ชื่อ + จำนวน
            val txtInfo = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { gravity = Gravity.CENTER_VERTICAL }
            }
            txtInfo.addView(TextView(this).apply {
                text = userList.name
                textSize = 18f
            })
            txtInfo.addView(TextView(this).apply {
                text = "${userList.items.size} รายการ"
                textSize = 13f
            })
            cardLayout.addView(txtInfo)

            // ปุ่มแก้ไข
            cardLayout.addView(ImageView(this).apply {
                setImageResource(android.R.drawable.ic_menu_edit)
                layoutParams = LinearLayout.LayoutParams(56, 56).apply {
                    setMargins(16, 0, 0, 0)
                    gravity = Gravity.CENTER_VERTICAL
                }
                setOnClickListener {
                    val intent = Intent(this@ProfileActivity, EditListActivity::class.java)
                    intent.putExtra("list_id", userList.id)
                    startActivity(intent)
                }
            })

            // ปุ่มลบ
            cardLayout.addView(ImageView(this).apply {
                setImageResource(R.drawable.ic_delete)
                layoutParams = LinearLayout.LayoutParams(80, 80).apply {
                    setMargins(8, 0, 0, 0)
                    gravity = Gravity.CENTER_VERTICAL
                }
                setOnClickListener {
                    AlertDialog.Builder(this@ProfileActivity)
                        .setTitle("ลบลิส")
                        .setMessage("ต้องการลบ \"${userList.name}\" ใช่ไหม")
                        .setPositiveButton("ลบ") { _, _ ->
                            viewModel.deleteList(userList.id)
                        }
                        .setNegativeButton("ยกเลิก", null)
                        .show()
                }
            })

            menuContainer.addView(cardLayout)
        }
    }

    private fun loadFavorites() {
        val prefs = getSharedPreferences("favorite_prefs", MODE_PRIVATE)
        val items = prefs.getStringSet("favorites", emptySet())
            ?.toList()?.sorted() ?: emptyList()

        favoriteContainer.removeAllViews()

        if (items.isEmpty()) {
            favoriteContainer.addView(TextView(this).apply {
                text = "ยังไม่มีรายการโปรด"
                textSize = 16f
                setPadding(32, 32, 32, 32)
            })
            return
        }

        items.forEach { name ->
            val cardLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(32, 32, 32, 32)    // เพิ่มจาก 24 เป็น 32
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 16) }
                setBackgroundResource(R.drawable.bg_food_card)
                elevation = 4f
            }
            cardLayout.addView(TextView(this).apply {
                text = name
                textSize = 20f    // เพิ่มจาก 18f เป็น 20f
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            })
            cardLayout.addView(ImageView(this).apply {
                setImageResource(R.drawable.ic_delete)
                layoutParams = LinearLayout.LayoutParams(80, 80).apply {    // เพิ่มจาก 48 เป็น 56
                    gravity = Gravity.CENTER_VERTICAL
                }
                setOnClickListener {
                    removeFavorite(name)
                    loadFavorites()
                }
            })
            favoriteContainer.addView(cardLayout)
        }
    }

    private fun removeFavorite(foodName: String) {
        val prefs    = getSharedPreferences("favorite_prefs", MODE_PRIVATE)
        val existing = prefs.getStringSet("favorites", mutableSetOf())!!.toMutableSet()
        existing.remove(foodName)
        prefs.edit().putStringSet("favorites", existing).apply()
    }

    private fun loadHistory() {
        val prefs = getSharedPreferences("history_prefs", MODE_PRIVATE)
        val raw   = prefs.getStringSet("history", emptySet()) ?: emptySet()

        val items = raw.mapNotNull { entry ->
            val parts = entry.split("||")
            if (parts.size == 2) HistoryItem(parts[0], parts[1].toLongOrNull() ?: 0L)
            else null
        }.sortedByDescending { it.timestamp }

        if (items.isEmpty()) showHistoryEmpty()
        else showHistory(items)
    }

    private fun showHistory(items: List<HistoryItem>) {
        historyContainer.removeAllViews()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("th"))

        items.forEach { item ->
            val cardLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(32, 24, 32, 24)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, 16) }
                setBackgroundResource(R.drawable.bg_food_card)
                elevation = 4f
            }
            cardLayout.addView(TextView(this).apply {
                text = item.foodName
                textSize = 18f
            })
            cardLayout.addView(TextView(this).apply {
                text = dateFormat.format(Date(item.timestamp))
                textSize = 13f
            })
            historyContainer.addView(cardLayout)
        }
    }

    private fun showHistoryEmpty() {
        historyContainer.removeAllViews()
        historyContainer.addView(TextView(this).apply {
            text = "ยังไม่มีประวัติการสุ่ม"
            textSize = 16f
            setPadding(32, 32, 32, 32)
        })
    }

    private fun setupBottomBar() {
        findViewById<ImageView>(R.id.btnHome)?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }
        findViewById<ImageView>(R.id.btnAdd)?.setOnClickListener {
            startActivity(Intent(this, CreateListActivity::class.java))
        }
        findViewById<ImageView>(R.id.btnProfile)?.setOnClickListener {
            // อยู่หน้านี้อยู่แล้ว
        }
    }
}