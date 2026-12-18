# Histórico — Design Técnico

## Interface

| Símbolo | Assinatura | Retorno | Observação |
|---------|-----------|---------|------------|
| `renderHistorico` | `()` | `string (HTML)` | Abas + listas |
| `tipoInfo` | `(t: string)` | `TIPOS_ITEM[t]` | Nome/ícone/cor do tipo |
| `ACOES['abrir-historico']` | `()` | `void` | `state.tela='historico'` |
| `ACOES['tab-historico']` | `(el)` | `void` | Troca aba |
| `ACOES['copiar-chave-hist']` | `(el)` | `void` | Copia chave da nota |

## Fluxo Principal

1. `ACOES['abrir-historico']` (3882) → `state.tela='historico'`.
2. `renderHistorico` (3326): abas Coletas/Notas com contadores; lista reversa limitada a 30.
3. Coletas: card com `tipoInfo(c.tipo).nome`, fornecedor, `fmtDataHora(c.data)`, produtos/unidades/linhas, `arquivoNome`.
4. Notas: card com número/série, fornecedor, `fmtDataHora`, `fmtMoeda(valor)`, parcelas, chave + botão copiar.
5. `tab-historico` (3883) persiste `historicoAba`; `copiar-chave-hist` (3884) copia.

## Fluxos Alternativos

- **Sem registros:** "Nenhuma coleta salva." / "Nenhuma nota enviada." (3335, 3343).
- **Mais de 30 por aba:** exibe apenas os 30 mais recentes.

## Dependências

- **Persistência** — `coletasSalvas`, `notasSalvas`.
- **Domínio/Formatação** — `tipoInfo`, `fmtDataHora`, `fmtMoeda`.
- **Clipboard** — `copiarTexto`.

## Decisões de Design Identificadas

| Decisão | Evidência no código | Confiança |
|---------|---------------------|-----------|
| Histórico passa a permitir exclusão e exportação (Q9/Q10) | 3326-3353 (legado era somente-leitura) | 🟢 |
| Limite de exibição 30 por aba | 3336, 3344 | 🟢 |
| Snapshot completo dos itens na coleta salva | 3697 | 🟢 |
| Nota salva com campos derivados da chave | 3580-3606 | 🟢 |

## Estado Interno

`state.coletasSalvas[]`, `state.notasSalvas[]`, `state.historicoAba`.

## Observabilidade

- Sem logs; ações refletem direto na lista.

## Riscos e Lacunas

- ✅ Exportação/backup do histórico completo passa a existir (revisão Q10).
- ✅ Exclusão de registros passa a ser permitida (revisão Q9).
- 🟡 Sem trilha de auditoria (quem/quando além de `data`) — resolvido na revisão Q11: guardar **autor** (operador) no registro, de forma leve.

## Design da busca/auditoria (revisão Q11)

Para respeitar a restrição de pegada (Q11):

- **Autor:** adicionar apenas um campo curto `autor` (nome/ID do operador ativo) ao registro salvo — custo desprezível de armazenamento.
- **Busca/filtro:** operar em memória sobre `coletasSalvas`/`notasSalvas` já carregados (que a tela já percorre); sem índice persistido nem estrutura extra.
- **Sem novos assets/dependências** — a busca reaproveita o padrão de `input` + re-render do catálogo (`renderCatalogo`). Assim não há aumento relevante de tamanho do app nem de memória.
