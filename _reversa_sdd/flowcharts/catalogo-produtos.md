# Fluxograma — Módulo `catalogo-produtos`

> Catálogo de produtos com seed de exemplo e importação de arquivo. Confiança: 🟢 CONFIRMADO.

```mermaid
flowchart TD
    A[Usuário acessa Catálogo] --> B[renderCatalogo]
    B --> C{catalogoEhExemplo?}
    C -- true --> D[Badge 'exemplo' + aviso]
    C -- false --> D2[Badge normal]
    D & D2 --> E{Busca ativa?}
    E -- sim --> F[catalogoBusca filtra por codigo ou descricao]
    E -- não --> G[Lista completa]
    F & G --> H[Renderiza até catalogoLimite 120 itens]
    H --> I{Ações}
    I -- Importar arquivo --> J[input file accept .txt]
    I -- Buscar --> K[input-catalogo-busca reativo]
    I -- Ver item --> L[abrirDrawerItem codigo]
    J --> M[importarCatalogo file]
    M --> N[FileReader readAsText ISO-8859-1]
    N --> O[Para cada linha: slice 0-13 = codigo]
    O --> P{regex d13 e descrição não vazia?}
    P -- não --> Q[ignoradas++]
    P -- sim --> R[novos.push codigo, descricao]
    Q & R --> S{novos.length > 0?}
    S -- não --> T[Toast 'Nenhum produto válido']
    S -- sim --> U{catalogoEhExemplo?}
    U -- true --> V[catalogo = novos, flag = false]
    U -- false --> W[Merge por mapa de codigo, novos sobrescrevem]
    V & W --> X[salvarImediato + toast resumo + render]
```

**Regras embutidas:**
- Formato de arquivo esperado: `CCCCCCCCCCCCCDESCRIÇÃO` por linha (13 dígitos + descrição), encoding `ISO-8859-1`.
- Importação substitui o catálogo de exemplo na primeira vez; depois faz merge (dedupe por código, última ocorrência vence).
- Seed de exemplo criado por `seedExemplo()`/`catalogoExemplo()` no boot quando o catálogo está vazio.
