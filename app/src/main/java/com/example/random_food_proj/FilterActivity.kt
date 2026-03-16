package com.example.random_food_proj

import android.os.Bundle
import android.widget.CheckBox
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class FilterActivity : AppCompatActivity() {

    private lateinit var cbSpicy: CheckBox
    private lateinit var cbNotSpicy: CheckBox

    private lateinit var cbPork: CheckBox
    private lateinit var cbChicken: CheckBox
    private lateinit var cbBeef: CheckBox
    private lateinit var cbShrimp: CheckBox
    private lateinit var cbSquid: CheckBox
    private lateinit var cbFish: CheckBox
    private lateinit var cbSeafood: CheckBox
    private lateinit var cbVegetarian: CheckBox

    private lateinit var cbRice: CheckBox
    private lateinit var cbNoodle: CheckBox
    private lateinit var cbSoup: CheckBox
    private lateinit var cbFried: CheckBox
    private lateinit var cbStirFry: CheckBox
    private lateinit var cbGrilled: CheckBox
    private lateinit var cbOther: CheckBox

    private lateinit var btnSave: MaterialButton
    private lateinit var btnClear: MaterialButton
    private lateinit var icBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filter)

        init()
        loadSavedFilter()

        btnSave.setOnClickListener {
            saveFilter()
            finish()
        }

        btnClear.setOnClickListener {
            clearFilter()
        }

        icBack.setOnClickListener { finish() }
    }

    private fun init() {
        cbSpicy      = findViewById(R.id.cbSpicy)
        cbNotSpicy   = findViewById(R.id.cbNotSpicy)

        cbPork       = findViewById(R.id.cbPork)
        cbChicken    = findViewById(R.id.cbChicken)
        cbBeef       = findViewById(R.id.cbBeef)
        cbShrimp     = findViewById(R.id.cbShrimp)
        cbSquid      = findViewById(R.id.cbSquid)
        cbFish       = findViewById(R.id.cbFish)
        cbSeafood    = findViewById(R.id.cbSeafood)
        cbVegetarian = findViewById(R.id.cbVegetarian)

        cbRice       = findViewById(R.id.cbRice)
        cbNoodle     = findViewById(R.id.cbNoodle)
        cbSoup       = findViewById(R.id.cbSoup)
        cbFried      = findViewById(R.id.cbFried)
        cbStirFry    = findViewById(R.id.cbStirFry)
        cbGrilled    = findViewById(R.id.cbGrilled)
        cbOther      = findViewById(R.id.cbOther)

        btnSave      = findViewById(R.id.btnSaveFilter)
        btnClear     = findViewById(R.id.btnClearFilter)
        icBack       = findViewById(R.id.icBack)
    }

    private fun saveFilter() {
        val prefs = getSharedPreferences("filter_prefs", MODE_PRIVATE).edit()

        prefs.putBoolean("spicy",      cbSpicy.isChecked)
        prefs.putBoolean("not_spicy",  cbNotSpicy.isChecked)

        prefs.putBoolean("pork",       cbPork.isChecked)
        prefs.putBoolean("chicken",    cbChicken.isChecked)
        prefs.putBoolean("beef",       cbBeef.isChecked)
        prefs.putBoolean("shrimp",     cbShrimp.isChecked)
        prefs.putBoolean("squid",      cbSquid.isChecked)
        prefs.putBoolean("fish",       cbFish.isChecked)
        prefs.putBoolean("seafood",    cbSeafood.isChecked)
        prefs.putBoolean("vegetarian", cbVegetarian.isChecked)

        prefs.putBoolean("rice",       cbRice.isChecked)
        prefs.putBoolean("noodle",     cbNoodle.isChecked)
        prefs.putBoolean("soup",       cbSoup.isChecked)
        prefs.putBoolean("fried",      cbFried.isChecked)
        prefs.putBoolean("stir_fry",   cbStirFry.isChecked)
        prefs.putBoolean("grilled",    cbGrilled.isChecked)
        prefs.putBoolean("other",      cbOther.isChecked)

        prefs.apply()
    }

    private fun clearFilter() {
        listOf(
            cbSpicy, cbNotSpicy,
            cbPork, cbChicken, cbBeef, cbShrimp,
            cbSquid, cbFish, cbSeafood, cbVegetarian,
            cbRice, cbNoodle, cbSoup,
            cbFried, cbStirFry, cbGrilled, cbOther
        ).forEach { it.isChecked = false }

        getSharedPreferences("filter_prefs", MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    private fun loadSavedFilter() {
        val prefs = getSharedPreferences("filter_prefs", MODE_PRIVATE)

        cbSpicy.isChecked      = prefs.getBoolean("spicy",      false)
        cbNotSpicy.isChecked   = prefs.getBoolean("not_spicy",  false)

        cbPork.isChecked       = prefs.getBoolean("pork",       false)
        cbChicken.isChecked    = prefs.getBoolean("chicken",    false)
        cbBeef.isChecked       = prefs.getBoolean("beef",       false)
        cbShrimp.isChecked     = prefs.getBoolean("shrimp",     false)
        cbSquid.isChecked      = prefs.getBoolean("squid",      false)
        cbFish.isChecked       = prefs.getBoolean("fish",       false)
        cbSeafood.isChecked    = prefs.getBoolean("seafood",    false)
        cbVegetarian.isChecked = prefs.getBoolean("vegetarian", false)

        cbRice.isChecked       = prefs.getBoolean("rice",       false)
        cbNoodle.isChecked     = prefs.getBoolean("noodle",     false)
        cbSoup.isChecked       = prefs.getBoolean("soup",       false)
        cbFried.isChecked      = prefs.getBoolean("fried",      false)
        cbStirFry.isChecked    = prefs.getBoolean("stir_fry",   false)
        cbGrilled.isChecked    = prefs.getBoolean("grilled",    false)
        cbOther.isChecked      = prefs.getBoolean("other",      false)
    }
}