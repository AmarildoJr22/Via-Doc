---
schemaVersion: 1
generatedAt: 2026-12-13T20:39:56-03:00
reversa:
  version: "desconhecida"
kind: screen_modernization_decision
producedBy: screen-translator
decidedBy: Junior
decidedAt: 2026-12-13T20:39:56-03:00
mode: literal
sourcePlatform: html-legacy
targetPlatform: web-pwa
hash: "sha256:eab68b9835212c161f4279dece3e41c9b3b0a8639a6aeebc044b578e0709ddf0"
---

# Decisão de Modernização de Telas

> Decisão consciente sobre como traduzir as telas do sistema legado: paridade observável byte-a-byte, redesign idiomático para a plataforma alvo, ou combinação tela-a-tela.
> Este artefato é leitura obrigatória do próprio Screen Translator (para gerar `target_screens.md`), do Inspector (para construir parity tests adequados ao modo) e do agente de codificação.

## Contexto

- **Plataforma origem detectada**: `html-legacy` (HTML/CSS/JS single-file, tema Metro)
- **Confiança**: 🟢 CONFIRMADO
- **Plataforma alvo**: `web-pwa` (mesma renderização em WebView Android)
- **Telas inventariadas**: 21
- **Origem do inventário**: `_reversa_sdd/screens/inventory.json` (criado nesta execução); `_reversa_sdd/ui/inventory.md` ausente (EC-18)
- **Adapter aplicado**: `html_legacy__spa` (par aproximado; ver `references/adapter-pairs.md`)

## Modos avaliados

### Modo: literal
- **Definição**: paridade observável pixel-equivalente entre legado e novo, preservando hierarquia, textos e interações.
- **Trade-offs**:
  - Custo de implementação: baixo
  - Fidelidade visual: alta
  - Viabilidade de parity tests construtivos: parcial (sem screenshots do legado no pacote; viável capturar golden do emulador)
  - Aceitação esperada do usuário final: alta
  - Débito técnico futuro: baixo
- **Recomendado**: sim
- **Justificativa**: a UI atual já foi aprovada pelo usuário e a plataforma alvo é a mesma; modernizar seria redesenho sem ganho.

### Modo: modernizado
- **Definição**: redesign idiomático para a plataforma alvo, preservando informação e fluxo.
- **Trade-offs**:
  - Custo de implementação: alto
  - Fidelidade visual: média/baixa em relação ao aprovado
  - Viabilidade de parity tests construtivos: não (visual)
  - Aceitação esperada do usuário final: incerta
  - Débito técnico futuro: médio
- **Recomendado**: não
- **Justificativa**: descaracteriza uma interface já validada no aparelho.

### Modo: híbrido
- **Definição**: parte das telas em literal, parte em modernizado, com listas explícitas.
- **Trade-offs**:
  - Custo de implementação: médio
  - Fidelidade visual mista: alta nas literais, variável nas modernizadas
  - Viabilidade de parity tests: por subset
  - Custo de manutenção da separação: médio
- **Recomendado**: não
- **Justificativa**: sem telas novas que justifiquem modernização agora; manter a opção para evoluções futuras.

## Decisão

- **Modo escolhido**: literal
- **Justificativa do humano**: "1 (literal)"
- **Alternativas descartadas**: modernizado (redesenho sem ganho); híbrido (sem tela que o justifique nesta versão).
- **Decidido em**: 2026-12-13T20:39:56-03:00
- **Decidido por**: Junior

### Em modo híbrido, listas explícitas (obrigatórias)

**Telas em modo literal**: N/A (modo literal puro)

**Telas em modo modernizado**: N/A (modo literal puro)

## Implicações pendentes para a Fase 2

| Etapa | Implicação | Como honrar |
|---|---|---|
| Geração de `target_screens.md` | 21 telas em modo literal | Reproduzir hierarquia, textos e transições da cópia E |
| Captura de golden files | Sem screenshots legados no pacote | Emitir `manifest.yaml` com comandos sugeridos; captura manual no emulador |
| Tokens do design-system | `design-system/` ausente (EC-17) | Extrair tokens do CSS para `tokens-derived.md` e registrar deviation |
| Conteúdo textual | Preservar literal | Diff de strings zero (ignorando espaços trailing) |

## Implicações para o Inspector

- **Estratégia de paridade**:
  - Modo literal → paridade observável pixel-equivalente, validada por golden files quando o oráculo executa. Sem screenshots, usar contrato estrutural + conteúdo textual como baseline e capturar golden no emulador.
- **Deviations conhecidas a propagar**: ver `screen_deviation_log.md`.

## Notas

Aceite explícito do modo literal sem screenshots do legado foi dado pelo usuário ao escolher a opção 1 (RF-13). O app roda no emulador Android 37 e no navegador, então golden files são capturáveis manualmente.
