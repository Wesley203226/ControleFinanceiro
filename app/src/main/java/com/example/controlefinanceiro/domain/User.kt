package com.example.controlefinanceiro.domain

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users") // Define que esta classe será uma tabela no Room chamada "users"
data class User(
    @PrimaryKey(autoGenerate = true) var uid: Int = 0, // AutoGenerate faz o ID crescer sozinho (1, 2, 3...)
    @ColumnInfo(name = "nome") var nome: String,
    @ColumnInfo(name = "email") var email: String,
    @ColumnInfo(name = "senha") var senha: String,
    @ColumnInfo(name = "monthlyLimit") var monthlyLimit: Double = 0.0
) {
    override fun toString(): String {
        return nome // Para aparecer só o nome se jogarmos numa lista
    }
}