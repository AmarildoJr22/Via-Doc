---
schemaVersion: 1
generatedAt: 2026-12-13T20:30:00-03:00
reversa:
  version: "desconhecida"
kind: discard_log
producedBy: curator
hash: "sha256:bb3af19353eceeac14feba087f5c8c467a488665d7a82a51d5411dbcc3b0d690"
---

# Discard Log

> Registro completo do que foi descartado da migração e por quê. Cada item tem rastreabilidade para a origem no legado.

## Itens descartados

### BR-DESCARTAR-001
- **Origem**: `_reversa_sdd/domain.md` § 3.3 (CO-8); `_reversa_sdd/coletas/design.md` § Fluxos Alternativos
- **Descrição**: Limite de armazenamento de 30 coletas salvas, descartando as mais antigas (`slice(-30)`).
- **Justificativa**: substituído pela decisão Q5 do usuário: sem limite; a base é preservada até exclusão explícita ("Excluir Base de Dados" com confirmação).
- **Vinculado a paradigma**: não
- **Reposição no sistema novo**: base ilimitada + exportação livre + exclusão explícita (BR-MIGRAR-012).
- **Risco de descartar**: baixo — o crescimento do `localStorage` deve ser monitorado; o backup/exportação cobre a retenção.

### BR-DESCARTAR-002
- **Origem**: `_reversa_sdd/architecture.md` § 5; `_reversa_sdd/scanner-codigos/design.md` § Dependências
- **Descrição**: Carregamento do ZXing-WASM via CDN (`cdn.jsdelivr.net`/`unpkg.com`), não cacheado, para leitura por foto.
- **Justificativa**: Q12 exige leitura offline com bibliotecas empacotadas localmente (Boletos-desc-br, JsQR, DANFE); o uso offline é requisito do app em loja.
- **Vinculado a paradigma**: não
- **Reposição no sistema novo**: bibliotecas em `HTML/vendor/` servidas localmente (BR-MIGRAR-036).
- **Risco de descartar**: médio — é preciso garantir que todas as libs necessárias estejam vendorizadas e que a pasta `vendor` entre nos assets do APK.

### BR-DESCARTAR-003
- **Origem**: `_reversa_sdd/historico/requirements.md` § Visão Geral
- **Descrição**: Histórico somente-leitura (sem exclusão nem exportação).
- **Justificativa**: Q9/Q10 pedem exclusão de registros e exportação/backup do histórico completo.
- **Vinculado a paradigma**: não
- **Reposição no sistema novo**: histórico editável com confirmação + exportação (BR-MIGRAR-030).
- **Risco de descartar**: baixo — exclusão ganha confirmação explícita.

### BR-DESCARTAR-004
- **Origem**: `_reversa_sdd/domain.md` § 3.6 (CD-2); `_reversa_sdd/configuracao-empresa/design.md` § Decisões
- **Descrição**: Lista fixa de 3 empresas/filiais embutida no código (`EMPRESAS`).
- **Justificativa**: Q14 exige empresas/filiais configuráveis fora do código.
- **Vinculado a paradigma**: não
- **Reposição no sistema novo**: lista no `state`, cadastrável na tela de configuração (BR-MIGRAR-028).
- **Risco de descartar**: baixo — precisa migrar a lista fixa atual como seed.

### BR-DESCARTAR-005
- **Origem**: `_reversa_sdd/permissions.md` § Papel implícito
- **Descrição**: Pressuposto de um único operador por aparelho, sem perfis.
- **Justificativa**: Q15 exige múltiplos perfis/operadores.
- **Vinculado a paradigma**: não
- **Reposição no sistema novo**: perfis no `state`, com perfil ativo (BR-MIGRAR-029).
- **Risco de descartar**: médio — a separação de dados por perfil precisa ser definida na codificação (chaves de storage por perfil ou campo `perfilId` nos registros).

### BR-DESCARTAR-006
- **Origem**: `_reversa_sdd/historico/requirements.md` § Regras (Q16)
- **Descrição**: Sincronização entre aparelhos/filiais no escopo atual.
- **Justificativa**: Q16 define explicitamente "inicialmente não"; sincronização com dashboard é evolução futura.
- **Vinculado a paradigma**: não
- **Reposição no sistema novo**: nenhuma nesta versão; preparar dados com `autor` e `data` (BR-MIGRAR-031) para facilitar o futuro.
- **Risco de descartar**: baixo.

## Itens descartados por mudança de paradigma (subseção dedicada)

> Lista apenas dos itens cujo `Vinculado a paradigma = sim`. Auditoria explícita para o agente de codificação.

| ID | Origem | Paradigma legado | Substituto no paradigma alvo |
|---|---|---|---|
| (nenhum) | — | — | — |

## Notas

Nenhum item foi descartado por mudança de paradigma: a stack alvo é da mesma família do legado (ver `paradigm_decision.md`). Todos os descartes vêm de decisões do usuário (Q5, Q9, Q10, Q12, Q14, Q15, Q16).
