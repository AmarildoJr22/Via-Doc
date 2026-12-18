# Scanner de Códigos — Decisões

> Decisões arquiteturais extraídas do código (referência ao ADR 003).

## D-1 — Estratégia tripla de leitura com fallback

- **Decisão:** usar nativo (APK) → BarcodeDetector (navegador) → ZXing-WASM (foto) → digitação manual.
- **Racional (🟡 inferido):** cobrir o máximo de dispositivos e cenários sem depender de um único recurso.
- **Evidência:** `HTML/index.html:2279-2472`, `4169`.
- **Consequências:** maior cobertura; mais caminhos para manter; comportamento varia por dispositivo.
- **Confiança:** 🟢 (estrutura) · 🟡 (motivação).

## D-2 — ZXing carregado sob demanda via CDN (sem bundling)

- **Decisão:** injetar o script do ZXing-WASM apenas quando a leitura por foto é usada, com fallback de CDN.
- **Racional (🟡):** evitar carregar WASM no boot; manter o app single-file.
- **Evidência:** `HTML/index.html:2174-2206`.
- **Consequências:** boot leve; porém, sem internet a foto não funciona (não é cacheado pelo SW).
- **Confiança:** 🟢/🟡.

## D-3 — Debounce de re-leitura por frames

- **Decisão:** só aceitar o mesmo código após 4 frames sem leitura.
- **Racional (🟡):** evitar contagens duplicadas do mesmo produto.
- **Evidência:** `HTML/index.html:2444-2449`.
- **Consequências:** leitura estabilizada; produto precisa sair da moldura para nova contagem.
- **Confiança:** 🟢.
