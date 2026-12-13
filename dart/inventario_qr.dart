class Categoria {
  final int id;
  final String nome;

  const Categoria({
    required this.id,
    required this.nome,
  });

  factory Categoria.fromJson(Map<String, dynamic> json) {
    return Categoria(
      id: json['id'] as int,
      nome: json['nome'] as String,
    );
  }

  Map<String, dynamic> toJson() => {
        'id': id,
        'nome': nome,
      };
}

class Item {
  final int id;
  final String nome;
  final Categoria categoria;
  final String codigo;
  final int quantidade;
  final DateTime? dataAquisicao;

  const Item({
    required this.id,
    required this.nome,
    required this.categoria,
    required this.codigo,
    required this.quantidade,
    this.dataAquisicao,
  });

  Item.fromJson(Map<String, dynamic> json)
      : id = json['id'] as int,
        nome = json['nome'] as String,
        categoria =
            Categoria.fromJson(json['categoria'] as Map<String, dynamic>),
        codigo = json['codigo'] as String,
        quantidade = json['quantidade'] as int,
        dataAquisicao = json['dataAquisicao'] != null
            ? DateTime.parse(json['dataAquisicao'] as String)
            : null;

  Map<String, dynamic> toJson() => {
        'id': id,
        'nome': nome,
        'categoria': categoria.toJson(),
        'codigo': codigo,
        'quantidade': quantidade,
        'dataAquisicao': dataAquisicao?.toIso8601String(),
      };
}

Future<List<Item>> buscarItens() async {
  await Future.delayed(const Duration(seconds: 1));

  final List dadosJson = [
    {
      'id': 1,
      'nome': 'Clean Code',
      'categoria': {'id': 1, 'nome': 'Livros'},
      'codigo': 'LIV-001',
      'quantidade': 3,
      'dataAquisicao': '2026-08-15',
    },
    {
      'id': 2,
      'nome': 'Kotlin em Ação',
      'categoria': {'id': 1, 'nome': 'Livros'},
      'codigo': 'LIV-002',
      'quantidade': 2,
      'dataAquisicao': null,
    },
    {
      'id': 3,
      'nome': 'Chave de Fenda Phillips',
      'categoria': {'id': 2, 'nome': 'Ferramentas'},
      'codigo': 'FER-001',
      'quantidade': 5,
      'dataAquisicao': '2026-09-10',
    },
    {
      'id': 4,
      'nome': 'Multímetro Digital',
      'categoria': {'id': 3, 'nome': 'Laboratório'},
      'codigo': 'LAB-001',
      'quantidade': 2,
      'dataAquisicao': '2026-10-01',
    },
    {
      'id': 5,
      'nome': 'Ferro de Solda 60W',
      'categoria': {'id': 3, 'nome': 'Laboratório'},
      'codigo': 'LAB-002',
      'quantidade': 3,
      'dataAquisicao': null,
    },
  ];

  return dadosJson.map((json) => Item.fromJson(json)).toList();
}

Future<void> main() async {
  print('Buscando itens do inventário...');
  final itens = await buscarItens();

  final Map<String, List<Item>> agrupados = {};
  for (final item in itens) {
    agrupados.putIfAbsent(item.categoria.nome, () => []).add(item);
  }

  agrupados.forEach((nomeCategoria, listaItens) {
    print('\n=== $nomeCategoria ===');
    for (final item in listaItens) {
      final data = item.dataAquisicao != null
          ? '${item.dataAquisicao!.day.toString().padLeft(2, '0')}/'
              '${item.dataAquisicao!.month.toString().padLeft(2, '0')}/'
              '${item.dataAquisicao!.year}'
          : 'Não informada';
      print(
        '- ${item.nome} | Código: ${item.codigo} | Qtd: ${item.quantidade} | Aquisição: $data',
      );
    }
  });
}