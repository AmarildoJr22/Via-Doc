# Dicionário de Dados — Via Documentos Metro Edition

> Gerado pelo **Archaeologist** em 2026-11-28. Persistência: `localStorage` (chave `viaDocumentos_v12`). Confiança: 🟢 CONFIRMADO.

## Entidade Raiz: `state` (objeto de estado global serializado)

| Campo | Tipo | Obrigatório | Padrão | Descrição |
|-------|------|-------------|--------|-----------|
| `versao` | number | Sim | `12` | Versão do schema de persistência (para migrações v10/v11 → v12). |
| `tema` | string | Sim | `'dark'` | Tema visual ativo (`dark` ou `light`). |
| `filial` | string | Não | `''` | Identificador/nome da filial do usuário logado. |
| `gerente` | string | Não | `''` | Nome do gerente responsável (campo livre). |
| `empresa` | string | Não | `''` | ID da empresa ativa (chave estrangeira para `EMPRESAS.id`: `'1'`, `'2'`, `'3'`). |
| `whatsapp` | string | Não | `''` | Número de telefone de destino para envio de notas/coletas (apenas dígitos). |
| `somAtivo` | boolean | Sim | `true` | Habilita/desabilita feedback sonoro (beep) do scanner. |
| `tela` | string | Sim | `'home'` | Tela ativa do SPA (`home`, `cadastro`, `notas`, `coleta`, `catalogo`, `historico`). |
| `notaStep` | number | Sim | `1` | Passo atual do wizard de Nota Fiscal (1: Chave, 2: Dados/Boletos, 3: Revisão/Envio). |
| `coletaStep` | number | Sim | `1` | Passo atual do wizard de Coleta. |
| `coletaTipoAtivo` | string \| null | Não | `null` | Tipo de coleta ativa (`inventario`, `devolucao`, `validade`). |
| `catalogo` | Array\<Produto\> | Sim | `[]` | Lista de produtos cadastrados. |
| `catalogoEhExemplo` | boolean | Sim | `true` | Flag que indica se o catálogo atual é o seed de exemplo (substituído na primeira importação real). |
| `coletas` | Objeto\<TipoColeta\> | Sim | `{inventario:null, devolucao:null, validade:null}` | Coletas em andamento (não salvas), indexadas por tipo. |
| `coletasSalvas` | Array\<Coleta\> | Sim | `[]` | Histórico de coletas finalizadas. |
| `notasSalvas` | Array\<NotaFiscal\> | Sim | `[]` | Histórico de notas fiscais salvas. |
| `notaAtual` | NotaFiscal \| null | Não | `null` | Nota fiscal em andamento no wizard. |
| `coletaFiltro` | string | Sim | `'todos'` | Filtro ativo na lista de itens da coleta. |
| `coletaOrdem` | string | Sim | `'coleta'` | Ordem de exibição dos itens (`coleta`, alfabética, quantidade). |
| `coletaBusca` | string | Sim | `''` | Termo de busca ativo nos itens da coleta. |
| `coletaSoma` | boolean | Sim | `false` | Se `true`, agrupa lançamentos do mesmo item somando quantidades. |
| `coletaCompacto` | boolean | Sim | `false` | Modo de exibição compacto da lista de coleta. |
| `catalogoBusca` | string | Sim | `''` | Termo de busca no catálogo. |
| `catalogoLimite` | number | Sim | `120` | Limite de itens renderizados por vez (paginação virtual simples). |
| `historicoAba` | string | Sim | `'coletas'` | Aba ativa no histórico (`coletas` ou `notas`). |
| `resultadoEnvio` | Objeto \| null | Não | `null` | Resultado do último envio (via WhatsApp/Share) para exibição de feedback. |

---

## Entidade: `Produto` (item do `catalogo`)

| Campo | Tipo | Obrigatório | Padrão | Descrição / Validação |
|-------|------|-------------|--------|------------------------|
| `codigo` | string | Sim | — | Código EAN de 13 dígitos. Validado por regex `/^\d{13}$/` na importação. |
| `descricao` | string | Sim | — | Descrição textual do produto (mínimo 1 caractere não vazio). |

## Entidade: `NotaFiscal` (`notaAtual` ou item de `notasSalvas`)

