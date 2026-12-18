---
schemaVersion: 1
generatedAt: 2026-12-13T20:41:00-03:00
reversa:
  version: "desconhecida"
kind: screen_deviation_log
producedBy: screen-translator
mode: append-only
hash: "sha256:5a4ffc2ce1b46c3638d135e9678588ee5fcf6513bf77a4c20333385d0b3ee7e8"
---

# Screen Deviation Log

> Registro de toda divergência entre o legado e a spec gerada em `target_screens.md`. Append-only. Deviations pendentes bloqueiam o handoff ao Inspector.
> Deviations aprovadas são propagadas para `parity_specs.md § Exceções` quando o Inspector rodar.

## Convenções

- **ID**: `DEV-NNN` (sequencial, três dígitos).
- **Tipo**: `tecnica` · `modernizacao` · `plataforma` · `correcao`.
- **Aprovação**: `pendente` | `aprovado` | `rejeitado`.
- Deviation `aprovado` → também listada em `parity_specs.md § Exceções`.
- Deviation `pendente` → bloqueia handoff ao Inspector.
- Deviation `rejeitado` → arquivada com nota explícita; agente regenera a tela em modo conformante.

## Resumo

- **Total**: 4
- **Pendentes**: 0
- **Aprovadas**: 4
- **Rejeitadas**: 0

## Entradas

### DEV-001

| Campo | Valor |
|---|---|
| Tela afetada | todas |
| Tipo | `tecnica` |
| Descrição | `_reversa_sdd/design-system/tokens.md` não existe; tokens Metro foram extraídos do CSS para `tokens-derived.md`. |
| Motivo | EC-17: design system não documentado no pacote legado. |
| Origem no legado | `HTML/teste-E-controle-validade.html` (CSS `:root` / `[data-theme]`) |
| Implicação para parity tests | Comparação por tokens nominais; não por valores literais soltos. |
| Aprovação | `aprovado` |
| Aprovado por | Junior |
| Aprovado em | 2026-12-13T20:44:05-03:00 |
| Propaga para `parity_specs.md § Exceções` | sim |

### DEV-002

| Campo | Valor |
|---|---|
| Tela afetada | todas |
| Tipo | `tecnica` |
| Descrição | `_reversa_sdd/ui/inventory.md` e screenshots do legado ausentes; inventário construído do código (`_reversa_sdd/screens/inventory.json`, 21 telas). |
| Motivo | EC-18: agente `reversa-visor` não rodou no pacote. |
| Origem no legado | funções `render*` do `teste-E-controle-validade.html` |
| Implicação para parity tests | Sem baseline de inventário oficial; validar a lista de 21 telas no aparelho. |
| Aprovação | `aprovado` |
| Aprovado por | Junior |
| Aprovado em | 2026-12-13T20:44:05-03:00 |
| Propaga para `parity_specs.md § Exceções` | sim |

### DEV-003

| Campo | Valor |
|---|---|
| Tela afetada | todas |
| Tipo | `plataforma` |
| Descrição | Modo literal adotado sem screenshots do legado (RF-13), com aceite explícito do usuário. |
| Motivo | O pacote não traz imagens; o app roda no emulador/celular e pode ser capturado manualmente. |
| Origem no legado | `HTML/teste-E-controle-validade.html` |
| Implicação para parity tests | Baseline inicial por contrato estrutural + conteúdo textual; golden capturado manualmente no emulador. |
| Aprovação | `aprovado` |
| Aprovado por | Junior |
| Aprovado em | 2026-12-13T20:39:56-03:00 |
| Propaga para `parity_specs.md § Exceções` | sim |

### DEV-004

| Campo | Valor |
|---|---|
| Tela afetada | todas |
| Tipo | `tecnica` |
| Descrição | Par origem→alvo (`html-legacy` → `web-pwa`) não consta na tabela v1; usado o adapter aproximado `html_legacy__spa` em modo literal (mesma plataforma de renderização). |
| Motivo | A tabela cobre `html-legacy-jquery → web-spa` (modernizado); aqui o alvo é a mesma plataforma, então literal é viável. |
| Origem no legado | `HTML/teste-E-controle-validade.html` |
| Implicação para parity tests | Comparação pixel-equivalente possível no mesmo WebView. |
| Aprovação | `aprovado` |
| Aprovado por | Junior |
| Aprovado em | 2026-12-13T20:44:05-03:00 |
| Propaga para `parity_specs.md § Exceções` | sim |

## Telas com mais de uma deviation

| Tela | IDs |
|---|---|
| todas | DEV-001, DEV-002, DEV-003, DEV-004 |

## Notas

O par é essencialmente "mesma plataforma", o que torna a paridade visual viável; a maior lacuna é a ausência de um baseline visual capturado. As deviations pendentes precisam de aprovação humana antes do Inspector.
