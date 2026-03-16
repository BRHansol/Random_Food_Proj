package com.example.random_food_proj

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.random_food_proj.data.UserList
import com.example.random_food_proj.ui.userlist.UserListViewModel

class UserListActivity : AppCompatActivity() {

    private lateinit var viewModel: UserListViewModel
    private lateinit var listContainer: LinearLayout
    private lateinit var icBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        listContainer = findViewById(R.id.listContainer)
        icBack        = findViewById(R.id.icBack)

        viewModel = ViewModelProvider(this)[UserListViewModel::class.java]

        viewModel.lists.observe(this) { showLists(it) }

        viewModel.loadLists()

        icBack.setOnClickListener { finish() }

        setupBottomBar()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadLists()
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
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun showLists(lists: List<UserList>) {
        listContainer.removeAllViews()

        if (lists.isEmpty()) {
            listContainer.addView(TextView(this).apply {
                text = "ยังไม่มีลิส"
                textSize = 16f
                setPadding(32, 32, 32, 32)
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

            // icon ลิส
            val iconRes = when (userList.icon) {
                "kfc"       -> R.drawable.kfc
                "pizza"     -> R.drawable.pizza
                "rice"      -> R.drawable.rice
                "spaghetti" -> R.drawable.spaghetti
                else        -> R.drawable.noodle
            }
            val imgIcon = ImageView(this).apply {
                setImageResource(iconRes)
                layoutParams = LinearLayout.LayoutParams(56, 56).apply {
                    setMargins(0, 0, 16, 0)
                    gravity = Gravity.CENTER_VERTICAL
                }
            }

            // ชื่อลิส + จำนวนรายการ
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

            // ลูกศร
            val arrow = TextView(this).apply {
                text = "›"
                textSize = 24f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(8, 0, 0, 0)
                    gravity = Gravity.CENTER_VERTICAL
                }
            }

            cardLayout.addView(imgIcon)
            cardLayout.addView(txtInfo)
            cardLayout.addView(arrow)

            // กดลิส → สุ่มเลย
            cardLayout.setOnClickListener {
                if (userList.items.isEmpty()) {
                    Toast.makeText(this, "ลิสนี้ยังไม่มีรายการ", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val intent = Intent(this, ResultRandomActivity::class.java)
                intent.putExtra("mode", "RANDOM_LIST")
                intent.putExtra("category", userList.name)
                intent.putExtra("icon", userList.icon)
                intent.putStringArrayListExtra("selected_foods", ArrayList(userList.items))
                startActivity(intent)
            }

            listContainer.addView(cardLayout)
        }
    }
}