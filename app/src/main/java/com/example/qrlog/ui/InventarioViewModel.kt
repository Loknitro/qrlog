package com.example.qrlog.ui

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.qrlog.data.AppDatabase
import com.example.qrlog.data.InventarioRepository
import com.example.qrlog.data.ItemDetalhes
import com.example.qrlog.data.Ordenacao
import com.example.qrlog.data.PreferenciasDataStore
import com.example.qrlog.data.TemaApp
import com.example.qrlog.model.CategoriaComItens
import com.example.qrlog.model.Item
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InventarioUiState(
    val categoriasComItens: List<CategoriaComItens> = emptyList(),
    val categorias: List<String> = listOf("Todas"),
    val categoriaSelecionada: String = "Todas",
    val textoBusca: String = "",
    val ordenacao: Ordenacao = Ordenacao.NOME,
    val tema: TemaApp = TemaApp.SISTEMA
)

class InventarioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: InventarioRepository

    init {
        val db = AppDatabase.getInstance(application)
        val prefs = PreferenciasDataStore(application)
        repository = InventarioRepository(db.itemDao(), db.categoriaDao(), prefs)
    }

    private val _categoriaSelecionada = MutableStateFlow("Todas")
    private val _textoBusca = MutableStateFlow("")

    val uiState: StateFlow<InventarioUiState> = combine(
        repository.categoriasComItens,
        _categoriaSelecionada,
        _textoBusca,
        repository.preferencias
    ) { grupos, categoriaSelecionada, busca, prefs ->
        val nomesCategorias = listOf("Todas") + grupos
            .filter { it.itens.isNotEmpty() }
            .map { it.categoria.nome }

        val gruposFiltrados = grupos
            .filter { categoriaSelecionada == "Todas" || it.categoria.nome == categoriaSelecionada }
            .map { grupo ->
                val itensFiltrados = grupo.itens.filter { item ->
                    busca.isBlank() || item.nome.contains(busca.trim(), ignoreCase = true)
                }
                val itensOrdenados = when (prefs.ordenacao) {
                    Ordenacao.NOME -> itensFiltrados.sortedBy { it.nome.lowercase() }
                    Ordenacao.QUANTIDADE -> itensFiltrados.sortedByDescending { it.quantidade }
                }
                grupo.copy(itens = itensOrdenados)
            }
            .filter { it.itens.isNotEmpty() }

        InventarioUiState(
            categoriasComItens = gruposFiltrados,
            categorias = nomesCategorias,
            categoriaSelecionada = categoriaSelecionada,
            textoBusca = busca,
            ordenacao = prefs.ordenacao,
            tema = prefs.tema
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

    fun onOrdenacaoAlterada(ordenacao: Ordenacao) {
        viewModelScope.launch { repository.salvarOrdenacao(ordenacao) }
    }

    fun onTemaAlterado(tema: TemaApp) {
        viewModelScope.launch { repository.salvarTema(tema) }
    }

    fun buscarDetalhesPorId(id: Int, onResult: (ItemDetalhes?) -> Unit) {
        viewModelScope.launch {
            onResult(repository.buscarDetalhesPorId(id))
        }
    }

    fun salvarItem(
        id: Int,
        nome: String,
        nomeCategoria: String,
        codigo: String,
        quantidade: Int,
        dataAquisicao: String?,
        onSucesso: () -> Unit,
        onErroCodigoDuplicado: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.salvarItem(id, nome, nomeCategoria, codigo, quantidade, dataAquisicao)
                onSucesso()
            } catch (_: SQLiteConstraintException) {
                onErroCodigoDuplicado()
            }
        }
    }

    fun excluirItem(item: Item, onSucesso: () -> Unit) {
        viewModelScope.launch {
            repository.excluirItem(item)
            onSucesso()
        }
    }

    fun buscarPorCodigo(codigo: String, onResult: (Item?) -> Unit) {
        viewModelScope.launch {
            onResult(repository.buscarPorCodigo(codigo))
        }
    }
}