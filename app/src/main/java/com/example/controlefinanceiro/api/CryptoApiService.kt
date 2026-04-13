package com.example.controlefinanceiro.api

import retrofit2.http.GET
import retrofit2.http.Query

interface CryptoApiService {
    @GET("simple/price")
    suspend fun getPrices(
        @Query("ids") ids: String = "bitcoin,ethereum,solana,cardano,ripple,polkadot,dogecoin",
        @Query("vs_currencies") vsCurrency: String = "brl"
    ): Map<String, Map<String, Double>>
}