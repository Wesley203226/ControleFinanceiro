package com.example.controlefinanceiro.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.controlefinanceiro.R
import com.example.controlefinanceiro.dao.AppDatabase
import com.example.controlefinanceiro.dao.TransactionDao
import com.example.controlefinanceiro.domain.Transaction
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class TransactionsFragment : Fragment() {

    private lateinit var transactionDao: TransactionDao
    private lateinit var adapter: TransactionAdapter
    private var currentMonth = Calendar.getInstance().get(Calendar.MONTH)
    private var currentYear = Calendar.getInstance().get(Calendar.YEAR)
    private var userId: Int = -1
    private var collectorJob: Job? = null
    private var limitToastShown = false

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userId = arguments?.getInt("USER_ID", -1) ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_transactions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())
        transactionDao = db.transactionDao()

        setupRecyclerView(view)
        setupMonthFilter(view)
        setupManualBalanceAdjustment(view)

        view.findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            val bottomSheet = AddTransactionBottomSheet()
            bottomSheet.setOnTransactionAddedListener {
                updateUIForSelectedMonth()
            }
            bottomSheet.show(parentFragmentManager, AddTransactionBottomSheet.TAG)
        }

        updateUIForSelectedMonth()
    }

    private fun setupRecyclerView(view: View) {
        val recycler = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.recyclerTransactions)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        adapter = TransactionAdapter(emptyList(), { transaction ->
            val intent = Intent(requireContext(), AddEditTransactionActivity::class.java)
            intent.putExtra("transaction_id", transaction.id)
            startActivity(intent)
        }, { transaction ->
            deleteTransaction(transaction)
        })
        recycler.adapter = adapter
    }

    private fun setupMonthFilter(view: View) {
        val btnFiltroMes = view.findViewById<ImageButton>(R.id.btnFiltroMes)
        btnFiltroMes.setOnClickListener {
            showMonthYearPicker()
        }
        updateMonthText()
    }

    private fun updateMonthText() {
        val months = arrayOf("Janeiro", "Fevereiro", "Marco", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro")
        view?.findViewById<TextView>(R.id.txtMesSelecionado)?.text = "${months[currentMonth]} $currentYear"
    }

    private fun showMonthYearPicker() {
        val items = arrayOf("Janeiro", "Fevereiro", "Marco", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro")
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Selecione o Mes")
            .setItems(items) { _, which ->
                currentMonth = which
                updateMonthText()
                updateUIForSelectedMonth()
            }
            .show()
    }

    private fun setupManualBalanceAdjustment(view: View) {
        view.findViewById<TextView>(R.id.btnAjustarSaldo).setOnClickListener {
            showAdjustmentDialog()
        }
    }

    private fun showAdjustmentDialog() {
        val input = EditText(requireContext())
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Ajuste de Saldo Manual")
            .setMessage("Digite o novo saldo atual:")
            .setView(input)
            .setPositiveButton("Ajustar") { _, _ ->
                val novoSaldo = input.text.toString().toDoubleOrNull() ?: 0.0
                adjustBalanceManually(novoSaldo)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun adjustBalanceManually(novoSaldo: Double) {
        lifecycleScope.launch {
            val saldoAtual = transactionDao.getTotalBalance() ?: 0.0
            val diferenca = novoSaldo - saldoAtual

            if (diferenca != 0.0) {
                val adjustmentTransaction = Transaction(
                    description = "Ajuste de Saldo Manual",
                    amount = if (diferenca > 0) kotlin.math.abs(diferenca) else -kotlin.math.abs(diferenca),
                    type = if (diferenca > 0) "income" else "expense",
                    date = Date(),
                    category = "Ajuste"
                )
                transactionDao.insert(adjustmentTransaction)
                Toast.makeText(requireContext(), "Saldo ajustado com sucesso", Toast.LENGTH_SHORT).show()
                updateUIForSelectedMonth()
            }
        }
    }

    fun updateUIForSelectedMonth() {
        val calendar = Calendar.getInstance()
        calendar.set(currentYear, currentMonth, 1, 0, 0, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val end = calendar.timeInMillis

        limitToastShown = false
        collectorJob?.cancel()
        collectorJob = lifecycleScope.launch {
            transactionDao.getTransactionsByPeriod(start, end).collectLatest { transactions ->
                adapter.updateList(transactions)
                updateSummary(transactions)
                updatePieChart(transactions)
            }
        }
    }

    private fun updateSummary(transactions: List<Transaction>) {
        val income = transactions.filter { it.type == "income" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "expense" }.sumOf { it.amount }
        val balance = income + expense // Expense is already negative

        view?.let { v ->
            v.findViewById<TextView>(R.id.txtSaldo).text = currencyFormat.format(balance)
            v.findViewById<TextView>(R.id.txtReceitas).text = currencyFormat.format(income)
            v.findViewById<TextView>(R.id.txtDespesas).text = currencyFormat.format(kotlin.math.abs(expense))

            updateLimitProgress(kotlin.math.abs(expense))
        }
    }

    private fun updateLimitProgress(totalExpenses: Double) {
        if (userId == -1) return

        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val db = AppDatabase.getDatabase(requireContext())
            val user = db.userDao().getUserById(userId)

            user?.let {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    val cardLimit = view?.findViewById<androidx.cardview.widget.CardView>(R.id.cardLimit)
                    val progressLimit = view?.findViewById<ProgressBar>(R.id.progressLimit)
                    val txtLimitValue = view?.findViewById<TextView>(R.id.txtLimitValue)

                    if (it.monthlyLimit > 0) {
                        cardLimit?.visibility = View.VISIBLE
                        val progress = ((totalExpenses / it.monthlyLimit) * 100).toInt()
                        progressLimit?.progress = if (progress > 100) 100 else progress

                        if (totalExpenses > it.monthlyLimit) {
                            progressLimit?.progressDrawable?.setTint(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.vermelho_despesa))
                        } else {
                            progressLimit?.progressDrawable?.setTint(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.azul_primario))
                        }

                        txtLimitValue?.text = "${currencyFormat.format(totalExpenses)} / ${currencyFormat.format(it.monthlyLimit)}"

                        if (totalExpenses > it.monthlyLimit && !limitToastShown) {
                            limitToastShown = true
                            Toast.makeText(
                                requireContext(),
                                "Voce ultrapassou seu limite mensal!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        cardLimit?.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun updatePieChart(transactions: List<Transaction>) {
        val expenses = transactions.filter { it.type == "expense" }
        val categoryMap = expenses.groupBy { it.category }.mapValues { entry -> entry.value.sumOf { it.amount } }

        if (categoryMap.isEmpty()) {
            view?.findViewById<PieChart>(R.id.pieChart)?.clear()
            return
        }

        val entries = categoryMap.map { PieEntry(kotlin.math.abs(it.value.toFloat()), it.key) }
        val dataSet = PieDataSet(entries, "")

        val premiumColors = listOf(
            Color.parseColor("#3A62D7"),
            Color.parseColor("#2196F3"),
            Color.parseColor("#00BCD4"),
            Color.parseColor("#673AB7"),
            Color.parseColor("#009688")
        )

        dataSet.colors = premiumColors
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 10f
        dataSet.setDrawValues(false)

        val pieChart = view?.findViewById<PieChart>(R.id.pieChart) ?: return
        pieChart.data = PieData(dataSet)
        pieChart.description.isEnabled = false
        pieChart.legend.isEnabled = false
        pieChart.isDrawHoleEnabled = true
        pieChart.setHoleColor(Color.TRANSPARENT)
        pieChart.transparentCircleRadius = 0f
        pieChart.holeRadius = 60f
        pieChart.setDrawEntryLabels(false)
        pieChart.animateY(800)
        pieChart.invalidate()
    }

    private fun deleteTransaction(transaction: Transaction) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Excluir")
            .setMessage("Deseja excluir esta transacao?")
            .setPositiveButton("Sim") { _, _ ->
                lifecycleScope.launch {
                    transactionDao.delete(transaction)
                }
            }
            .setNegativeButton("Nao", null)
            .show()
    }
}
