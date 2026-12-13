package com.example.qrlog.data

import com.example.qrlog.model.Categoria
import com.example.qrlog.model.CategoriaComItens
import com.example.qrlog.model.Item
import kotlinx.coroutines.flow.Flow

data class ItemDetalhes(
    val item: Item,
    val nomeCategoria: String
)

class InventarioRepository(
    private val itemDao: ItemDao,
    private val categoriaDao: CategoriaDao,
    private val preferenciasDataStore: PreferenciasDataStore
) {
    val categoriasComItens: Flow<List<CategoriaComItens>> =
        categoriaDao.listarCategoriasComItens()

    val preferencias: Flow<PreferenciasUsuario> =
        preferenciasDataStore.preferenciasFlow

    suspend fun buscarDetalhesPorId(id: Int): ItemDetalhes? {
        val item = itemDao.buscarPorId(id) ?: return null
        val categoria = categoriaDao.buscarPorId(item.categoriaId)
        return ItemDetalhes(item = item, nomeCategoria = categoria?.nome ?: "Geral")
    }

    suspend fun buscarPorCodigo(codigo: String): Item? =
        itemDao.buscarPorCodigo(codigo)

    suspend fun salvarItem(
        id: Int,
        nome: String,
        nomeCategoria: String,
        codigo: String,
        quantidade: Int,
        dataAquisicao: String?
    ) {
        val categoriaLimpa = nomeCategoria.trim().ifBlank { "Geral" }
        val categoriaExistente = categoriaDao.buscarPorNome(categoriaLimpa)
        val categoriaId = if (categoriaExistente != null) {
            categoriaExistente.id
        } else {
            val novoId = categoriaDao.inserir(Categoria(nome = categoriaLimpa))
            if (novoId != -1L) novoId.toInt()
            else categoriaDao.buscarPorNome(categoriaLimpa)!!.id
        }

        val item = Item(
            id = id,
            nome = nome.trim(),
            categoriaId = categoriaId,
            codigo = codigo.trim(),
            quantidade = quantidade,
            dataAquisicao = dataAquisicao?.trim()?.ifBlank { null }
        )

        if (id == 0) itemDao.inserir(item) else itemDao.atualizar(item)
    }

    suspend fun excluirItem(item: Item) {
        itemDao.excluir(item)
    }

    suspend fun salvarOrdenacao(ordenacao: Ordenacao) {
        preferenciasDataStore.salvarOrdenacao(ordenacao)
    }

    suspend fun salvarTema(tema: TemaApp) {
        preferenciasDataStore.salvarTema(tema)
    }
}