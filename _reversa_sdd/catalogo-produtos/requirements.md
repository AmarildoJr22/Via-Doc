# Catálogo de Produtos

## Visão Geral

Mantém o catálogo local de produtos (EAN-13 + descrição), base para as coletas. Oferece catálogo de exemplo no primeiro uso, importação de arquivo texto, busca e paginação simples. 🟢

## Responsabilidades

- Prover catálogo inicial de exemplo. 🟢
- Importar produtos de arquivo `.txt` (ISO-8859-1). 🟢
- Substituir o exemplo na primeira importação e fazer merge nas seguintes. 🟢
- Buscar por código/descrição e limitar a renderização. 🟢
- Abrir detalhe do produto e adicioná-lo a uma coleta. 🟢

## Regras de Negócio

- Produto = `{codigo: EAN-13, descricao}`. 🟢
- Importação: cada linha = 13 primeiros caracteres (código, regex `^\d{13}$`) + descrição não vazia; senão a linha é ignorada e contada. 🟢
- Arquivo lido em `ISO-8859-1`. 🟢
- Primeira importação substitui o catálogo de exemplo (`catalogoEhExemplo=true`); depois merge por código (última ocorrência vence). 🟢
- Renderização limitada a 120 itens, com "carregar mais" (+120). 🟢
- Remover/restaurar catálogo é reversível via undo (1 nível). 🟢

## Requisitos Funcionais

| ID | Requisito | Prioridade | Critério de Aceite |
|----|-----------|-----------|-------------------|
| RF-01 | Catálogo de exemplo no primeiro uso | Must | Lista preenchida ao abrir vazio |
| RF-02 | Importar `.txt` (EAN + descrição) | Must | Produtos válidos importados; inválidos ignorados |
| RF-03 | Substituir exemplo na 1ª importação | Must | `catalogoEhExemplo` vira false |
| RF-04 | Merge por código nas demais importações | Must | Sem duplicar código; último vence |
| RF-05 | Busca reativa | Should | Lista filtra por código/descrição |
| RF-06 | Carregar mais itens | Should | +120 por clique |
| RF-07 | Abrir detalhe e adicionar à coleta | Should | Item vai para coleta ativa |
| RF-08 | Remover/restaurar catálogo com undo | Could | Ação reversível |

## Requisitos Não Funcionais

| Tipo | Requisito inferido | Evidência no código | Confiança |
|------|--------------------|---------------------|-----------|
| Performance | Limite de 120 itens por render | `HTML/index.html:1567` | 🟢 |
| Compatibilidade | Leitura ISO-8859-1 para arquivos legados | `HTML/index.html:4093` | 🟢 |
| Integridade | Dedupe por código no merge | `HTML/index.html:4082-4085` | 🟢 |

## Critérios de Aceitação

```gherkin
Dado que o catálogo está vazio no primeiro uso
Quando abro o app
Então um catálogo de exemplo é carregado

Dado que estou no catálogo
Quando importo um arquivo com linhas "EAN13+descrição"
Então os produtos válidos substituem o exemplo e os inválidos são ignorados

Dado que o catálogo já é real
Quando importo outro arquivo
Então os produtos são mesclados por código

Dado que a lista tem mais de 120 itens
Quando abro o catálogo
Então vejo 120 e posso carregar mais

Dado que busco um termo
Quando digito
Então a lista filtra em tempo real
```

## Prioridade (MoSCoW)

| Requisito | MoSCoW | Justificativa |
|-----------|--------|---------------|
| Importação | Must | Fonte real dos dados |
| Seed de exemplo | Must | Primeiro uso funcional |
| Merge/dedupe | Must | Evita duplicatas |
| Busca/paginação | Should | Performance e usabilidade |
| Detalhe/adicionar à coleta | Should | Conveniência |
| Undo de catálogo | Could | Recuperação de erro |

## Rastreabilidade de Código

| Arquivo | Função / Classe | Cobertura |
|---------|-----------------|-----------|
| `HTML/index.html` | `catalogoExemplo` (1887), `seedExemplo` (1955) | 🟢 |
| `HTML/index.html` | `importarCatalogo` (4059), `handleChange` import (4057) | 🟢 |
| `HTML/index.html` | `renderCatalogo` (3288), `abrirDrawerItem` (3761), `abrir-produto` (3854) | 🟢 |
| `HTML/index.html` | `ACOES['abrir-catalogo']` (3839), `remover-catalogo-exemplo` (3840), `restaurar-catalogo` (3848), `catalogo-mais` (3853), `prod-add-coleta` (3867) | 🟢 |
