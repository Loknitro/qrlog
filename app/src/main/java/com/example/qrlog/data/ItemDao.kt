package com.example.qrlog.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.qrlog.model.Item
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    @Query("SELECT * FROM itens ORDER BY nome ASC")
    fun listarTodos(): Flow<List<Item>>

    @Query("SELECT * FROM itens WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): Item?

    @Query("SELECT * FROM itens WHERE codigo = :codigo LIMIT 1")
    suspend fun buscarPorCodigo(codigo: String): Item?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserir(item: Item)

    @Update
    suspend fun atualizar(item: Item)

    @Delete
    suspend fun excluir(item: Item)
}