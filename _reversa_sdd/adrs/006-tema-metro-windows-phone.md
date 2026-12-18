# ADR 006 — Design system visual "Metro / Windows Phone 8"

- **Status:** Aceito (retroativo)
- **Data:** 2026-11-28 (reconstruído)
- **Confiança:** 🟢 CONFIRMADO · 🟡 INFERIDO (motivação)

## Contexto

O app é usado em celular, por operadores de loja, em ambientes de iluminação variável. A interface precisa ser legível, rápida e visualmente distinta de apps "genéricos".

## Decisão

Adotar o vocabulário visual Metro/Windows Phone 8: flat, sem sombras nem gradientes, cantos retos, tipografia forte, **tiles coloridos sólidos** e pivots horizontais, com paleta de accent do Windows (cobalt, emerald, mango, violet, magenta, crimson, lime) e temas **dark** (padrão) e **light**.

## Alternativas consideradas

| Alternativa | Prós | Contras |
|-------------|------|---------|
| Material Design | Familiar, componentes prontos | Genérico; exige biblioteca |
| iOS Human Interface | Familiar no iOS | Fora do contexto Android da operação |
| Metro (escolhido) | Identidade forte, alto contraste, zero dependências | Menos "moderno"; precisa implementação manual |

## Consequências

**Positivas:** identidade visual marcante; alto contraste favorece leitura; sem dependência de UI kit; CSS enxuto com custom properties.
**Negativas:** exige disciplina manual de consistência; sem componentes prontos (modais, drawers, toasts feitos à mão); acessibilidade depende de `:focus-visible` e contraste — parcialmente coberta.
**Dívida:** formalizar tokens num `DESIGN.md`; auditar contraste/acessibilidade dos tiles coloridos.
