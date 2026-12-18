# Histórico — Perguntas em Aberto

| # | Pergunta | Impacto | Origem |
|---|----------|---------|--------|
| Q-01 | O histórico deve permitir exclusão de registros? Hoje é somente leitura. | Conformidade/GDPR e correção | `HTML/index.html:3326-3353` |
| Q-02 | Deve haver exportação/backup completo do histórico antes do descarte (>30)? | Perda de dados | `HTML/index.html:3336,3344` |
| Q-03 | Deve haver busca/filtro por data, tipo ou fornecedor? | Usabilidade em volume | `HTML/index.html:3326` |
| Q-04 | É necessário trilha de auditoria (autor da alteração)? Hoje só há `data`. | Rastreabilidade | `HTML/index.html:3697` |
| Q-05 | Os registros devem ser sincronizados entre aparelhos/filiais? | Consolidação | `HTML/index.html:1487` |

---

## Respostas (Revisor, 2026-11-28)

| # | Resposta | Reclassificação |
|---|----------|-----------------|
| Q-01 | Permitir **excluir** registros | 🔴 → 🟢 |
| Q-02 | **Exportação/backup** do histórico completo | 🔴 → 🟢 |
| Q-03 | **Sim** — busca/filtro por data/tipo/fornecedor | 🔴 → 🟢 (com restrição de tamanho/memória) |
| Q-04 | **Sim** — trilha de auditoria com **autor** (leve) | 🔴 → 🟢 |
| Q-05 | **Não** por ora (sincronização futura) | 🔴 → 🟢 |
