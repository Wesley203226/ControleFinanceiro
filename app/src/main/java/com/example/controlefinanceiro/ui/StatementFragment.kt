package com.example.controlefinanceiro.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.controlefinanceiro.R
import com.example.controlefinanceiro.dao.AppDatabase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class StatementFragment : Fragment() {

    private var currentYear: Int = 0
    private var currentMonth: Int = 0
    private lateinit var adapter: TransactionAdapter
    private lateinit var transactionDao: com.example.controlefinanceiro.dao.TransactionDao

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_statement, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = arguments?.getInt("USER_ID", -1) ?: -1
        if (userId == -1) return

        // Initialize database
        transactionDao = AppDatabase.getDatabase(requireContext()).transactionDao()

        // Setup adapter
        adapter = TransactionAdapter(
            transactions = emptyList(),
            onItemClick = { },
            onDeleteClick = { }
        )
        view.findViewById<RecyclerView>(R.id.recyclerTransactions).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@StatementFragment.adapter
        }

        // Setup date
        val calendar = Calendar.getInstance()
        currentYear = calendar.get(Calendar.YEAR)
        currentMonth = calendar.get(Calendar.MONTH)

        // Update month display
        updateMonthDisplay()

        // Setup month filter button
        view.findViewById<ImageButton>(R.id.btnFiltroMes).setOnClickListener {
            showMonthPicker()
        }

        // Load transactions
        loadTransactionsForMonth()
    }

    private fun updateMonthDisplay() {
        val monthNames = arrayOf(
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
        )
        val monthText = "${monthNames[currentMonth]} $currentYear"
        view?.findViewById<TextView>(R.id.txtMesSelecionado)?.text = monthText
    }

    private fun loadTransactionsForMonth() {
        val calendar = Calendar.getInstance()
        calendar.set(currentYear, currentMonth, 1, 0, 0, 0)
        val start = calendar.timeInMillis

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        val end = calendar.timeInMillis

        lifecycleScope.launch {
            transactionDao.getTransactionsByPeriod(start, end).collectLatest { transactions ->
                adapter.updateList(transactions)
                updateSummary(transactions)
            }
        }
    }

    private fun updateSummary(transactions: List<com.example.controlefinanceiro.domain.Transaction>) {
        val income = transactions.filter { it.type == "income" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "expense" }.sumOf { kotlin.math.abs(it.amount) }

        val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

        view?.apply {
            findViewById<TextView>(R.id.txtReceitas).text = currencyFormat.format(income)
            findViewById<TextView>(R.id.txtDespesas).text = currencyFormat.format(expense)
        }
    }

    private fun showMonthPicker() {
        currentMonth = (currentMonth + 1) % 12
        if (currentMonth == 0) currentYear++

        updateMonthDisplay()
        loadTransactionsForMonth()
    }
}

