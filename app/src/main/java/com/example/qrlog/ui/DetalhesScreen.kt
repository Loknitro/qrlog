package com.example.qrlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.qrlog.data.ItemDetalhes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalhesScreen(
    itemId: Int,
    viewModel: InventarioViewModel,
    onVoltar: () -> Unit,
    onEditarClick: (Int) -> Unit
) {
    var detalhes by remember { mutableStateOf<ItemDetalhes?>(null) }
    var mostrarDialogExclusao by remember { mutableStateOf(false) }

    LaunchedEffect(itemId) {
        viewModel.buscarDetalhesPorId(itemId) { encontrado ->
            detalhes = encontrado
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes do Item") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        val atual = detalhes
        if (atual == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text("Carregando item...")
            }
        } else {
            val item = atual.item
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(item.nome, style = MaterialTheme.typography.headlineSmall)
                Text("Categoria: ${atual.nomeCategoria}", style = MaterialTheme.typography.bodyLarge)
                Text("Código QR: ${item.codigo}", style = MaterialTheme.typography.bodyLarge)
                Text("Quantidade: ${item.quantidade}", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "Data de aquisição: ${item.dataAquisicao ?: "Não informada"}",
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onEditarClick(item.id) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Editar")
                    }
                    OutlinedButton(
                        onClick = { mostrarDialogExclusao = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Excluir")
                    }
                }
            }

            if (mostrarDialogExclusao) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogExclusao = false },
                    title = { Text("Excluir item") },
                    text = { Text("Deseja realmente excluir \"${item.nome}\"? Esta ação não pode ser desfeita.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                mostrarDialogExclusao = false
                                viewModel.excluirItem(item, onSucesso = onVoltar)
                            }
                        ) {
                            Text("Excluir", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarDialogExclusao = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}