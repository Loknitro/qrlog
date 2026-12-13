package com.example.qrlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.qrlog.model.Item
import com.seu.pacote.ui.InventarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroEdicaoScreen(
    itemId: Int?,
    viewModel: InventarioViewModel,
    onVoltar: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var quantidadeTexto by remember { mutableStateOf("1") }
    var mensagemErro by remember { mutableStateOf<String?>(null) }

    val modoEdicao = itemId != null && itemId > 0

    LaunchedEffect(itemId) {
        if (modoEdicao) {
            viewModel.buscarPorId(itemId) { encontrado ->
                encontrado?.let {
                    nome = it.nome
                    categoria = it.categoria
                    codigo = it.codigo
                    quantidadeTexto = it.quantidade.toString()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (modoEdicao) "Editar Item" else "Novo Item") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it; mensagemErro = null },
                label = { Text("Nome *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = categoria,
                onValueChange = { categoria = it; mensagemErro = null },
                label = { Text("Categoria (ex.: Livros, Ferramentas)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it; mensagemErro = null },
                label = { Text("Código QR *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = quantidadeTexto,
                onValueChange = { quantidadeTexto = it; mensagemErro = null },
                label = { Text("Quantidade *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            mensagemErro?.let { erro ->
                Text(
                    text = erro,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    val qtd = quantidadeTexto.toIntOrNull()
                    when {
                        nome.isBlank() -> mensagemErro = "O nome é obrigatório."
                        codigo.isBlank() -> mensagemErro = "O código é obrigatório."
                        qtd == null || qtd < 0 -> mensagemErro = "A quantidade deve ser um número maior ou igual a zero."
                        else -> {
                            val item = Item(
                                id = if (modoEdicao) itemId!! else 0,
                                nome = nome.trim(),
                                categoria = categoria.trim().ifBlank { "Geral" },
                                codigo = codigo.trim(),
                                quantidade = qtd
                            )
                            viewModel.salvarItem(
                                item = item,
                                onSucesso = onVoltar,
                                onErroCodigoDuplicado = {
                                    mensagemErro = "Já existe um item cadastrado com este código."
                                }
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (modoEdicao) "Salvar alterações" else "Cadastrar")
            }
        }
    }
}