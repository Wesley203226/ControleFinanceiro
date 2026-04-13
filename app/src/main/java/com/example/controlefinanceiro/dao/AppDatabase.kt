package com.example.controlefinanceiro.dao

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.controlefinanceiro.domain.Transaction
import com.example.controlefinanceiro.domain.User
import com.example.controlefinanceiro.util.Converters

@Database(
    entities = [User::class, Transaction::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
             return INSTANCE ?: synchronized(this) {
                 val instance = Room.databaseBuilder(
                     context.applicationContext,
                     AppDatabase::class.java,
                     "bd_controle_financeiro"
                 )
                 // fallbackToDestructiveMigration pode causar perda de dados!
                 // Considere criar migrations automáticas no futuro
                 .fallbackToDestructiveMigration()
                 .build()
                 INSTANCE = instance
                 instance
             }
         }
    }
}