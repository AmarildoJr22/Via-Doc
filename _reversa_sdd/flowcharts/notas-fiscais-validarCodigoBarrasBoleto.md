# Fluxograma por função — `validarCodigoBarrasBoleto` (+ `validarLinha47` / `validarLinha48`)

> Arquivo: `HTML/index.html` linhas 1786-1821. Validação de boletos bancários. Confiança: 🟢 CONFIRMADO.

## `validarCodigoBarrasBoleto` (código de barras de 44 dígitos)

```mermaid
flowchart TD
    A[validarCodigoBarrasBoleto cb] --> B[soDigitos]
    B --> C{length === 44?}
    C -- não --> D[return false]
    C -- sim --> E[semDv = cb 0-4 + cb 5-44]
    E --> F[soma=0, peso=2, loop da direita]
    F --> G[soma += dígito * peso; peso 2→9 cíclico]
    G --> H[dv = 11 - soma % 11]
    H --> I{dv ∈ 0,10,11?}
    I -- sim --> J[dv = 1]
    I -- não --> K[dv mantido]
    J & K --> L{dv === cb posição 4?}
    L -- sim --> M[return true]
    L -- não --> N[return false]
```

## `validarLinha47` (linha digitável de boleto bancário)

```mermaid
flowchart TD
    A[validarLinha47 linha] --> B[soDigitos]
    B --> C{length === 47?}
    C -- não --> D[return ok:false motivo 'Precisa ter 47 dígitos']
    C -- sim --> E[ok1 = modulo10 0-9 === char 9]
    E --> F[ok2 = modulo10 10-20 === char 20]
    F --> G[ok3 = modulo10 21-31 === char 31]
    G --> H[monta barcode 44: campo1+char32+campo2..4]
    H --> I[dvGeral = modulo11 barcode sem DV]
    I --> J[okGeral = dvGeral === char 4]
    J --> K[fator = barcode 5-9; valor = barcode 9-19 / 100]
    K --> L[vencimento = fatorParaData fator]
    L --> M[return ok1&&ok2&&ok3&&okGeral + campos]
```

## `validarLinha48` (linha digitável de concessionária)

```mermaid
flowchart TD
    A[validarLinha48 linha] --> B[soDigitos]
    B --> C{length === 48?}
    C -- não --> D[return ok:false]
    C -- sim --> E[loop 4 segmentos de 12 dígitos]
    E --> F{dígito inicial ∈ 8 ou 9?}
    F -- sim --> G[dvCalc = modulo10 seg 0-11]
    F -- não --> H[dvCalc = modulo11Concessionaria seg 0-11]
    G & H --> I{segmento válido?}
    I -- não --> J[ok = false]
    I -- sim --> K[acumula resultado]
    J & K --> L{mais segmentos?}
    L -- sim --> E
    L -- não --> M[valor = linha 36-46 / 100]
    M --> N[return ok + resultados + valor]
```
