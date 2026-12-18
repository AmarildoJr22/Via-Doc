# Relatório de Confiança — Via Documentos Metro Edition

> Gerado pelo Revisor em 2026-11-28 · **atualizado após respostas de Junior (Q1–Q17, todas respondidas)** · nível `detalhado`.
> Revisão cruzada externa: **não realizada** (ferramentas `codex:*` indisponíveis).
> Marcadores contados nas **specs** (requirements/design/tasks/extras e artefatos globais), **excluindo** os arquivos de Q&A e o próprio relatório (`questions.md`, `gaps.md`, `confidence-report.md`).

---

## Resumo Geral

| Nível | Antes | Depois | Percentual (depois) |
|-------|:-----:|:------:|:-------------------:|
| 🟢 CONFIRMADO | 405 | **431** | 86,4% |
| 🟡 INFERIDO   | 47  | **51**  | 10,2% |
| 🔴 LACUNA     | 25  | **17**  | 3,4% |
| **Total**     | 477 | **499** | 100% |

**Confiança geral:** **91,5%** (antes 89,8%) — `(431 + 51×0,5) / 499`

---

## Por Spec

### Units (specs executáveis)

| Unit | 🟢 | 🟡 | 🔴 | Confiança | Δ |
|------|----|----|-----|-----------|---|
| `notas-fiscais` | 50 | 2 | 1 | 96,2% | ▲ |
| `coletas` | 57 | 2 | 1 | 96,7% | ▲▲ |
| `catalogo-produtos` | 38 | 2 | 2 | 92,9% | = |
| `scanner-codigos` | 52 | 8 | 1 | 91,8% | ▲ |
| `compartilhamento-whatsapp` | 41 | 7 | 2 | 89,0% | = |
| `configuracao-empresa` | 33 | 1 | 1 | 95,7% | ▲▲ |
| `historico` | 34 | 1 | 1 | 95,8% | ▲▲ |
| `pwa-offline` | 47 | 11 | 2 | 87,5% | ▼ (🟡 esperados) |
| **Subtotal units** | **352** | **34** | **11** | **92,9%** | |

### Globais (domínio, arquitetura, ADRs, matrizes, user stories)

| Conjunto | 🟢 | 🟡 | 🔴 | Confiança |
|----------|----|----|-----|-----------|
| `adrs/*` | 6 | 6 | 0 | 50,0% |
| `architecture.md` | 1 | 2 | 0 | 50,0% |
| `c4-*.md` | 3 | 0 | 0 | 100% |
| `domain.md` | 50 | 2 | 1 | 93,4% |
| `permissions.md` | 1 | 1 | 1 | 50,0% |
| `traceability/*` | 4 | 4 | 2 | 60,0% |
| `user-stories/*` | 0 | 0 | 2 | 0,0% |
| demais (flowcharts, inventory, dependencies, state-machines, erd, code-analysis, data-dictionary) | 14 | 2 | 0 | 87,5% |
| **Subtotal globais** | **79** | **17** | **6** | **85,8%** |

> Nos arquivos globais, 🟢/🟡 aparecem majoritariamente em linhas de legenda/meta; o número de marcadores é maior que o de afirmações materiais.

---

## Lacunas Pendentes 🔴 (após respostas)

| ID | Lacuna | Onde |
|----|--------|------|
| G-C2 | Sem testes automatizados | todas as units |
| G-C4 | Persistência/migração de estado sem unit dedicada | transversal |
| G-X1 | `ui-tema-metro` (design system) sem unit própria | transversal |

Resolvidas neste ciclo: **arredondamento (Q1), CNPJ (Q2), nota salva só em OK (Q3), rascunho (Q4), limite de 30 (Q5), quantidade/KG (Q6), fornecedor (Q7), layout `.txt` (Q8), exclusão do histórico (Q9), exportação/backup (Q10), busca/filtro + auditoria (Q11), ZXing offline (Q12), empresas configuráveis (Q14), multi-perfil (Q15), sincronização (Q16), fonte original (Q17)**. Proposta pendente de confirmação: **Q13** (política de cache/atualização, 🟡).

---

## Recomendações

- [ ] **G-C2** — criar a suíte de testes (DV/parse são os pontos mais sensíveis).
- [ ] **G-C4** — especificar a migração de estado (v10/v11→v12) numa unit dedicada.
- [ ] **G-X1** — documentar o design system Metro.
- [ ] **Q13** — confirmar a política de atualização de cache proposta (🟡).

---

## Histórico de Reclassificações

| De | Para | Afirmação | Origem |
|----|------|-----------|--------|
| 🔴 | 🟢 | Sem arredondamento: valores reais exibidos | Q1 |
| 🔴 | 🟢 | CNPJ do emitente apenas exibido (sem DV) | Q2 |
| 🟡 | 🟢 | Nota salva só em envio OK | Q3 |
| 🔴 | 🟢 | Rascunho de nota persiste até conclusão do envio | Q4 |
| 🟢(legado) | 🟢(novo) | Sem limite de coletas; exportar livre; "Excluir Base de Dados" | Q5 |
| 🔴 | 🟢 | Quantidade inteira por padrão; decimais (KG) se configurado | Q6 |
| 🟢 | 🟢 | Devolução exige fornecedor (bloqueia revisão) | Q7 |
| 🟢 | 🟢 | Validade fora do arquivo; exibida em histórico/relatório | Q8 |
| 🟢(legado) | 🟢(novo) | Histórico passa a permitir exclusão | Q9 |
| 🔴 | 🟢 | Exportação/backup do histórico completo | Q10 |
| 🔴 | 🟢 | Busca/filtro + trilha de auditoria (autor), de forma leve | Q11 |
| 🔴 | 🟢 | Libs offline (Boletos-desc-br, JsQR, DANFE); ESCANEAR+FOTO; pasta temporária | Q12 |
| 🔴 | 🟡 | Política de atualização de cache + aviso de nova versão | Q13 (proposta) |
| 🔴 | 🟢 | Empresas/filiais configuráveis | Q14 |
| 🔴 | 🟢 | Múltiplos perfis/operadores | Q15 |
| 🔴 | 🟢 | Sincronização só no futuro; foco em app offline funcional | Q16 |
| 🔴 | 🟢 | HTML primário existe e pode ser fornecido | Q17 |

**Verificações de código (spot-check):** debounce `noReadFrames>=4` (`index.html:2446-2448`), `slice(-30)` (`:3698`), base FEBRABAN `2022-05-29` (`:1825`), cache-first same-origin (`sw.js:10-24`), registro condicional do SW (`index.html:4169`) — todos ✅.

---

## Revisão Cruzada

- Engine externa consultada: **nenhuma** (`codex:*` indisponível nesta sessão)
- Apontamentos recebidos: 0 · Aceitos: 0 | Rejeitados: 0 | Pendentes: 0
