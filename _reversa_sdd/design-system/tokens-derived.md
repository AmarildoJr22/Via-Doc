---
schemaVersion: 1
generatedAt: 2026-12-13T20:41:00-03:00
reversa:
  version: "desconhecida"
kind: tokens_derived
producedBy: screen-translator
source: "HTML/teste-E-controle-validade.html (CSS :root e [data-theme])"
---

# Tokens derivados (Metro)

> `_reversa_sdd/design-system/tokens.md` não existe (EC-17). Este arquivo é append-only e registra os tokens extraídos do CSS do legado. O codificador deve referenciá-los por nome, nunca por literal solto.

## Cores

| Token | Dark | Light | Uso |
|---|---|---|---|
| `metro.accent` | `#1BA1E2` | `#1BA1E2` | Ação primária, links, foco |
| `metro.bg` | `#000000` | `#FFFFFF` | Fundo da tela |
| `metro.surface` | `#111111` | `#F2F2F2` | Card primário |
| `metro.surface-2` | `#1A1A1A` | `#E6E6E6` | Card secundário |
| `metro.surface-3` | `#222222` | `#D9D9D9` | Card terciário / chips |
| `metro.border` | `#2A2A2A` | `#CCCCCC` | Borda padrão |
| `metro.border-strong` | `#3A3A3A` | `#B0B0B0` | Borda de ênfase |
| `metro.text` | `#FFFFFF` | `#000000` | Texto primário |
| `metro.text-2` | `#B0B0B0` | `#555555` | Texto secundário |
| `metro.text-3` | `#888888` | `#707070` | Texto terciário |
| `metro.cobalt` | `#0050EF` | `#0050EF` | Inventário |
| `metro.mango` | `#F09609` | `#F09609` | Devolução / aviso |
| `metro.magenta` | `#D80073` | `#D80073` | Validade |
| `metro.emerald` | `#00A300` | `#00A300` | Sucesso |
| `metro.crimson` | `#E51400` | `#E51400` | Erro / vencido |
| `metro.violet` | `#AA00FF` | `#AA00FF` | Categoria |
| `metro.lime` | `#A4C400` | `#A4C400` | Categoria |
| `metro.zap` | `#25D366` | `#25D366` | WhatsApp |
| `metro.creme` | `#F5EDDC` | `#F5EDDC` | Papel / recibo |
| `metro.creme-2` | `#E7DCC4` | `#E7DCC4` | Papel secundário |
| `metro.tinta` | `#2A2418` | `#2A2418` | Texto sobre papel |

## Tipografia

| Token | Valor | Uso |
|---|---|---|
| `metro.font` | `"Segoe UI","Segoe WP",system-ui,-apple-system,Roboto,"Helvetica Neue",Arial,sans-serif` | Texto geral |
| `metro.mono` | `"Consolas","Courier New",ui-monospace,monospace` | Códigos, valores numéricos |

## Scrollbars

| Token | Dark | Light |
|---|---|---|
| `metro.scroll-track` | `#0D0D0D` | `#F0F0F0` |
| `metro.scroll-thumb` | `#333333` | `#C0C0C0` |
| `metro.scroll-thumb-hover` | `#555555` | `#A0A0A0` |

## Notas

- Espaçamentos e raios não são declarados como custom properties no legado; usar a escala já existente no CSS (classes utilitárias `mb-*`, `gap-*`, `mt-*`).
- A paleta é a mesma nos dois temas, exceto fundos/superfícies/bordas/texto e scrollbars.
