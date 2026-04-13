package com.example.controlefinanceiro.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.controlefinanceiro.domain.User

@Dao
interface UserDao {
    // Busca todos os usuários salvos
    @Query("SELECT * FROM users")
    fun getAll(): List<User>

    // Usado para o Login: busca um usuário com email e senha específicos
    @Query("SELECT * FROM users WHERE email = :email AND senha = :senha")
    suspend fun getUser(email: String, senha: String): User?

    @Query("SELECT * FROM users WHERE uid = :id")
    suspend fun getUserById(id: Int): User?

    // Insere um novo usuário (O Room gera o ID sozinho agora!)
    @Insert
    suspend fun insertOne(user: User)

    // Atualiza um usuário existente
    @Update
    suspend fun updateOne(user: User)

    // Deleta um usuário
    @Delete
    suspend fun delete(user: User)
}