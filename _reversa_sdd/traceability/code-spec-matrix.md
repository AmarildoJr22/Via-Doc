# Matriz de Rastreabilidade — Código ↔ Specs

> Liga cada spec (unit/arquivo) às funções do legado. Complementa `traceability/spec-impact-matrix.md` (Architect) com a visão por unit do Writer.
> Legenda de confiança: 🟢 CONFIRMADO · 🟡 INFERIDO · 🔴 LACUNA.

## 1. Unit → Arquivos de spec

| Unit | requirements | design | tasks | extras |
|------|:---:|:---:|:---:|--------|
| `notas-fiscais` | ✅ | ✅ | ✅ | edge-cases, flows, questions |
| `coletas` | ✅ | ✅ | ✅ | edge-cases, flows, questions |
| `catalogo-produtos` | ✅ | ✅ | ✅ | edge-cases |
| `scanner-codigos` | ✅ | ✅ | ✅ | edge-cases, flows, decisions |
| `compartilhamento-whatsapp` | ✅ | ✅ | ✅ | edge-cases, decisions |
| `configuracao-empresa` | ✅ | ✅ | ✅ | — |
| `historico` | ✅ | ✅ | ✅ | questions |
| `pwa-offline` | ✅ | ✅ | ✅ | edge-cases, decisions, questions |

## 2. Símbolo do código → Spec

| Código (`HTML/index.html` salvo indicado) | Linhas | Unit / arquivo |
|-------------------------------------------|:------:|----------------|
| `validarChaveNFe` | 1759 | notas-fiscais/requirements, tasks |
| `extrairChaveNFe` | 1766 | notas-fiscais/design |
| `validarCodigoBarrasBoleto` / `validarLinha47` / `validarLinha48` | 1786–1821 | notas-fiscais/design, tasks |
| `fatorParaData` | 1822 | notas-fiscais/design, edge-cases |
| `msgNota` / `enviarNota` | 2059 / 2131 | notas-fiscais, compartilhamento-whatsapp |
| `linkWhatsApp` / `baixarArquivo` / `compartilharComAnexo` / `planoB` | 2092–2130 | compartilhamento-whatsapp |
| `carregarZXing` / `decodificarFotoBarcode` / `abrirFotoGenerica` | 2174–2268 | scanner-codigos |
| `ViaNativeScanner` / `_scanner` / `pararScanner` | 2270–2317 | scanner-codigos/design, edge-cases |
| `formatosScannerDisponiveis` / `iniciarScanner` | 2319 / 2386 | scanner-codigos |
| `processarFrameScanner` / `alternarFlashScanner` | 2432 / 2473 | scanner-codigos/edge-cases, flows |
| `adicionarProdutoPeloScanner` | 2513 | coletas/design, edge-cases |
| `aplicarTema` / `renderTopbar` / `nomeEmpresa` | 2569–2596 | configuracao-empresa |
| `renderCadastro` | 2711 | configuracao-empresa/design |
| `renderNota*` (chave/dados/revisar/enviado) | 2777–2987 | notas-fiscais/design |
| `renderColeta*` (menu/itens/revisar/enviado) | 2988–3287 | coletas/design |
| `renderCatalogo` | 3288 | catalogo-produtos/design |
| `renderHistorico` | 3326 | historico/design |
| `somaItem` / `linhasCol` / `unidadesCol` / `conteudoArquivoCol` | 1990–2010 | coletas/design, tasks |
| `msgDevolucao` / `msgValidade` | 2011 / 2038 | coletas + compartilhamento-whatsapp |
| `nomeArquivoColeta` | 1721 | coletas + compartilhamento-whatsapp |
| `importarCatalogo` | 4059 | catalogo-produtos/design, tasks |
| `handleClick` / `handleChange` | ~3955 / 3970+ | todas (dispatch de ações) |
| `ACOES[...]` (dispatch) | 3387–3953 | todas as units |
| `salvarEstado` / `salvarImediato` / migração de estado | 1590–1602 | historico, configuracao-empresa, coletas |
| `beforeunload` (persistência) | 4154 | coletas/design, tasks |
| `sw.js` (install/activate/fetch) | arquivo | pwa-offline |
| `manifest.webmanifest` | arquivo | pwa-offline |
| Registro do SW | 4167–4176 | pwa-offline |

## 3. Cobertura por dívida técnica (Architect D-1..D-10)

| Dívida | Unit que a documenta |
|--------|----------------------|
| D-1 single-file | todas (design) |
| D-2 sem testes | tasks de teste de todas as units |
| D-3 `innerHTML` | design (todas) |
| D-4 estado global | design (todas) |
| D-5 ZXing CDN | scanner-codigos, pwa-offline |
| D-6 sem backup | historico, coletas |
| D-7 empresas hardcoded | configuracao-empresa |
| D-8 sem RBAC | configuracao-empresa, historico |
| D-9 undo 1 nível | configuracao-empresa, catalogo-produtos |
| D-10 limite 30 coletas | coletas, historico |

## 4. Lacunas transversais (🔴)

| ID | Lacuna | Units afetadas |
|----|--------|----------------|
| L-1 | Sem repositório git/fonte original | todas |
| L-2 | Sem testes automatizados legados | todas (tasks de teste a criar) |
| L-3 | Sem RBAC/auditoria | configuracao-empresa, historico |
| L-4 | Dados presos ao dispositivo (sem backup/sync) | historico, coletas |
| L-5 | ZXing offline indisponível | scanner-codigos, pwa-offline |
| L-6 | Empresas fixas no código | configuracao-empresa |
| L-7 | Limite de 30 coletas | coletas, historico |
| L-8 | Versionamento de schema manual (v12) | historico |

## Notas de confiança

- Todas as referências de linha foram extraídas por leitura direta do legado (🟢).
- As motivações de decisão de design permanecem 🟡 (sem histórico git/ADRs originais).
- **Fonte original (revisão Q17):** existe um HTML primário anterior à modificação por IA (que adicionou o tema). O usuário pode fornecê-lo se necessário — reduziria lacunas de motivação (🟡→🟢). 🟢
