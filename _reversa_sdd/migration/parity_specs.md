---
schemaVersion: 1
generatedAt: 2026-12-13T20:45:00-03:00
reversa:
  version: "desconhecida"
kind: parity_specs
producedBy: inspector
hash: "sha256:5812eba5c2a0e47f010c70c96a49b6adeeb465adfdae6718666475a6aa9c8b66"
---

# Parity Specs

> Estratégia de validação de equivalência comportamental entre legado e sistema novo, adaptada ao paradigma escolhido em `paradigm_decision.md`.

## Estratégia geral

- **Modos de validação aplicáveis** (marcar os usados):
  - [ ] Shadow mode (espelhamento de tráfego com comparação assíncrona) — não aplicável: não há servidor nem tráfego de rede; a comparação é lado a lado no aparelho.
  - [x] Characterization tests (suíte derivada do comportamento atual do legado)
  - [x] Contract tests (interfaces externas: Web Share/WhatsApp, câmera, ponte nativa Android)
  - [x] Data parity (snapshots e checksums do documento `localStorage`)
  - [x] Outro: golden file comparison (paridade visual literal, captura manual no emulador)

## Critérios de "paridade aceita"

- **Métrica primária**: zero divergência em campos regulatórios/fiscais (DV de chave NFe, DV de boleto, totais monetários) e divergência funcional < 0,01% nos demais fluxos.
- **Janela de observação**: 7 dias de uso real no aparelho (app interno finalizado; Parallel Run curto), com revalidação a cada nova implementação.
- **Critério de bloqueio**: qualquer falha em fluxo `@critico`, qualquer divergência fiscal/monetária, perda de registros do histórico ou de itens do catálogo/validade, ou APK que não instala → bloqueia o cutover.

## Cobertura adaptada ao paradigma

> Esta seção muda conforme o paradigma alvo confirmado em `paradigm_decision.md`.

### Sem mudança de paradigma

- Equivalência funcional padrão: mesma entrada → mesma saída → mesmo efeito colateral observável.
- Cobertura mínima por fluxo: cenário `@paridade` (e `@critico` quando aplicável). Sem `@idempotencia`/`@ordem` obrigatórios, pois não há mensageria.
- Dimensões adicionais observadas mesmo sem mudança: persistência (o efeito colateral é gravar no `localStorage`) e conteúdo textual (literal).

## Tipos de teste a aplicar

- **Funcionais**: Gherkin em `parity_tests/*.feature` (specs); execução real via app no emulador/dispositivo. Testes de unidade já existentes em `tests/validadores.test.js` e `tests/produto-catalogo.test.js`.
- **Contrato**: Web Share/`wa.me` (texto e anexo), permissão de câmera, `AndroidScanner`/`ViaNativeScanner`, `AssetServer` em `127.0.0.1:8787`.
- **Carga / performance**: catálogo grande (milhares de itens) e histórico longo (dezenas de milhares de registros) sem travar o render; limite de 120 itens na lista.
- **Resiliência**: sem rede (modo avião) para scanner por foto, PWA offline e envio por WhatsApp (fallback de download).

## Paridade de telas (modo literal)

- 21 telas inventariadas; cenários `@paridade-visual` em `parity_tests/screens/`.
- Golden files: **nenhum capturado** (`_reversa_sdd/screens/golden/manifest.yaml` com `present: false`). A validação visual será **manual** no emulador/celular até a captura ser executada.
- Comparação pixel-equivalente dentro das `normalizationRules` do manifest quando houver golden.

## Reuso de characterization_specs do time de descoberta

- **Origem**: `_reversa_sdd/characterization_specs/` não existe (lacuna).
- **Adaptações necessárias para o sistema novo**: cenários derivados de `code-analysis.md`, `flowcharts/` e das regras `BR-MIGRAR`; rastreabilidade aponta para esses artefatos.

## Saídas

- `parity_tests/*.feature`: cenários em Gherkin para os fluxos críticos.
- `parity_tests/screens/*.feature`: um cenário visual por tela (modo literal).

## Exceções (deviations aprovadas)

- DEV-001: tokens extraídos do CSS para `tokens-derived.md`.
- DEV-002: inventário de UI construído do código (21 telas).
- DEV-003: modo literal aceito sem screenshots; baseline visual manual.
- DEV-004: adapter aproximado `html_legacy__spa` para o par `html-legacy → web-pwa`.

## Notas

O sistema alvo é o mesmo app da cópia E r8, então a paridade "funcional" tende a ser trivial se a promoção for um diff zero. O valor dos cenários aqui é travar o comportamento contra regressões futuras (o app pode receber novas implementações).
