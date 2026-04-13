package com.example.controlefinanceiro.repository

import android.util.Log
import com.example.controlefinanceiro.api.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CryptoRepository {
    companion object {
        private const val TAG = "CryptoRepository"
    }

    suspend fun getPrices(): Map<String, Double>? {
         return withContext(Dispatchers.IO) {
             try {
                 val response = RetrofitClient.cryptoService.getPrices()
                 val result = mutableMapOf<String, Double>()
                 response["bitcoin"]?.let { result["bitcoin"] = it["brl"] ?: 0.0 }
                 response["ethereum"]?.let { result["ethereum"] = it["brl"] ?: 0.0 }
                 response["solana"]?.let { result["solana"] = it["brl"] ?: 0.0 }
                 response["cardano"]?.let { result["cardano"] = it["brl"] ?: 0.0 }
                 response["ripple"]?.let { result["ripple"] = it["brl"] ?: 0.0 }
                 response["polkadot"]?.let { result["polkadot"] = it["brl"] ?: 0.0 }
                 response["dogecoin"]?.let { result["dogecoin"] = it["brl"] ?: 0.0 }
                 result
             } catch (e: Exception) {
                 Log.e(TAG, "Erro ao buscar preços de criptomoedas", e)
                 null
             }
         }
    }
}