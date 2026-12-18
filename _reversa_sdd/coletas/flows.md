# Coletas — Fluxos

## Fluxo A — Coleta completa (inventário/devolução)

```mermaid
flowchart TD
    A[abrir-coleta] --> B[Menu com 3 tiles]
    B --> C[abrir-coleta-tipo: novaColeta]
    C --> D[Passo 1: adicionar itens]
    D --> E{Origem}
    E -- scanner/foto/digitação --> F[adicionarProdutoPeloScanner]
    F --> G{Item existe?}
    G -- sim --> H[+1 lançamento]
    G -- não --> I[Cria item + descrição do catálogo]
    H & I --> J[filtrar/ordenar/somar]
    J --> D
    D --> K[coleta-revisar]
    K --> L[Passo 2: revisão com contagens]
    L --> M{Ação}
    M -- salvar --> N[baixar .txt + protocolo + coletasSalvas]
    M -- enviar --> O[share/wa.me + protocolo + coletasSalvas]
    M -- pausar --> P[salva e volta ao menu]
    N & O --> Q[Passo 3: enviado + limpar coleta ativa]
```

## Fluxo B — Validade (data por item)

```mermaid
flowchart TD
    A[Coleta tipo validade] --> B[Adicionar item]
    B --> C[abrirDrawerItem: salvar-validade-item]
    C --> D[it.validade = ISO date]
    D --> E[conteudoArquivoCol: EAN;qtd;validade]
    E --> F[msgValidade exibe venc. em data curta]
    F --> G[Revisar e enviar/salvar]
```

## Fluxo C — Edição de lançamentos

```mermaid
flowchart TD
    A[Lista de itens] --> B{Modo soma?}
    B -- sim --> C[Exibe total por item]
    B -- não --> D[Exibe lançamento a lançamento]
    D --> E[edit-lanc / rm-lanc / add-lanc]
    E --> F[Atualiza lançamentos e salvarImediato]
    F --> G[render / renderListaColetaInline]
```
