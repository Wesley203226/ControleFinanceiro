package com.example.controlefinanceiro.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.controlefinanceiro.R
import com.example.controlefinanceiro.dao.AppDatabase
import com.example.controlefinanceiro.dao.TransactionDao
import com.example.controlefinanceiro.domain.Transaction
import kotlinx.coroutines.launch
import java.util.Date

class AddEditTransactionActivity : AppCompatActivity() {

    private lateinit var transactionDao: TransactionDao
    private var transactionId: Long = 0L
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_transaction)

        transactionDao = AppDatabase.getDatabase(this).transactionDao()

        transactionId = intent.getLongExtra("transaction_id", 0)
        isEditMode = transactionId != 0L

        val txtTitulo = findViewById<TextView>(R.id.txtTitulo)
        val editDescricao = findViewById<EditText>(R.id.editDescricao)
        val editValor = findViewById<EditText>(R.id.editValor)
        val editCategoria = findViewById<AutoCompleteTextView>(R.id.editCategoria)
        val editSubcategoria = findViewById<AutoCompleteTextView>(R.id.editSubcategoria)
        val layoutSubcategoria = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.layoutSubcategoria)
        val toggleGroupTipo = findViewById<com.google.android.material.button.MaterialButtonToggleGroup>(R.id.toggleGroupTipo)
        val btnReceita = findViewById<Button>(R.id.btnReceita)
        val btnDespesa = findViewById<Button>(R.id.btnDespesa)
        val btnSalvar = findViewById<Button>(R.id.btnSalvar)
        val btnVoltar = findViewById<LinearLayout>(R.id.btnVoltar)

        btnVoltar.setOnClickListener { finish() }

        // Mapeamento de categorias e subcategorias
        val mapaCategorias = mapOf(
            "Salário" to arrayOf("Mensal", "Bônus", "Vale Alimentação (VA)", "Vale Transporte (VT)"),
            "Alimentação" to arrayOf("Restaurante", "Supermercado", "Lanche"),
            "Transporte" to arrayOf("Combustível", "Uber/99", "Manutenção"),
            "Cripto" to arrayOf("Bitcoin", "Ethereum", "Outros"),
            "Lazer" to arrayOf("Viagem", "Cinema", "Shows"),
            "Saúde" to arrayOf("Farmácia", "Consulta", "Academia")
        )

        val categorias = mapaCategorias.keys.toTypedArray()
        val adapterCategorias = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categorias)
        editCategoria.setAdapter(adapterCategorias)

        editCategoria.setOnItemClickListener { parent, _, position, _ ->
            val categoriaSelecionada = parent.getItemAtPosition(position) as String
            val subcategorias = mapaCategorias[categoriaSelecionada]
            if (subcategorias != null) {
                val adapterSub = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, subcategorias)
                editSubcategoria.setAdapter(adapterSub)
                editSubcategoria.setText("") // Limpa seleção anterior
                layoutSubcategoria.visibility = android.view.View.VISIBLE
            } else {
                layoutSubcategoria.visibility = android.view.View.GONE
            }
        }

        if (isEditMode) {
             txtTitulo.text = "Editar transação"
             lifecycleScope.launch {
                 val transaction = transactionDao.getTransactionById(transactionId)
                 transaction?.let {
                     editDescricao.setText(it.description)
                     editValor.setText(kotlin.math.abs(it.amount).toString())
                     editCategoria.setText(it.category, false)

                     val subcategorias = mapaCategorias[it.category]
                     if (subcategorias != null) {
                         val adapterSub = ArrayAdapter(this@AddEditTransactionActivity, android.R.layout.simple_dropdown_item_1line, subcategorias)
                         editSubcategoria.setAdapter(adapterSub)
                         editSubcategoria.setText(it.subcategory ?: "", false)
                         layoutSubcategoria.visibility = android.view.View.VISIBLE
                     }

                     if (it.type == "income") {
                         toggleGroupTipo.check(R.id.btnReceita)
                     } else {
                         toggleGroupTipo.check(R.id.btnDespesa)
                     }
                 }
             }
         }

        btnSalvar.setOnClickListener {
            val descricao = editDescricao.text.toString().trim()
            val valorStr = editValor.text.toString().trim()
            val categoria = editCategoria.text.toString().trim()
            val subcategoria = editSubcategoria.text.toString().trim()
            val tipo = if (toggleGroupTipo.checkedButtonId == R.id.btnReceita) "income" else "expense"

            if (descricao.isEmpty() || valorStr.isEmpty() || categoria.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val valor = valorStr.toDoubleOrNull()
            if (valor == null || valor <= 0) {
                Toast.makeText(this, "Valor inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val transaction = Transaction(
                id = if (isEditMode) transactionId else 0,
                description = descricao,
                amount = if (tipo == "expense") -valor else valor,
                type = tipo,
                date = Date(),
                category = categoria,
                subcategory = if (subcategoria.isNotEmpty()) subcategoria else null
            )

            lifecycleScope.launch {
                if (isEditMode) {
                    transactionDao.update(transaction)
                } else {
                    transactionDao.insert(transaction)
                }
                finish()
            }
        }
    }
}