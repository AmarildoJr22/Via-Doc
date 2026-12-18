# Notas Fiscais — Fluxos

## Fluxo A — Registro completo (caminho feliz)

```mermaid
flowchart TD
    A[abrir-notas: tela=notas, notaStep=1] --> B[Entrada da chave]
    B --> C{validarChaveNFe}
    C -- inválida --> B
    C -- válida --> D[extrairChaveNFe + nota-continuar]
    D --> E[notaStep=2: fornecedor + valor]
    E --> F{Boletos?}
    F -- sim --> G[add-boleto → validarLinha47/48 → usar-valor-venc]
    G --> F
    F -- não --> H{podeIrRevisarNota}
    H -- não --> E
    H -- sim --> I[notaStep=3: revisão com checks]
    I --> J{nota-enviar}
    J -- share ok --> K[resultadoEnvio ok + notasSalvas]
    J -- cancelado --> I
    J -- sem share --> L[wa.me fallback + notasSalvas]
```

## Fluxo B — Captura por scanner/foto

```mermaid
flowchart TD
    A[chave-scanner / boleto-scanner] --> B[abrirScannerGenerico]
    B --> C[Leitura → callback com texto]
    C --> D[soDigitos → campo chave/linha]
    A2[chave-foto / boleto-foto] --> B2[abrirFotoGenerica + ZXing]
    B2 --> C2[Leitura ou digitação manual]
    C2 --> D
    D --> E[Revalidação e habilitação de avanço]
```

## Fluxo C — Envio e encerramento

```mermaid
flowchart TD
    A[nota-enviar] --> B[msgNota: texto formatado]
    B --> C{navigator.share?}
    C -- sim --> D[share texto]
    C -- não --> E[location.href = wa.me]
    D -- ok --> F[resultadoEnvio + notasSalvas + tela enviado]
    D -- AbortError --> G[resultadoEnvio cancelado]
    E --> F
    F --> H[nova-nota: reset do wizard]
```
