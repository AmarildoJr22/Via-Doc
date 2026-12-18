# Fluxograma — Módulo `scanner-codigos`

> Tripla estratégia de leitura de códigos. Confiança: 🟢 CONFIRMADO.

```mermaid
flowchart TD
    A[Usuário solicita leitura de código] --> B{Contexto de execução}
    B -- WebView APK --> C[Ponte nativa: window.ViaNativeScanner via AndroidScanner]
    B -- Navegador --> D{BarcodeDetector in window?}
    D -- não --> E[Foto com ZXing-WASM ou digitação manual]
    D -- sim --> F[iniciarScanner formats, opts]
    F --> G{getUserMedia camera environment}
    G -- negado/erro --> H[Toast erro + fallback foto/manual]
    G -- ok --> I[Stream de vídeo ativo + overlay]
    I --> J[Loop requestAnimationFrame processarFrameScanner]
    J --> K[obterLeiturasFrame detector.detect video]
    K -- leitura nova --> L{multi?}
    L -- sim --> M[acumula em leituras por formato + atualizarPainelScanner]
    L -- não --> N[beep + onDetect valor, formato + pararScanner]
    M --> O{Usuário confirma multi}
    O -- sim --> P[onMultiDetect lista agregada]
    O -- cancela --> Q[pararScanner]
    N & P --> R[Retorno ao fluxo chamador: coleta ou nota]
    E --> S[abrirFotoGenerica: input file capture environment]
    S --> T[FileReader → decodificarFotoBarcode file, formats]
    T --> U{carregarZXing já carregado?}
    U -- não --> V[Busca CDN jsdelivr → unpkg timeout 10s]
    U -- sim ou carregado --> W[readBarcodes tryHarder]
    V -- falha --> X[resolve null → aviso digite manualmente]
    W -- resultado --> Y[soDigitos → campo foto-digits → Aplicar]
    X & Y --> Z[opts.onCapture texto]
```

**Regras embutidas:**
- `formatosScannerDisponiveis` mapeia os formatos pedidos para os suportados pelo `BarcodeDetector` do dispositivo.
- Flash da câmera alternável (`alternarFlashScanner`) via track constraints.
- ZXing-WASM é carregado apenas sob demanda (foto) e nunca é cacheado pelo service worker (risco offline documentado).
- O registro do service worker é pulado quando `window.AndroidScanner` existe (APK).
