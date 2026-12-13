package com.seu.pacote.ui

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.qrlog.data.AppDatabase
import com.example.qrlog.model.Item
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InventarioUiState(
    val itensAgrupados: Map<String, List<Item>> = emptyMap(),
    val categorias: List<String> = listOf("Todas"),
    val categoriaSelecionada: String = "Todas",
    val textoBusca: String = ""
)

class InventarioViewModel(application: Application) : AndroidViewModel(application) {

    private val itemDao = AppDatabase.getInstance(application).itemDao()

    private val _categoriaSelecionada = MutableStateFlow("Todas")
    private val _textoBusca = MutableStateFlow("")

    val uiState: StateFlow<InventarioUiState> = combine(
        itemDao.listarTodos(),
        _categoriaSelecionada,
        _textoBusca
    ) { itens, categoria, busca ->
        val categoriasDisponiveis = listOf("Todas") + itens.map { it.categoria }.distinct().sorted()

        val filtrados = itens.filter { item ->
            val bateCategoria = categoria == "Todas" || item.categoria == categoria
            val bateBusca = busca.isBlank() || item.nome.contains(busca.trim(), ignoreCase = true)
            bateCategoria && bateBusca
        }

        InventarioUiState(
            itensAgrupados = filtrados.groupBy { it.categoria }.toSortedMap(),
            categorias = categoriasDisponiveis,
            categoriaSelecionada = categoria,
            textoBusca = busca
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InventarioUiState()
    )

    fun onCategoriaSelecionada(categoria: String) {
        _categoriaSelecionada.value = categoria
    }

    fun onTextoBuscaAlterado(novoTexto: String) {
        _textoBusca.value = novoTexto
    }

    fun buscarPorId(id: Int, onResult: (Item?) -> Unit) {
        viewModelScope.launch {
            onResult(itemDao.buscarPorId(id))
        }
    }

    fun salvarItem(
        item: Item,
        onSucesso: () -> Unit,
        onErroCodigoDuplicado: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                if (item.id == 0) {
                    itemDao.inserir(item)
                } else {
                    itemDao.atualizar(item)
                }
                onSucesso()
            } catch (_: SQLiteConstraintException) {
                onErroCodigoDuplicado()
            }
        }
    }

    fun excluirItem(item: Item, onSucesso: () -> Unit) {
        viewModelScope.launch {
            itemDao.excluir(item)
            onSucesso()
        }
    }
}