| Campo | Tipo | Obrigatório | Padrão | Descrição / Validação |
|-------|------|-------------|--------|------------------------|
| `chave` | string | Sim | `''` | Chave de acesso NFe de 44 dígitos (validada por módulo 11 em `validarChaveNFe`). |
| `fornecedor` | string | Sim | `''` | Nome do fornecedor (preenchimento obrigatório para revisão). |
| `valorTotal` | string | Sim | `''` | Valor total da nota (string numérica, formatada por `fmtMoeda` na exibição). |
| `boletos` | Array\<Boleto\> | Sim | `[]` | Boletos associados à nota. |
| `observacao` | string | Não | `''` | Texto livre de observação. |

## Entidade: `Boleto` (item de `boletos`)

| Campo | Tipo | Obrigatório | Padrão | Descrição / Validação |
|-------|------|-------------|--------|------------------------|
| `linha` | string | Sim | `''` | Linha digitável do boleto (apenas dígitos, validada em `validarCodigoBarrasBoleto`). |
| `valor` | string | Não | `''` | Valor do boleto. |
| `vencimento` | string | Não | `''` | Data de vencimento (ISO `YYYY-MM-DD`; derivável do fator de vencimento via `fatorParaData`). |

## Entidade: `Coleta` (item de `coletas` em andamento ou `coletasSalvas`)

| Campo | Tipo | Obrigatório | Padrão | Descrição |
|-------|------|-------------|--------|-----------|
| `tipo` | string | Sim | — | Um de: `'inventario'`, `'devolucao'`, `'validade'`. |
| `fornecedor` | string | Não | `''` | Fornecedor associado (obrigatório em devoluções). |
| `itens` | Array\<ItemColeta\> | Sim | `[]` | Itens coletados com lançamentos. |
| `observacao` | string | Não | `''` | Texto livre. |
| `iniciadaEm` | string (ISO) | Sim | `new Date().toISOString()` | Timestamp de início da coleta. |

## Entidade: `ItemColeta` (item de `itens`)

| Campo | Tipo | Obrigatório | Padrão | Descrição |
|-------|------|-------------|--------|-----------|
| `codigo` | string | Sim | — | EAN-13 do produto (chave de ligação com `catalogo`). |
| `lancamentos` | Array\<number \| string\> | Sim | `[]` | Quantidades lançadas. Em coletas de `validade`, cada lançamento pode carregar data (string ISO). |

## Constantes de Domínio

| Constante | Valor | Descrição |
|-----------|-------|-----------|
| `STORAGE_KEY` | `'viaDocumentos_v12'` | Chave raiz do localStorage. |
| `EMPRESAS` | `[{id:'1', nome:'Empresa 1 — Matriz + 17 filiais'}, {id:'2', nome:'Empresa 2 — Matriz + 2 filiais'}, {id:'3', nome:'Empresa 3 — Matriz'}]` | Cadastro fixo de empresas (hardcoded). |
| `TIPOS_ITEM` | `inventario` (cobalt), `devolucao` (mango), `validade` (magenta) | Tipos de coleta com ícone, nome, descrição e cor do tema Metro. |
| `TIPOS_LIST` | `['inventario','devolucao','validade']` | Lista ordenada dos tipos de coleta. |
| Base do fator de vencimento | `2022-05-29` | Data base FEBRABAN pós-reset, usada por `fatorParaData` para calcular vencimento de boletos. |

## Relacionamentos

- `state.empresa` → `EMPRESAS.id` (seleção fixa).
- `ItemColeta.codigo` → `Produto.codigo` (referência por chave natural EAN-13).
- `NotaFiscal.boletos[]` → embutido (composição 1:N no mesmo objeto).
- `Coleta.itens[].lancamentos[]` → embutido (composição 1:N no mesmo objeto).

## Notas de Migração

`carregarEstado()` tenta, em ordem: `viaDocumentos_v12` → `viaDocumentos_v11` → `viaDocumentos_v10`. Os campos do estado salvo são mesclados sobre `estadoDefault()` com validação de tipo campo a campo (arrays só substituem arrays; booleans/strings/numbers coagidos; objetos aninhados aceitos se forem objetos). Campos ausentes herdam o default.
