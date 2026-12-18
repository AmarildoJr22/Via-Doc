# Coletas

## Visão Geral

Módulo que registra sessões de coleta de produtos em três tipos — **inventário**, **devolução** e **validade** — com itens lidos por scanner/digitação, múltiplos lançamentos por item, filtros/ordenação, revisão e envio por WhatsApp/arquivo. 🟢

## Responsabilidades

- Criar e gerenciar uma coleta em andamento por tipo. 🟢
- Adicionar itens por EAN-13, com descrição vinda do catálogo. 🟢
- Registrar múltiplos lançamentos por item (quantidade/data). 🟢
- Filtrar, ordenar, somar e exibir compacto/expandido. 🟢
- Revisar, gerar arquivo `.txt`, salvar no histórico e enviar. 🟢
- Persistir coletas em andamento ao sair da página. 🟢

## Regras de Negócio

- Três tipos fixos: `inventario` (cobalt), `devolucao` (mango), `validade` (magenta). 🟢
- Uma coleta ativa por tipo (`state.coletas[tipo]`). 🟢
- Scanner normaliza EAN para 13 dígitos (zeros à esquerda; >13 → 13 últimos); item existente recebe +1 lançamento. 🟢
- `somaItem` soma lançamentos numéricos; `unidadesCol` totaliza a coleta. 🟢
- **Sem limite** de coletas salvas; a base é preservada até exclusão explícita pelo usuário. 🟢 *(revisão Q5 — substitui o limite legado de 30)*
- Exportação livre — quantas vezes for necessário. 🟢 *(revisão Q5)*
- Quantidade: **inteiro por padrão**; decimais (peso — ex. "Estoque KG") apenas quando configurado pelo usuário e informado. 🟢 *(revisão Q6)*
- Arquivo `.txt`: `EAN13;qtd` (CRLF). A **validade não vai no arquivo**; é exibida no histórico/relatório e pode constar em mensagens de acompanhamento. 🟢 *(revisão Q8)*
- Nome do arquivo: `Inventario|Validade|Coleta-AAAAMMDD-HHMMSSmmm.txt`. 🟢
- Salvar/enviar gera protocolo `VD-*`, baixa arquivo e limpa a coleta ativa. 🟢
- Devolução **exige fornecedor**: sem ele, a revisão é bloqueada. 🟢 *(revisão Q7)*
- Coletas com itens são salvas no `beforeunload`. 🟢

## Requisitos Funcionais

| ID | Requisito | Prioridade | Critério de Aceite |
|----|-----------|-----------|-------------------|
| RF-01 | Escolher um dos 3 tipos de coleta | Must | Menu com 3 tiles; seleção cria coleta |
| RF-02 | Adicionar item por EAN-13 (scanner/foto/digitação) | Must | Item aparece na lista com descrição do catálogo |
| RF-03 | Registrar múltiplos lançamentos por item | Must | `lancamentos[]` cresce; soma reflete |
| RF-04 | Editar/remover lançamentos | Should | Edição/remoção atualiza lista e totais |
| RF-05 | Filtrar por tipo e ordenar (coleta/alfabética/qtd) | Should | Lista respeita filtro/ordem |
| RF-06 | Modo soma e modo compacto | Should | Toggle altera exibição |
| RF-07 | Registrar validade por item (tipo validade) | Should | Data salva e exibida |
| RF-08 | Revisar coleta (contagens) | Must | Tela de revisão com produtos/unidades |
| RF-09 | Gerar `.txt` e baixar | Must | Arquivo com formato `EAN;qtd[;validade]` |
| RF-10 | Salvar/enviar coleta (protocolo) | Must | Coleta vai para histórico; ativa é limpa |
| RF-11 | Pausar coleta | Should | Estado salvo; retomável |
| RF-12 | Sugerir fornecedor (devolução) | Could | Sugestão a partir do histórico |
| RF-13 | Exigir fornecedor na devolução | Must | Revisão bloqueada enquanto fornecedor vazio *(Q7)* |
| RF-14 | Exportar coletas a qualquer momento (sem limite) | Must | Botão de exportação sempre disponível *(Q5)* |
| RF-15 | Excluir Base de Dados (com confirmação) | Should | Dados apagados só após confirmação explícita *(Q5)* |
| RF-16 | Quantidades decimais quando configurado (peso/KG) | Should | Modo KG habilita decimais e informa o usuário *(Q6)* |

## Requisitos Não Funcionais

| Tipo | Requisito inferido | Evidência no código | Confiança |
|------|--------------------|---------------------|-----------|
| Performance | Render limitado por lista inline (`renderListaColetaInline`) | `HTML/index.html:4032` | 🟢 |
| Disponibilidade | Persistência no `beforeunload` evita perda | `HTML/index.html:4154` | 🟢 |
| Integridade | Sem limite de registros; base preservada até exclusão do usuário | `HTML/index.html:3698` (legado impunha limite de 30) | 🟢 |

## Critérios de Aceitação

```gherkin
Dado que estou no menu de coletas
Quando escolho o tipo Inventário
Então uma coleta vazia é criada e o passo de itens é exibido

Dado que estou coletando
Quando leio um EAN já existente na coleta
Então um novo lançamento de 1 unidade é adicionado ao item

Dado que leio um EAN inexistente no catálogo
Quando adiciono o item
Então o item é criado com descrição vazia e 1 lançamento

Dado que a coleta tem itens
Quando salvo
Então um arquivo .txt é baixado, a coleta entra no histórico com protocolo e a ativa é limpa

Dado que a base já tem coletas salvas
Quando salvo outra coleta
Então ela é adicionada sem descartar as anteriores (sem limite)
E a base só é apagada se eu usar "Excluir Base de Dados"

Dado que fecho o navegador com coleta em andamento
Quando reabro
Então a coleta é retomada
```

## Prioridade (MoSCoW)

| Requisito | MoSCoW | Justificativa |
|-----------|--------|---------------|
| Adicionar itens/lançamentos | Must | Núcleo do fluxo |
| Gerar arquivo e salvar | Must | Entregável da operação |
| Filtrar/ordenar/soma | Should | Importante com alternativa manual |
| Validade por item | Should | Específico do tipo validade |
| Sugerir fornecedor | Could | Conveniência |
| Exigir fornecedor (devolução) | Must | Regra de negócio confirmada (Q7) |
| Exportar sem limite + excluir base | Must/Should | Substitui o limite de 30 (Q5) |
| Decimais configuráveis (KG) | Should | Suporta pesagem (Q6) |

## Rastreabilidade de Código

| Arquivo | Função / Classe | Cobertura |
|---------|-----------------|-----------|
| `HTML/index.html` | `TIPOS_ITEM` (1493), `novaColeta` (1572), `colecaoAtiva` (1575) | 🟢 |
| `HTML/index.html` | `somaItem` (1990), `linhasCol` (1993), `unidadesCol` (1996), `conteudoArquivoCol` (1999) | 🟢 |
| `HTML/index.html` | `msgDevolucao` (2011), `msgValidade` (2038), `nomeArquivoColeta` (1721) | 🟢 |
| `HTML/index.html` | `adicionarProdutoPeloScanner` (2513), `filtrarItens` (3145), `ordenarItens` (3156) | 🟢 |
| `HTML/index.html` | `renderColetaMenu` (2988), `renderColetaItens` (3050), `renderColetaRevisar` (3165), `renderColetaEnviado` (3255) | 🟢 |
| `HTML/index.html` | `ACOES['abrir-coleta']` (3619) … `ACOES['set-filtro']` (3758) | 🟢 |
