# Scanner de Códigos — Design Técnico

## Interface

| Símbolo | Assinatura | Retorno | Observação |
|---------|-----------|---------|------------|
| `carregarZXing` | `()` | `Promise<module>` | Cache em `_zxingLoader`; fallback CDN |
| `decodificarFotoBarcode` | `(file, formats)` | `Promise<string\|null>` | `readBarcodes` tryHarder |
| `abrirFotoGenerica` | `(opts)` | `void` | Drawer de foto + aplicação |
| `formatosScannerDisponiveis` | `(formats)` | `Promise<string[]\|null>` | Filtra por suporte do detector |
| `iniciarScanner` | `(formats, opts)` | `void` | Abre câmera e loop |
| `processarFrameScanner` | `()` | `void` | Detecção por frame |
| `pararScanner` | `()` | `void` | Encerra stream/loop |
| `alternarFlashScanner` | `()` | `void` | Torch da track |
| `window.ViaNativeScanner.onScan` | `(value, format, multiple)` | `void` | Callback nativo |

## Fluxo Principal

1. `ACOES['abrir-scanner']` (3922) / `abrir-foto` (3933) selecionam a rota.
2. Se nativo: preenche `_scanner.nativeOptions` e aciona a ponte; `onScan` (2280) entrega o valor.
3. Se navegador: `formatosScannerDisponiveis` (2319) verifica suporte; `iniciarScanner` (2386) abre câmera.
4. `getUserMedia({video:{facingMode:'environment'}})` (2399) → stream → `processarFrameScanner` (2432).
5. Loop: `obterLeiturasFrame` (2424) → trata novo código (beep + callback) → reagenda frame.
6. Single: `pararScanner` + `fecharDrawer` + `onDetect`. Multi: `onMultiDetect` + contador.
7. `scan-finalizar` (3886) / `scan-mode-single` (3887) / `scan-mode-multi` (3894) / `scan-flash` (3903).

## Fluxos Alternativos

- **Sem BarcodeDetector:** `abrirFotoGenerica` (2223) ou digitação manual.
- **CDN indisponível:** `carregarZXing` rejeita; `decodificarFotoBarcode` resolve `null`.
- **Permissão de câmera negada:** erro em `getUserMedia`; toast + fallback.
- **Flash indisponível:** toast informativo.

## Dependências

- **CDN** (`jsdelivr`/`unpkg`) — ZXing-WASM 2.0.0.
- **Coletas/Notas** — consumidores da leitura.
- **Áudio** (`audioBeep`) — feedback de leitura.

## Decisões de Design Identificadas

| Decisão | Evidência no código | Confiança |
|---------|---------------------|-----------|
| Três rotas com fallback em cascata (ver ADR 003) | 2174-2472 | 🟢 |
| ZXing assíncrono via injeção de `<script>` com fallback | 2177-2205 | 🟢 |
| Debounce de re-leitura por contagem de frames | 2444-2449 | 🟢 |
| Callback nativo via `window.ViaNativeScanner` | 2279-2296 | 🟢 |

## Estado Interno

`_scanner` (não persistido): `stream`, `raf`, `detector`, `onDetect`, `onMultiDetect`, `formats`, `multi`, `busy`, `lastValue`, `noReadFrames`, `count`, `flash`, `nativeOptions`. `_zxingLoader` cacheia o módulo.

## Observabilidade

- `atualizarPainelScanner` (2428) exibe últimas leituras/contagem.
- `audioBeep('bip')` a cada código novo.
- Sem telemetria.

## Riscos e Lacunas

- 🟡 A leitura por foto deve usar libs **empacotadas** (Boletos-desc-br, JsQR, DANFE) para funcionar offline — resolve a antiga lacuna do ZXing/CDN (revisão Q12).
- 🟡 Formatos suportados variam por dispositivo.
- 🟡 Sem tratamento de rotação/orientação do vídeo.
