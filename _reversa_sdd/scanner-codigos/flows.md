# Scanner de Códigos — Fluxos

## Fluxo A — Decisão de rota

```mermaid
flowchart TD
    A[abrir-scanner / abrir-foto] --> B{window.AndroidScanner?}
    B -- sim --> C[Ponte nativa ViaNativeScanner]
    B -- não --> D{BarcodeDetector in window?}
    D -- não --> E[Foto ZXing ou digitação manual]
    D -- sim --> F[iniciarScanner: câmera contínua]
    C --> Z[onScan → callback]
    E --> Z
    F --> Z
```

## Fluxo B — Câmera contínua

```mermaid
flowchart TD
    A[iniciarScanner] --> B[formatosScannerDisponiveis]
    B --> C[getUserMedia environment]
    C -- erro --> D[Toast + fallback]
    C -- ok --> E[processarFrameScanner]
    E --> F[vídeo pronto?]
    F -- não --> E
    F -- sim --> G[detector.detect video]
    G --> H{código novo?}
    H -- não --> E
    H -- sim --> I[beep + count++]
    I --> J{multi?}
    J -- sim --> K[onMultiDetect + painel]
    J -- não --> L[pararScanner + onDetect]
    K --> E
```

## Fluxo C — Foto com ZXing

```mermaid
flowchart TD
    A[abrirFotoGenerica] --> B[input file capture=environment]
    B --> C[FileReader preview]
    C --> D[decodificarFotoBarcode]
    D --> E{carregarZXing}
    E -- carregando --> F[jsdelivr → unpkg]
    F --> G[readBarcodes tryHarder]
    G --> H{texto?}
    H -- sim --> I[soDigitos → campo]
    H -- não --> J[aviso: digite manualmente]
    I & J --> K[Aplicar → onCapture]
```
