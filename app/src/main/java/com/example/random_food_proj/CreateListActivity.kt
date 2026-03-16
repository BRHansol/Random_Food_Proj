package com.example.random_food_proj

import android.os.Bundle
import android.view.Gravity
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.random_food_proj.ui.userlist.UserListViewModel
import com.google.android.material.button.MaterialButton

class CreateListActivity : AppCompatActivity() {

    private lateinit var viewModel: UserListViewModel
    private lateinit var icBack: ImageView
    private lateinit var etListName: EditText
    private lateinit var itemContainer: LinearLayout
    private lateinit var btnAddItem: MaterialButton
    private lateinit var btnSave: MaterialButton
    private lateinit var txtItemCount: TextView

    private val itemFields = mutableListOf<EditText>()
    private var selectedIcon: String = "noodle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_list)

        init()
        setupIconSelection()

        viewModel = ViewModelProvider(this)[UserListViewModel::class.java]

        icBack.setOnClickListener { finish() }

        repeat(5) { addItemField() }

        btnAddItem.setOnClickListener { addItemField() }

        btnSave.setOnClickListener { saveList() }
    }

    private fun init() {
        icBack        = findViewById(R.id.icBack)
        etListName    = findViewById(R.id.etListName)
        itemContainer = findViewById(R.id.itemContainer)
        btnAddItem    = findViewById(R.id.btnAddItem)
        btnSave       = findViewById(R.id.btnSave)
        txtItemCount  = findViewById(R.id.txtItemCount)
    }

    private fun setupIconSelection() {
        val icons = mapOf(
            R.id.iconNoodle    to "noodle",
            R.id.iconKfc       to "kfc",
            R.id.iconPizza     to "pizza",
            R.id.iconRice      to "rice",
            R.id.iconSpaghetti to "spaghetti"
        )

        icons.forEach { (viewId, iconName) ->
            findViewById<ImageView>(viewId).setOnClickListener {
                selectedIcon = iconName
                icons.keys.forEach { id ->
                    findViewById<ImageView>(id)
                        .setBackgroundResource(R.drawable.bg_icon_normal)
                }
                it.setBackgroundResource(R.drawable.bg_icon_selected)
            }
        }
    }

    private fun addItemField() {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 12) }
        }

        val et = EditText(this).apply {
            hint = "ชื่อรายการ"
            textSize = 16f
            setPadding(24, 16, 24, 16)
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
            background = getDrawable(R.drawable.bg_input_field)
        }

        val btnRemove = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_delete)
            layoutParams = LinearLayout.LayoutParams(64, 64).apply {
                setMargins(12, 0, 0, 0)
                gravity = Gravity.CENTER_VERTICAL
            }
            setOnClickListener {
                itemContainer.removeView(row)
                itemFields.remove(et)
                updateItemCount()
            }
        }

        row.addView(et)
        row.addView(btnRemove)
        itemContainer.addView(row)
        itemFields.add(et)
        updateItemCount()
    }

    private fun updateItemCount() {
        txtItemCount.text = "อย่างน้อย 2 รายการ"
    }

    private fun saveList() {
        val name = etListName.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(this, "กรุณากรอกชื่อลิส", Toast.LENGTH_SHORT).show()
            return
        }

        val items = itemFields
            .map { it.text.toString().trim() }
            .filter { it.isNotEmpty() }

        if (items.size < 2) {
            Toast.makeText(this, "กรุณาเพิ่มรายการอย่างน้อย 2 รายการ", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.createListWithItems(name, items, selectedIcon) {
            Toast.makeText(this, "บันทึกลิสแล้ว", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}