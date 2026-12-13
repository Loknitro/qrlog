package com.example.qrlog.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class Ordenacao(val label: String) {
    NOME("Nome"),
    QUANTIDADE("Quantidade")
}

enum class TemaApp(val label: String) {
    SISTEMA("Sistema"),
    CLARO("Claro"),
    ESCURO("Escuro")
}

data class PreferenciasUsuario(
    val ordenacao: Ordenacao = Ordenacao.NOME,
    val tema: TemaApp = TemaApp.SISTEMA
)

private val Context.dataStore by preferencesDataStore(name = "qr_log_prefs")

class PreferenciasDataStore(private val context: Context) {

    private val chaveOrdenacao = stringPreferencesKey("ordenacao")
    private val chaveTema = stringPreferencesKey("tema")

    val preferenciasFlow: Flow<PreferenciasUsuario> = context.dataStore.data.map { prefs ->
        val ord = prefs[chaveOrdenacao]?.let {
            runCatching { Ordenacao.valueOf(it) }.getOrDefault(Ordenacao.NOME)
        } ?: Ordenacao.NOME

        val tema = prefs[chaveTema]?.let {
            runCatching { TemaApp.valueOf(it) }.getOrDefault(TemaApp.SISTEMA)
        } ?: TemaApp.SISTEMA

        PreferenciasUsuario(ordenacao = ord, tema = tema)
    }

    suspend fun salvarOrdenacao(ordenacao: Ordenacao) {
        context.dataStore.edit { it[chaveOrdenacao] = ordenacao.name }
    }

    suspend fun salvarTema(tema: TemaApp) {
        context.dataStore.edit { it[chaveTema] = tema.name }
    }
}