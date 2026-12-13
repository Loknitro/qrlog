package com.example.qrlog.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.qrlog.data.Ordenacao
import com.example.qrlog.data.TemaApp
import com.example.qrlog.model.Item

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun InventarioScreen(
    viewModel: InventarioViewModel,
    onAdicionarClick: () -> Unit,
    onEscanearClick: () -> Unit,
    onItemClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var menuOrdenacaoAberto by remember { mutableStateOf(false) }
    var menuTemaAberto by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("QR Log") },
                actions = {
                    TextButton(onClick = onEscanearClick) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Escanear")
                    }
                    Box {
                        IconButton(onClick = { menuOrdenacaoAberto = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Ordenar")
                        }
                        DropdownMenu(
                            expanded = menuOrdenacaoAberto,
                            onDismissRequest = { menuOrdenacaoAberto = false }
                        ) {
                            Ordenacao.entries.forEach { opcao ->
                                val prefixo = if (uiState.ordenacao == opcao) "✓ " else ""
                                DropdownMenuItem(
                                    text = { Text("${prefixo}Ordenar por ${opcao.label}") },
                                    onClick = {
                                        viewModel.onOrdenacaoAlterada(opcao)
                                        menuOrdenacaoAberto = false
                                    }
                                )
                            }
                        }
                    }

                    Box {
                        IconButton(onClick = { menuTemaAberto = true }) {
                            Icon(Icons.Default.DarkMode, contentDescription = "Tema")
                        }
                        DropdownMenu(
                            expanded = menuTemaAberto,
                            onDismissRequest = { menuTemaAberto = false }
                        ) {
                            TemaApp.entries.forEach { opcao ->
                                val prefixo = if (uiState.tema == opcao) "✓ " else ""
                                DropdownMenuItem(
                                    text = { Text("${prefixo}Tema: ${opcao.label}") },
                                    onClick = {
                                        viewModel.onTemaAlterado(opcao)
                                        menuTemaAberto = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdicionarClick) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar item")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = uiState.textoBusca,
                onValueChange = viewModel::onTextoBuscaAlterado,
                label = { Text("Buscar por nome") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(uiState.categorias) { categoria ->
                    FilterChip(
                        selected = uiState.categoriaSelecionada == categoria,
                        onClick = { viewModel.onCategoriaSelecionada(categoria) },
                        label = { Text(categoria) }
                    )
                }
            }

            if (uiState.categoriasComItens.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum item cadastrado. Toque no + para adicionar.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    uiState.categoriasComItens.forEach { grupo ->
                        stickyHeader(key = "cat_${grupo.categoria.id}") {
                            Text(
                                text = grupo.categoria.nome,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(vertical = 6.dp)
                            )
                        }

                        items(grupo.itens, key = { it.id }) { item ->
                            ItemCard(item = item, onClick = { onItemClick(item.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemCard(item: Item, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nome,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Código: ${item.codigo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "Qtd: ${item.quantidade}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}