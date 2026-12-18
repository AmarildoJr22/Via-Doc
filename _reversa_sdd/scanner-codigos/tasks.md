# Scanner de Códigos — Tarefas de Implementação

## Pré-requisitos
- [ ] Consumidores definidos (coletas/notas) para os callbacks
- [ ] `audioBeep` disponível
- [ ] Contexto HTTPS para câmera

## Tarefas

- [ ] T-01, Implementar `carregarZXing` com fallback de CDN
  - Origem no legado: `HTML/index.html:2174-2206`
  - Critério de pronto: carrega módulo; tenta jsdelivr → unpkg; timeout 10s
  - Confiança: 🟢

- [ ] T-02, Implementar `decodificarFotoBarcode`
  - Origem no legado: `HTML/index.html:2207-2218`
  - Critério de pronto: retorna texto ou null
  - Confiança: 🟢

- [ ] T-03, Implementar `abrirFotoGenerica`
  - Origem no legado: `HTML/index.html:2223-2268`
  - Critério de pronto: foto lida preenche campo; manual disponível
  - Confiança: 🟢

- [ ] T-04, Implementar ponte nativa `window.ViaNativeScanner`
  - Origem no legado: `HTML/index.html:2279-2296`
  - Critério de pronto: `onScan`/`onClosed`/`onError` tratados
  - Confiança: 🟢

- [ ] T-05, Implementar `formatosScannerDisponiveis`
  - Origem no legado: `HTML/index.html:2319-2330`
  - Critério de pronto: filtra formatos suportados
  - Confiança: 🟢

- [ ] T-06, Implementar `iniciarScanner` + `pararScanner`
  - Origem no legado: `HTML/index.html:2298-2423`
  - Critério de pronto: abre/encerra câmera; aplica constraints
  - Confiança: 🟢

- [ ] T-07, Implementar loop `processarFrameScanner` + debounce
  - Origem no legado: `HTML/index.html:2424-2472`
  - Critério de pronto: novo código após 4 frames sem leitura; `busy` serializa
  - Confiança: 🟢

- [ ] T-08, Implementar `alternarFlashScanner`
  - Origem no legado: `HTML/index.html:2473-2483`
  - Critério de pronto: torch alterna quando suportado
  - Confiança: 🟢

- [ ] T-09, Integrar modos single/multi e painel de leitura
  - Origem no legado: `HTML/index.html:3886-3902, 2428-2431`
  - Critério de pronto: single encerra; multi acumula e conta
  - Confiança: 🟢

## Tarefas de Teste

- [ ] TT-01, Câmera contínua entrega código (single)
- [ ] TT-02, Multi acumula e finaliza
- [ ] TT-03, Mesmo código não reincrementa antes de 4 frames
- [ ] TT-04, Sem BarcodeDetector cai para foto/manual
- [ ] TT-05, Falha de CDN não quebra o fluxo (fallback manual)
- [ ] TT-06, Ponte nativa entrega valor em WebView

## Tarefas de Migração de Dados (se aplicável)
- n/a (o scanner não persiste estado)

## Ordem Sugerida
1. T-04 (ponte nativa, independente)
2. T-01..T-03 (foto/ZXing)
3. T-05..T-09 (câmera contínua e modos)

## Lacunas Pendentes (🔴)
- Cachear ZXing para uso offline?
- Suporte a orientação/rotação de vídeo?
