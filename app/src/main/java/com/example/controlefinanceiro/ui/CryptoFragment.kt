package com.example.controlefinanceiro.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.controlefinanceiro.R
import com.example.controlefinanceiro.repository.CryptoRepository
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class CryptoFragment : Fragment() {

    private val cryptoRepository = CryptoRepository()
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    
    private var pricesBRL = mutableMapOf<String, Double>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_crypto, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
         super.onViewCreated(view, savedInstanceState)

         val editQtdBTC = view.findViewById<EditText>(R.id.editQtdBTC)
         val editQtdETH = view.findViewById<EditText>(R.id.editQtdETH)
         val editQtdSOL = view.findViewById<EditText>(R.id.editQtdSOL)
         val editQtdDOGE = view.findViewById<EditText>(R.id.editQtdDOGE)
         val btnSalvar = view.findViewById<Button>(R.id.btnSalvarCarteira)

         // Verificar se views não são nulas antes de usar
         if (editQtdBTC == null || editQtdETH == null || editQtdSOL == null || editQtdDOGE == null || btnSalvar == null) {
             Toast.makeText(context, "Erro ao carregar formulário", Toast.LENGTH_SHORT).show()
             return
         }

         val prefs = requireActivity().getSharedPreferences("wallet_prefs", Context.MODE_PRIVATE)
         editQtdBTC.setText(prefs.getFloat("btc_qtd", 0f).toString())
         editQtdETH.setText(prefs.getFloat("eth_qtd", 0f).toString())
         editQtdSOL.setText(prefs.getFloat("sol_qtd", 0f).toString())
         editQtdDOGE.setText(prefs.getFloat("doge_qtd", 0f).toString())

         btnSalvar.setOnClickListener {
             try {
                 val qBtc = editQtdBTC.text.toString().toFloatOrNull() ?: 0f
                 val qEth = editQtdETH.text.toString().toFloatOrNull() ?: 0f
                 val qSol = editQtdSOL.text.toString().toFloatOrNull() ?: 0f
                 val qDoge = editQtdDOGE.text.toString().toFloatOrNull() ?: 0f

                 prefs.edit().apply {
                     putFloat("btc_qtd", qBtc)
                     putFloat("eth_qtd", qEth)
                     putFloat("sol_qtd", qSol)
                     putFloat("doge_qtd", qDoge)
                     apply()
                 }
                 Toast.makeText(context, "Carteira atualizada!", Toast.LENGTH_SHORT).show()
                 updateTotalValue()
             } catch (e: Exception) {
                 Toast.makeText(context, "Erro ao salvar carteira: ${e.message}", Toast.LENGTH_SHORT).show()
             }
         }

         loadPrices()
     }

    private fun loadPrices() {
        lifecycleScope.launch {
            val prices = cryptoRepository.getPrices()
            if (prices != null) {
                pricesBRL.putAll(prices)
                
                view?.findViewById<TextView>(R.id.txtPriceBTC)?.text = currencyFormat.format(pricesBRL["bitcoin"] ?: 0.0)
                view?.findViewById<TextView>(R.id.txtPriceETH)?.text = currencyFormat.format(pricesBRL["ethereum"] ?: 0.0)
                view?.findViewById<TextView>(R.id.txtPriceSOL)?.text = currencyFormat.format(pricesBRL["solana"] ?: 0.0)
                view?.findViewById<TextView>(R.id.txtPriceDOGE)?.text = currencyFormat.format(pricesBRL["dogecoin"] ?: 0.0)
                
                updateTotalValue()
            }
        }
    }

    private fun updateTotalValue() {
        val prefs = requireActivity().getSharedPreferences("wallet_prefs", Context.MODE_PRIVATE)
        val qBtc = prefs.getFloat("btc_qtd", 0f).toDouble()
        val qEth = prefs.getFloat("eth_qtd", 0f).toDouble()
        val qSol = prefs.getFloat("sol_qtd", 0f).toDouble()
        val qDoge = prefs.getFloat("doge_qtd", 0f).toDouble()

        val total = (qBtc * (pricesBRL["bitcoin"] ?: 0.0)) + 
                    (qEth * (pricesBRL["ethereum"] ?: 0.0)) +
                    (qSol * (pricesBRL["solana"] ?: 0.0)) +
                    (qDoge * (pricesBRL["dogecoin"] ?: 0.0))

        view?.findViewById<TextView>(R.id.txtTotalInvestido)?.text = currencyFormat.format(total)
    }
}