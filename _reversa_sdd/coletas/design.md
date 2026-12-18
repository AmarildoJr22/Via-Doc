# Coletas — Design Técnico

## Interface

| Símbolo | Assinatura | Retorno | Observação |
|---------|-----------|---------|------------|
| `novaColeta` | `(tipo: string)` | `Coleta` | `{tipo, fornecedor:'', itens:[], observacao:'', iniciadaEm}` |
| `colecaoAtiva` | `()` | `Coleta\|null` | Usa `state.coletaTipoAtivo` |
| `adicionarProdutoPeloScanner` | `(codigo: string)` | `boolean` | Normaliza EAN, cria/incrementa item |
| `somaItem` | `(item: ItemColeta)` | `number` | Soma lançamentos |
| `linhasCol` | `(c: Coleta)` | `number` | Total de lançamentos |
| `unidadesCol` | `(c: Coleta)` | `number` | Total de unidades |
| `conteudoArquivoCol` | `(c: Coleta)` | `string` | Linhas `EAN;qtd` CRLF (validade fora do arquivo — Q8) |
| `nomeArquivoColeta` | `(tipo: string)` | `string` | Prefixo + timestamp |
| `filtrarItens` | `(itens)` | `ItemColeta[]` | Filtro por tipo/texto |
| `ordenarItens` | `(itens)` | `ItemColeta[]` | Ordem coleta/alfabética/qtd |
| `msgDevolucao` / `msgValidade` | `(c, dados?)` | `string` | Mensagens formatadas |

## Fluxo Principal

1. `ACOES['abrir-coleta']` (3619) abre o menu; `abrir-coleta-tipo` (3626) cria a coleta via `novaColeta`.
2. `renderColetaWork` (3021) desenha o passo 1 (`renderStepperColeta`, 3040).
3. Entrada de itens: scanner/foto/digitação → `adicionarProdutoPeloScanner` (2513) ou `add-item` (3642).
4. `renderColetaItens` (3050) + `itemRowHTML` (3132) listam; `filtrarItens`/`ordenarItens` aplicam filtro/ordem.
5. `coleta-revisar` (3634) valida e vai ao passo 2 (`renderColetaRevisar`, 3165).
6. `salvar-coleta` (3692) / `coleta-salvar-final` (3733) / `coleta-enviar` (3716) geram arquivo, protocolo e histórico.
7. `renderColetaEnviado` (3255) mostra resultado.

## Fluxos Alternativos

- **Sem coleta ativa:** `colecaoAtiva()` → `null`; ações retornam sem efeito.
- **Item fora do catálogo:** criado com `descricao:''`; usuário pode abrir drawer e editar (3792).
- **Pausar:** `pausar-coleta` (3702) salva e volta ao menu.
- **Share cancelado:** não move para histórico (3722).
- **Mais de 30 coletas:** `slice(-30)` descarta as antigas (3698).

## Dependências

- **Catálogo** — descrição do EAN.
- **Scanner** — captura do código.
- **Envio** — `compartilharComAnexo`, `baixarArquivo`.
- **Persistência** — `salvarEstado`/`salvarImediato`.

## Decisões de Design Identificadas

| Decisão | Evidência no código | Confiança |
|---------|---------------------|-----------|
| Um objeto de coleta por tipo em `state.coletas` | 1557 | 🟢 |
| Lançamentos como array de quantidades (permite repetição) | 2524 | 🟢 |
| Sem limite de coletas; base preservada até exclusão explícita | 3698 (legado: limite de 30 — **a remover na reimplementação**, Q5) | 🟢 |
| Arquivo `.txt` como integração com planilhas | 1999 | 🟢 |
| Protocolo local `VD-*` (timestamp36 + aleatório) | 1716 | 🟢 |

## Estado Interno

`state.coletas{tipo}`, `state.coletaTipoAtivo`, `state.coletaStep`, `state.coletaFiltro`, `state.coletaOrdem`, `state.coletaBusca`, `state.coletaSoma`, `state.coletaCompacto`, `state.coletasSalvas`, `state.resultadoEnvio`.

## Observabilidade

- `toast()` para sucesso/erro; `audioBeep('bip'|'sucesso')`.
- Sem logs remotos.

## Riscos e Lacunas

- ✅ Limite de 30 coletas **removido** por decisão de produto (Q5): base ilimitada e preservada até o usuário usar "Excluir Base de Dados".
- 🟡 Sem validação de quantidade no modo inteiro; no modo KG (peso) os decimais dependem de configuração (Q6).
- 🟡 `beforeunload` não cobre fechamento abrupto do app.
