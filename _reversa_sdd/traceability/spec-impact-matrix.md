# Spec Impact Matrix — Rastreabilidade de Impacto

> Gerado pelo **Architect** em 2026-11-28. Nível: **detalhado**. Confiança: 🟡 INFERIDO (derivado da análise de código).

Mapeia: **se você mudar X, o que precisa ser revisado?** Cada componente/arquivo à esquerda impacta os artefatos e features à direita.

## 1. Impacto por arquivo-fonte

| Fonte | Componentes afetados | Features afetadas | Risco |
|-------|----------------------|-------------------|-------|
| `HTML/index.html` (CSS/tema) | UI/Render | Todas (visual) | Baixo |
| `HTML/index.html` (estado/persistência) | Estado, Persistência, Navegação | Todas | **Alto** |
| `HTML/index.html` (domínio NFe/boleto) | Domínio | `notas-fiscais` | **Alto** |
| `HTML/index.html` (coletas) | Domínio, Mensagens, Envio | `coletas` | **Alto** |
| `HTML/index.html` (catálogo) | Catálogo, Domínio | `catalogo-produtos`, `coletas` | Médio |
| `HTML/index.html` (scanner) | Scanner | `coletas`, `notas-fiscais` | **Alto** |
| `HTML/index.html` (envio/share) | Envio, Mensagens | `notas-fiscais`, `coletas`, `historico` | Médio |
| `HTML/sw.js` | PWA | `pwa-offline` | Médio |
| `HTML/manifest.webmanifest` | PWA | `pwa-offline` | Baixo |
| `HTML/icon-*.png` / `icon.svg` | PWA/UI | `pwa-offline` | Baixo |

## 2. Impacto por feature

| Feature | Depende de | Se alterada, revisar |
|---------|-----------|----------------------|
| `notas-fiscais` | Domínio (NFe/boleto), Envio, Persistência, Navegação | `msgNota`, `historico`, `permissions`, `data-dictionary` |
| `coletas` | Catálogo, Scanner, Domínio (soma), Mensagens, Envio, Persistência | `catalogo-produtos`, `historico`, `state-machines` |
| `catalogo-produtos` | Persistência, Domínio (EAN) | `coletas` (descrição dos itens), `data-dictionary` |
| `scanner-codigos` | Domínio (EAN), Coletas, Notas | `adrs/003`, `flowcharts/scanner-codigos*` |
| `compartilhamento-whatsapp` | Mensagens, Envio | `adrs/004`, `domain` (EN-*), `historico` |
| `configuracao-empresa` | Persistência, UI | `topbar`, `msgNota`/`msgDevolucao` (filial/gerente) |
| `historico` | Persistência, Mensagens, Envio | `domain` (CO-8), `state-machines` |
| `pwa-offline` | `sw.js`, `manifest`, ícones | `adrs/005`, `dependencies`, `LEIA-ME` |

## 3. Impacto por regra de domínio

| Regra | Local | Se mudar, revisar |
|-------|-------|-------------------|
| NF-1/NF-2 (chave NFe) | `validarChaveNFe` | `notas-fiscais`, `msgNota`, `data-dictionary` |
| BO-1..BO-4 (boleto) | `validarCodigoBarrasBoleto`, `validarLinha47/48`, `fatorParaData` | `notas-fiscais`, `flowcharts/notas-fiscais-validarCodigoBarrasBoleto` |
| CO-3 (normalização EAN) | `adicionarProdutoPeloScanner`, `padEAN13` | `coletas`, `catalogo-produtos` |
| CO-8 (limite 30) | `salvar-coleta`/`enviar`/`salvar-final` | `historico`, `domain` |
| CA-2..CA-4 (importação) | `importarCatalogo` | `catalogo-produtos`, `coletas` |
| SI-1..SI-2 (persistência/migração) | `carregarEstado`/`salvarEstado` | **Todas** |
| SI-3..SI-4 (PWA) | `sw.js`, registro | `pwa-offline` |

## 4. Riscos de regressão (sem testes)

| Mudança | Regressão provável |
|---------|--------------------|
| Alterar normalização de EAN | Itens não casam com o catálogo |
| Alterar DV de boleto | Boletos válidos rejeitados |
| Alterar base do fator de vencimento | Vencimentos errados |
| Alterar formato do arquivo de coleta | Planilhas de destino quebram |
| Alterar chave/estrutura do estado | Perda de dados na migração |
| Alterar cache do SW | App deixa de abrir offline |
