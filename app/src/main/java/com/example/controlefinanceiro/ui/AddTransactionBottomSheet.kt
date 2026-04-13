package com.example.controlefinanceiro.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.lifecycle.lifecycleScope
import com.example.controlefinanceiro.R
import com.example.controlefinanceiro.dao.AppDatabase
import com.example.controlefinanceiro.domain.Transaction
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButtonToggleGroup
import kotlinx.coroutines.launch
import java.util.*

class AddTransactionBottomSheet : BottomSheetDialogFragment() {

    private var onTransactionAdded: (() -> Unit)? = null

    private val mapaCategorias = mapOf(
        "Salário" to arrayOf("Mensal", "Bônus", "Vale Alimentação (VA)", "Vale Transporte (VT)"),
        "Alimentação" to arrayOf("Restaurante", "Supermercado", "Lanche"),
        "Transporte" to arrayOf("Combustível", "Uber/99", "Manutenção"),
        "Cripto" to arrayOf("Bitcoin", "Ethereum", "Outros"),
        "Lazer" to arrayOf("Viagem", "Cinema", "Shows"),
        "Saúde" to arrayOf("Farmácia", "Consulta", "Academia")
    )

    fun setOnTransactionAddedListener(listener: () -> Unit) {
        onTransactionAdded = listener
    }

    override fun getTheme(): Int = R.style.CustomBottomSheetDialog

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_add_transaction, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val editValor = view.findViewById<EditText>(R.id.editValor)
        val editDescricao = view.findViewById<EditText>(R.id.editDescricao)
        val editCategoria = view.findViewById<AutoCompleteTextView>(R.id.editCategoria)
        val editSubcategoria = view.findViewById<AutoCompleteTextView>(R.id.editSubcategoria)
        val layoutSubcategoria = view.findViewById<View>(R.id.layoutSubcategoria)
        val toggleGroup = view.findViewById<MaterialButtonToggleGroup>(R.id.toggleGroupTipo)
        val btnSalvar = view.findViewById<Button>(R.id.btnSalvar)

        val categorias = mapaCategorias.keys.toTypedArray()
        val adapterCategorias = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categorias)
        editCategoria.setAdapter(adapterCategorias)

        editCategoria.setOnItemClickListener { parent, _, position, _ ->
            val categoriaSelecionada = parent.getItemAtPosition(position) as String
            val subcategorias = mapaCategorias[categoriaSelecionada]
            if (subcategorias != null) {
                val adapterSub = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, subcategorias)
                editSubcategoria.setAdapter(adapterSub)
                editSubcategoria.setText("")
                layoutSubcategoria.visibility = View.VISIBLE
            } else {
                layoutSubcategoria.visibility = View.GONE
            }
        }

        btnSalvar.setOnClickListener {
            val valorStr = editValor.text.toString().trim()
            val descricao = editDescricao.text.toString().trim()
            val categoria = editCategoria.text.toString().trim()
            val subcategoria = editSubcategoria.text.toString().trim()
            val tipo = if (toggleGroup.checkedButtonId == R.id.btnReceita) "income" else "expense"

            // Validações com mensagens específicas
            if (descricao.isBlank()) {
                Toast.makeText(requireContext(), "Por favor, insira uma descrição", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (categoria.isBlank()) {
                Toast.makeText(requireContext(), "Por favor, selecione uma categoria", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val valor = valorStr.toDoubleOrNull()

            if (valor == null || valor <= 0) {
                Toast.makeText(requireContext(), "Por favor, insira um valor válido e maior que zero", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val transaction = Transaction(
                description = descricao,
                amount = if (tipo == "expense") -valor else valor,
                type = tipo,
                date = Date(),
                category = categoria,
                subcategory = if (subcategoria.isNotEmpty()) subcategoria else null
            )

            lifecycleScope.launch {
                try {
                    val db = AppDatabase.getDatabase(requireContext())
                    db.transactionDao().insert(transaction)
                    onTransactionAdded?.invoke()
                    dismiss()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Erro ao salvar transação: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    companion object {
        const val TAG = "AddTransactionBottomSheet"
    }
}
