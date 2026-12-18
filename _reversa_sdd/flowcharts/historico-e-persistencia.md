# Fluxograma — Módulo `historico-e-persistencia`

> Persistência em localStorage com migração e PWA offline. Confiança: 🟢 CONFIRMADO.

```mermaid
flowchart TD
    A[Boot: inicializar] --> B[carregarEstado]
    B --> C{localStorage viaDocumentos_v12 existe?}
    C -- não --> D{v11 existe?}
    D -- não --> E{v10 existe?}
    C -- sim / D sim / E sim --> F[JSON.parse raw]
    E -- não --> G[estadoDefault]
    F -- parse falha --> G
    F -- ok --> H[Merge campo a campo com defaults validando tipos]
    H --> I[Normaliza arrays: catalogo, coletasSalvas, notasSalvas]
    I --> J{catalogo vazio?}
    J -- sim --> K[seedExemplo preserva filial, gerente, empresa, whatsapp]
    J -- não --> L[usa catálogo salvo]
    K & L --> M[aplicarTema + listeners globais + render]
    M --> N[Operação normal]
    N --> O[Toda mutação chama salvarEstado]
    O --> P[JSON.stringify state → localStorage v12 + flashSalvo]
    N --> Q[beforeunload]
    Q --> R[Coletas com itens → salvarImediato]
    N --> S[Histórico: renderHistorico]
    S --> T[Abas coletas / notas]
    T --> U[Reenviar texto, download .txt, excluir registro]
    N --> V{window.error ou erro no boot?}
    V -- boot falhou --> W[mostrarPainelDeFalha]
    W --> X{Ação do usuário}
    X -- Recarregar --> Y[location.reload]
    X -- Restaurar exemplo --> Z[localStorage.removeItem v12 + reload]

    subgraph PWA
    AA[Load da página] --> AB{serviceWorker in navigator E http s E sem AndroidScanner}
    AB -- sim --> AC[register sw.js]
    AC --> AD[sw: install → cache APP_SHELL]
    AD --> AE[sw: activate → limpa caches antigos + clients.claim]
    AF[fetch GET same-origin] --> AG{cache hit?}
    AG -- sim --> AH[retorna cache]
    AG -- não --> AI[fetch rede + put no cache]
    AI -- falha --> AJ[fallback caches.index.html]
    end
```

**Regras embutidas:**
- Migração v10/v11 → v12 é transparente: os dados antigos são lidos, mas só regravados na nova chave.
- Cache do service worker é cache-first com atualização em background (resposta da rede é copiada para o cache).
- Navegações offline caem no `index.html` cacheado (SPA fallback).
