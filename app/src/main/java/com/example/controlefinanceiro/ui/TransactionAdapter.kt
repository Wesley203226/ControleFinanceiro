package com.example.controlefinanceiro.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.controlefinanceiro.R
import com.example.controlefinanceiro.databinding.ItemTransactionBinding
import com.example.controlefinanceiro.domain.Transaction
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private var transactions: List<Transaction>,
    private val onItemClick: (Transaction) -> Unit,
    private val onDeleteClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.bind(transaction)
        holder.itemView.setOnClickListener { onItemClick(transaction) }
        holder.binding.btnDelete.setOnClickListener { onDeleteClick(transaction) }
    }

    override fun getItemCount() = transactions.size

    fun updateList(newList: List<Transaction>) {
        transactions = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(transaction: Transaction) {
            binding.txtDescricao.text = transaction.description
            binding.txtCategoria.text = transaction.category
            if (transaction.subcategory != null) {
                binding.txtSubcategoria.text = " • ${transaction.subcategory}"
                binding.txtSubcategoria.visibility = android.view.View.VISIBLE
            } else {
                binding.txtSubcategoria.visibility = android.view.View.GONE
            }

            val valorFormatado = currencyFormat.format(transaction.amount)
            binding.txtValor.text = valorFormatado
            
            // Cores Premium de acordo com o design
            val context = binding.root.context
            if (transaction.type == "income") {
                binding.txtValor.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.verde_receita))
                binding.viewIndicator.setBackgroundColor(androidx.core.content.ContextCompat.getColor(context, R.color.verde_receita))
            } else {
                binding.txtValor.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.vermelho_despesa))
                binding.viewIndicator.setBackgroundColor(androidx.core.content.ContextCompat.getColor(context, R.color.vermelho_despesa))
            }
        }
    }
}