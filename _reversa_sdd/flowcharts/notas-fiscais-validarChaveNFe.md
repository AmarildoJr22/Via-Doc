# Fluxograma por função — `validarChaveNFe`

> Arquivo: `HTML/index.html` linhas 1759-1765. Valida a chave de acesso NFe (44 dígitos) pelo dígito verificador. Confiança: 🟢 CONFIRMADO.

```mermaid
flowchart TD
    A[validarChaveNFe chave] --> B[soDigitos: remove não-dígitos]
    B --> C{length === 44?}
    C -- não --> D[return false]
    C -- sim --> E[soma=0, peso=2]
    E --> F[loop i = 42 até 0]
    F --> G[soma += dígito_i * peso]
    G --> H{peso === 9?}
    H -- sim --> I[peso = 2]
    H -- não --> J[peso++]
    I & J --> K{mais dígitos?}
    K -- sim --> F
    K -- não --> L[dv = 11 - soma % 11]
    L --> M{dv >= 10?}
    M -- sim --> N[dv = 0]
    M -- não --> O[dv mantido]
    N & O --> P{dv === dígito 43?}
    P -- sim --> Q[return true]
    P -- não --> R[return false]
```

**Entrada:** string com ou sem máscara. **Saída:** boolean.
**Nota:** peso cíclico 2→9 da direita (posição 42) para a esquerda, ignorando o próprio DV (posição 43).
