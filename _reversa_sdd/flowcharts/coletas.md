# Fluxograma — Módulo `coletas`

> Cobertura dos três tipos (inventário, devolução, validade) via `TIPOS_ITEM` e wizard `coletaStep`. Confiança: 🟢 CONFIRMADO.

```mermaid
flowchart TD
    A[Usuário acessa Coleta] --> B[renderColetaMenu: 3 tiles por TIPOS_ITEM]
    B --> C[novaColeta tipo: cria objeto com iniciadaEm]
    C --> D[Passo 1: fornecedor se devolucao + adicionar itens]
    D --> E{Origem da leitura}
    E -- Scanner câmera --> F[iniciarScanner via BarcodeDetector]
    E -- Foto --> G[abrirFotoGenerica via ZXing-WASM]
    E -- Nativo APK --> H[ViaNativeScanner onScan]
    E -- Digitação --> I[input manual 13 dígitos]
    F & G & H & I --> J[adicionarProdutoPeloScanner codigo]
    J --> K{Existe no catálogo?}
    K -- sim --> L[abrirModalQtd: quantidade ou data se validade]
    K -- não --> M[Toast: item não cadastrado + opção abrir drawer item]
    L --> N[push em c.itens lancamentos]
    N --> O[Passo 2: renderColetaItens]
    O --> P{Filtros e ordem}
    P --> Q[filtrarItens + ordenarItens + renderListaColetaInline]
    Q --> R{Modo soma?}
    R -- sim --> S[somaItem agrupa lançamentos]
    R -- não --> T[exibe lançamento a lançamento]
    S & T --> U[Passo 3: renderColetaRevisar]
    U --> V{Finalizar}
    V -- sim --> W[push em coletasSalvas + limpar coletas tipo + toast/beep]
    W --> X[renderColetaEnviado: texto para WhatsApp/download]
```

**Regras embutidas:**
- `colecaoAtiva()` devolve a coleta em andamento do tipo ativo; salvar no histórico zera a coleta ativa.
- Coletas em andamento são persistidas no `beforeunload` (`salvarImediato`).
- Undo global (Ctrl+Z / botão `undo`) restaura o último estado salvo (`ultimaAcao`).
