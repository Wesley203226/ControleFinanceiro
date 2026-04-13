package com.example.controlefinanceiro.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.controlefinanceiro.R
import com.example.controlefinanceiro.dao.AppDatabase
import com.example.controlefinanceiro.domain.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsActivity : AppCompatActivity() {

    private var userId: Int = -1
    private lateinit var db: AppDatabase
    private lateinit var editLimit: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        userId = intent.getIntExtra("USER_ID", -1)
        db = AppDatabase.getDatabase(this)
        editLimit = findViewById(R.id.editLimit)
        val btnSave = findViewById<Button>(R.id.btnSaveLimit)
        val btnVoltar = findViewById<LinearLayout>(R.id.btnVoltar)

        btnVoltar.setOnClickListener { finish() }

        loadUserSettings()

        btnSave.setOnClickListener {
            saveLimit()
        }
    }

    private fun loadUserSettings() {
        lifecycleScope.launch(Dispatchers.IO) {
            val user = db.userDao().getUserById(userId)
            withContext(Dispatchers.Main) {
                user?.let {
                    editLimit.setText(it.monthlyLimit.toString())
                }
            }
        }
    }

    private fun saveLimit() {
        val limitStr = editLimit.text.toString().trim()
        val limit = limitStr.toDoubleOrNull() ?: 0.0

        lifecycleScope.launch(Dispatchers.IO) {
            val user = db.userDao().getUserById(userId)
            user?.let {
                it.monthlyLimit = limit
                db.userDao().updateOne(it)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@SettingsActivity, "Configurações salvas!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                }
            }
        }
    }
}