package com.example.qrlog.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qrlog.model.Item
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class InventarioUiState(
    val itensAgrupados: Map<String, List<Item>> = emptyMap(),
    val categorias: List<String> = emptyList(),
    val categoriaSelecionada: String = "Todas",
    val textoBusca: String = ""
)

class InventarioViewModel : ViewModel() {

    private val itensIniciais = listOf(
        Item(1, "Clean Code", "Livros", "QR-LIV-001", 3),
        Item(2, "Kotlin em Ação", "Livros", "QR-LIV-002", 2),
        Item(3, "Estruturas de Dados", "Livros", "QR-LIV-003", 4),
        Item(4, "Arquitetura Limpa", "Livros", "QR-LIV-004", 1),
        Item(5, "Chave de Fenda Phillips", "Ferramentas", "QR-FER-001", 5),
        Item(6, "Alicate de Corte", "Ferramentas", "QR-FER-002", 2),
        Item(7, "Trena 5m", "Ferramentas", "QR-FER-003", 3),
        Item(8, "Parafusadeira 12V", "Ferramentas", "QR-FER-004", 1),
        Item(9, "Multímetro Digital", "Laboratório", "QR-LAB-001", 2),
        Item(10, "Ferro de Solda 60W", "Laboratório", "QR-LAB-002", 3),
        Item(11, "Protoboard 830 pontos", "Laboratório", "QR-LAB-003", 6),
        Item(12, "Osciloscópio Portátil", "Laboratório", "QR-LAB-004", 1)
    )

    private val _itens = MutableStateFlow(itensIniciais)
    private val _categoriaSelecionada = MutableStateFlow("Todas")
    private val _textoBusca = MutableStateFlow("")

    val uiState: StateFlow<InventarioUiState> = combine(
        _itens,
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
}