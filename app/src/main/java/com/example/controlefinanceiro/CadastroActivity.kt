package com.example.controlefinanceiro

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.controlefinanceiro.dao.AppDatabase
import com.example.controlefinanceiro.dao.UserDao
import com.example.controlefinanceiro.domain.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CadastroActivity : AppCompatActivity() {

    private lateinit var editNome: EditText
    private lateinit var editEmail: EditText
    private lateinit var editSenha: EditText
    private lateinit var btnRegistar: Button
    private lateinit var btnVoltar: LinearLayout
    private val dao: UserDao by lazy { AppDatabase.getDatabase(this).userDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro)

        // Vincular os elementos do XML
        editNome = findViewById(R.id.editNome)
        editEmail = findViewById(R.id.editEmail)
        editSenha = findViewById(R.id.editSenha)
        btnRegistar = findViewById(R.id.btnRegistar)
        btnVoltar = findViewById(R.id.btnVoltar)

        // Configurar o clique no botão
        btnRegistar.setOnClickListener {
            registarUtilizador()
        }

        // Configurar o clique no botão voltar
        btnVoltar.setOnClickListener {
            finish()
        }

        // "Sign In" text also goes back to login
        findViewById<android.widget.TextView>(R.id.txtSignIn).setOnClickListener {
            finish()
        }
    }

    private fun registarUtilizador() {
         val nome = editNome.text.toString().trim()
         val email = editEmail.text.toString().trim()
         val senha = editSenha.text.toString().trim()

         if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
             Toast.makeText(this, getString(R.string.fill_fields), Toast.LENGTH_SHORT).show()
             return
         }

         // Validar email
         if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
             Toast.makeText(this, "Por favor, insira um email válido", Toast.LENGTH_SHORT).show()
             return
         }

         // Validar tamanho de senha
         if (senha.length < 6) {
             Toast.makeText(this, "A senha deve ter pelo menos 6 caracteres", Toast.LENGTH_SHORT).show()
             return
         }

         val novoUtilizador = User(nome = nome, email = email, senha = senha)

         lifecycleScope.launch {
             try {
                 withContext(Dispatchers.IO) {
                     dao.insertOne(novoUtilizador)
                 }
                 Toast.makeText(this@CadastroActivity, getString(R.string.account_created), Toast.LENGTH_LONG).show()
                 finish()
             } catch (e: Exception) {
                 Toast.makeText(this@CadastroActivity, getString(R.string.account_error), Toast.LENGTH_LONG).show()
             }
         }
     }
}
