package com.example.controlefinanceiro.domain

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    val description: String,
    val amount: Double,      // positivo para receita, negativo para despesa
    val type: String,        // "income" ou "expense"
    val date: Date,
    val category: String,    // ex: "Alimentação", "Transporte", "Salário", "Cripto"
    val subcategory: String? = null // ex: "Vale Alimentação", "Vale Transporte", "Bônus"
)