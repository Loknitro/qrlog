package com.example.qrlog.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.qrlog.model.Categoria
import com.example.qrlog.model.CategoriaComItens
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoriaDao {

    @Transaction
    @Query("SELECT * FROM categorias ORDER BY nome ASC")
    fun listarCategoriasComItens(): Flow<List<CategoriaComItens>>

    @Query("SELECT * FROM categorias WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): Categoria?

    @Query("SELECT * FROM categorias WHERE nome = :nome LIMIT 1")
    suspend fun buscarPorNome(nome: String): Categoria?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserir(categoria: Categoria): Long
}