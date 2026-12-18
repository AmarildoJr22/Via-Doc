---
schemaVersion: 1
generatedAt: 2026-12-13T20:22:31-03:00
reversa:
  version: "desconhecida"
kind: paradigm_decision
producedBy: paradigm_advisor
hash: "sha256:69750345c3501da00f442e12f9de4a109cc8373ca145d9afc2b1eb4a9b2a0373"
---

# Paradigm Decision

> Decisão consciente sobre como tratar a mudança (ou ausência) de paradigma entre o legado e a stack alvo.
> Este artefato é leitura obrigatória primeiro para qualquer agente posterior e para o agente de codificação.

## Paradigma do legado detectado

- **Paradigma principal**: procedural (imperativo, UI orientada a eventos)
- **Confiança**: 🟢 CONFIRMADO
- **Evidências**:
  - `_reversa_sdd/architecture.md` §2: "Monólito client-side, arquivo único, sem camadas formais", estado único `state`, delegação global por `data-act` (`handleClick`/`handleInput`/`handleChange`/`handleKeydown`).
  - `_reversa_sdd/domain.md` §3: regras de negócio implementadas como funções top-level (`validarChaveNFe`, `validarLinha47`, `adicionarProdutoPeloScanner`, `somaItem`), sem aggregates nem classes de domínio.
  - `_reversa_sdd/inventory.md` §"Linguagens": JavaScript ES5-style dentro de IIFE, mapa `ACOES`, zero classes, zero DI.
- **Variações observadas** (se híbrido): não é híbrido; a faceta "orientada a eventos" é só a mecânica de UI (delegação por `data-act`), não um paradigma event-driven de domínio.

## Stack alvo declarada

- Linguagem: HTML/CSS/JavaScript (single-file)
- Framework: PWA manual, sem framework
- Infra: Android WebView + servidor HTTP local (`AssetServer`), APK sem Gradle

## Paradigma natural inferido

- **Paradigma**: procedural/imperativo (vanilla JS, sem framework OO)
- **Justificativa**: a stack é da mesma família do legado; não há runtime assíncrono de servidor, container de DI nem tipagem estática que empurre outro paradigma. O modelo natural é funções + estado explícito + re-render.
- **Alternativas viáveis**: funcional leve (validadores puros, como `tests/validadores.test.js` já extrai) e event-driven local (a UI já despacha por `ACOES`); nenhuma traz ganho obrigatório para esta migração.

## Gap identificado

- **Severidade**: nenhum
- **Implicações concretas** (não em abstrato; com exemplo do próprio sistema legado):
  - **Persistência continua síncrona em `localStorage`**: `carregarEstado`/`salvarEstado` (SI-1) mantêm chave `viaDocumentos_v12` e migração tolerante v10→v11→v12; nada vira banco remoto.
  - **Regras de domínio continuam funções puras de validação**: `validarChaveNFe` (NF-1/NF-2) e `validarLinha47` (BO-2) permanecem como estão e cobertas por teste, em vez de virarem serviços/aggregates.
  - **UI continua com delegação global por `data-act`**: o mapa `ACOES` e o re-render total de `render()` são preservados; não há introdução de framework de componentes.
  - **Scanner mantém as rotas com degradação graciosa**: `AndroidScanner`/`ViaNativeScanner` no APK, câmera do WebView e entrada manual continuam como no legado (CO-3, arquitetura §5).

## Opções apresentadas ao usuário

1. **Adotar o paradigma natural da stack** (transformacional)
   - Consequências: manter o desenho procedural atual; nenhuma reescrita de paradigma.
2. **Forçar o paradigma do legado** (conservador)
   - Consequências: equivalente à opção 1 neste caso, pois o legado já é procedural; sem custo idiomático adicional.
3. **Híbrido** (equilibrado)
   - Consequências: manter procedural na UI e isolar validadores puros no estilo funcional; melhoria incremental opcional, não exigida.

## Decisão do usuário

- **Escolha**: 1
- **Justificativa do usuário**: "CONFIRMA" (sem mudança de paradigma; o app está finalizado e pode receber novas implementações futuramente).
- **Decidido em**: 2026-12-13T20:22:31-03:00

## Apetite derivado

- `derived_appetite`: balanced

## Implicações pendentes para próximos agentes

| Agente | Implicação | Como honrar |
|---|---|---|
| Curator | Regras procedurais do legado são todas válidas; não descartar por "falta de abstração" | Curar somente regras obsoletas/substituídas, preservando SI-1, NF-1, BO-2, CO-3 |
| Strategist | Migração é de "teste" para "oficial", não de tecnologia | Preferir estratégia in-place/strangler mínimo; sem reescrita de stack |
| Designer | Topologia alvo deve preservar o single-file + WebView | Não propor microserviços, banco remoto ou framework SPA |
| Inspector | Paridade é comportamental contra a cópia E r8 | Comparar módulos e regras, incluindo o aviso "Produto não cadastrado" |

## Notas

O app oficial nascerá como `HTML/indexoficial.html` (decisão do usuário), com `HTML/index.html` preservado como backup. O APK usa keystore de debug. A stack alvo é a mesma do legado, então a migração é uma promoção controlada, com oportunidade de novas implementações no futuro.
