package com.example.qrlog.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "itens",
    indices = [Index(value = ["codigo"], unique = true)]
)
data class Item(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val nome: String,
    val categoria: String,
    val codigo: String,
    val quantidade: Int
)