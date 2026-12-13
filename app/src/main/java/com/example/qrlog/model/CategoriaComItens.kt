package com.example.qrlog.model

import androidx.room.Embedded
import androidx.room.Relation

data class CategoriaComItens(
    @Embedded val categoria: Categoria,
    @Relation(
        parentColumn = "id",
        entityColumn = "categoriaId"
    )
    val itens: List<Item>
)