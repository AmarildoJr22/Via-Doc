# Fluxograma por função — `processarFrameScanner`

> Arquivo: `HTML/index.html` linhas 2432-2472. Loop de detecção contínua por `requestAnimationFrame`. Confiança: 🟢 CONFIRMADO.

```mermaid
flowchart TD
    A[processarFrameScanner] --> B{stream ativo E not busy?}
    B -- não --> Z[return]
    B -- sim --> C[video = scan-video]
    C --> D{videoWidth/videoHeight ok?}
    D -- não --> E[raf = requestAnimationFrame processarFrameScanner]
    D -- sim --> F[busy = true]
    F --> G[obterLeiturasFrame: detector.detect video]
    G --> H[busy = false]
    H --> I{stream ainda ativo?}
    I -- não --> Z
    I -- sim --> J[pega primeiro código rawValue/rawText]
    J --> K{código vazio?}
    K -- sim --> L[noReadFrames++]
    L --> M{noReadFrames >= 4?}
    M -- sim --> N[lastValue = null]
    M -- não --> O[mantém lastValue]
    N & O --> P[raf = requestAnimationFrame]
    K -- não --> Q[novo = cod != lastValue ou noReadFrames >= 4]
    Q --> R{novo?}
    R -- não --> P
    R -- sim --> S[lastValue = cod, count++, beep]
    S --> T{multi E onMultiDetect?}
    T -- sim --> U[atualiza painel + onMultiDetect cod + contador]
    U --> P
    T -- não --> V[pararScanner + fecharDrawer + onDetect cod]
    V --> W[return: encerra loop]
    G -- catch --> X[busy = false]
    X --> Y[raf = requestAnimationFrame]
```

**Regras embutidas:**
- `busy` evita detecções concorrentes no mesmo frame.
- Um código só é aceito como novo se diferir do último ou se houve 4+ frames sem leitura (debounce de re-leitura do mesmo produto).
- Modo `multi` acumula leituras sem fechar; modo simples encerra o scanner no primeiro código.
