package com.example.controlefinanceiro

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.controlefinanceiro.dao.AppDatabase
import com.example.controlefinanceiro.dao.UserDao
import com.example.controlefinanceiro.ui.DashboardActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var editEmail: EditText
    private lateinit var editSenha: EditText
    private lateinit var btnLogin: Button
    private lateinit var txtCriarConta: LinearLayout
    private val dao: UserDao by lazy { AppDatabase.getDatabase(this).userDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Ajuste de Insets (Edge-to-Edge)
        val mainView = findViewById<View>(R.id.main)
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        // Inicializando as Views
        vincularViews()

        // Configurando os Cliques
        configurarCliques()
    }

    private fun vincularViews() {
        editEmail = findViewById(R.id.editEmail)
        editSenha = findViewById(R.id.editSenha)
        btnLogin = findViewById(R.id.btnLogin)
        txtCriarConta = findViewById(R.id.txtCriarConta)
    }

    private fun configurarCliques() {
        btnLogin.setOnClickListener {
            fazerLogin()
        }

        txtCriarConta.setOnClickListener {
            val intent = Intent(this, CadastroActivity::class.java)
            startActivity(intent)
        }
    }

    private fun fazerLogin() {
         val email = editEmail.text.toString().trim()
         val senha = editSenha.text.toString().trim()

         // Validação básica de email
         if (email.isEmpty() || senha.isEmpty()) {
             Toast.makeText(this, getString(R.string.fill_fields), Toast.LENGTH_SHORT).show()
             return
         }

         if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
             Toast.makeText(this, "Por favor, insira um email válido", Toast.LENGTH_SHORT).show()
             return
         }

         lifecycleScope.launch {
             try {
                 val usuarioEncontrado = withContext(Dispatchers.IO) {
                     dao.getUser(email, senha)
                 }

                 if (usuarioEncontrado != null) {
                     Toast.makeText(this@MainActivity, getString(R.string.login_welcome) + " ${usuarioEncontrado.nome}!", Toast.LENGTH_LONG).show()
                     val intent = Intent(this@MainActivity, DashboardActivity::class.java)
                     intent.putExtra("USER_ID", usuarioEncontrado.uid)
                     startActivity(intent)
                     finish()
                 } else {
                     Toast.makeText(this@MainActivity, getString(R.string.login_error), Toast.LENGTH_LONG).show()
                 }
             } catch (e: Exception) {
                 Log.e("LOGIN_ERROR", "Erro na consulta: ${e.message}", e)
                 Toast.makeText(this@MainActivity, getString(R.string.db_error), Toast.LENGTH_SHORT).show()
             }
         }
     }
}
