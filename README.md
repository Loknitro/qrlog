# QR Log

Aplicativo Android nativo (Kotlin + Jetpack Compose + Material 3) para catalogação e controle de inventário com leitura de QR Code.

- **Disciplina:** ADS1252 - Desenvolvimento de Aplicativos para Dispositivos Móveis (2026.2)
- **Professor:** Rafael Leal Martins

---

## Localização dos requisitos no projeto

Base dos pacotes: `app/src/main/java/com/example/qrlog/`

### Parte A — Lista reativa
- **Modelo `Item`:** `model/Item.kt`
- **ViewModel, `StateFlow<InventarioUiState>` e `combine`:** `ui/InventarioViewModel.kt`
- **Tela principal (`LazyColumn` com `stickyHeader`, `FilterChip`, busca e `collectAsStateWithLifecycle`):** `ui/InventarioScreen.kt`
---
### Parte B — Persistência local com Room
- **Entidade `@Entity` com `id` autogerado e `codigo` único:** `model/Item.kt`
- **DAO (`@Dao` com `Flow` e funções `suspend`):** `data/ItemDao.kt`
- **Banco de dados Room:** `data/AppDatabase.kt`
- **Cadastro e edição com validação:** `ui/CadastroEdicaoScreen.kt`
- **Detalhes e exclusão com `AlertDialog`:** `ui/DetalhesScreen.kt`
- **Navegação (Navigation Compose):** `ui/AppNavigation.kt`
---
### Parte C — Persistência avançada
- **Entidade `Categoria` e relação 1:N (`@ForeignKey`):** `model/Categoria.kt` e `model/Item.kt`
- **Relação `CategoriaComItens` (`@Embedded` e `@Relation`):** `model/CategoriaComItens.kt` e `data/CategoriaDao.kt`
- **Migração v1 → v2 (`dataAquisicao` sem destruição de dados):** `data/AppDatabase.kt` (`MIGRATION_1_2`)
- **Camada Repository:** `data/InventarioRepository.kt`
- **Preferences DataStore (ordenação e tema):** `data/PreferenciasDataStore.kt`, `ui/InventarioViewModel.kt` e `MainActivity.kt`

## Teste da migração do banco

Com a primeira versão de banco na parte B, cadastrei itens em diferentes categorias.
Na parte C, a versão foi executada diretamente por cima da instalação prévia, sem desinstalar o app,
ativando o  `MIGRATION_1_2`. Ao reabrir, todos os itens estavam preservados, já vinculados às suas categorias na nova tabela
`categorias` e com `dataAquisicao` "Não informada", podendo seguir com os registros de cadastro normalmente.

---

### Parte D — Leitor de QR Code
- **Declaração da permissão de câmera:** `app/src/main/AndroidManifest.xml`
- **Botão "Escanear" na tela principal:** `ui/InventarioScreen.kt`
- **Câmera com CameraX (`PreviewView` no `AndroidView`), ML Kit (`FORMAT_QR_CODE` em `ImageAnalysis.Analyzer`), permissão em tempo de execução com tela de recusa/tentar novamente e trava após a primeira leitura (`AtomicBoolean` + `unbindAll()`):** `ui/ScannerScreen.kt`
- **Busca por código no banco:** `ui/InventarioViewModel.kt` (`buscarPorCodigo`) e `data/InventarioRepository.kt`
- **Redirecionamento para Detalhes (item existente) ou Cadastro pré-preenchido (código novo):** `ui/AppNavigation.kt` e `ui/CadastroEdicaoScreen.kt` (`codigoInicial`)

### Parte E — Estudo de Dart
- **Código Dart:** *(A preencher com o caminho `dart/` e/ou link do DartPad)*



## Comparação: Dart x Kotlin

*(A preencher na Parte E)*