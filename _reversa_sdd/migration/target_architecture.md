---
schemaVersion: 1
generatedAt: 2026-12-13T20:36:00-03:00
reversa:
  version: "desconhecida"
kind: target_architecture
producedBy: designer
hash: "sha256:0c1ee7525b03559f049f6d0ef65e55f01f47faa24a315cce43b41e26c8c4942d"
---

# Target Architecture

> Arquitetura alvo do sistema novo, respeitando o paradigma escolhido em `paradigm_decision.md` e a estratégia confirmada em `migration_strategy.md`.

## Visão geral

O Via Doc Oficial é a mesma aplicação web client-side de arquivo único, distribuída como PWA e embarcada num APK Android WebView servido por um `AssetServer` local. O paradigma é procedural imperativo com UI orientada a eventos. A topologia é híbrida: a UI permanece single-file e o núcleo (estado, persistência, validações fiscais) ganha fronteiras de contrato explícitas. Não há servidor de aplicação, banco remoto nem autenticação. O sistema novo nasce como `HTML/indexoficial.html`, convivendo com `index.html` durante o Parallel Run.

## Diagrama (Mermaid)

```mermaid
flowchart LR
    subgraph APK[APK Android - WebView]
        UI[indexoficial.html]
        K[Kernel: estado, persistência, tema, modais]
        F1[Notas Fiscais]
        F2[Coletas]
        F3[Catálogo]
        F4[Scanner/Foto]
        F5[Envio/Compartilhamento]
        F6[Histórico]
        F7[Configuração/Licença]
        SW[PWA / Service Worker]
        LS[(localStorage)]
        AS[AssetServer 127.0.0.1]
    end
    CAM[Câmera / BarcodeDetector / ZXing local]
    NAT[Ponte nativa AndroidScanner / ViaNativeScanner]
    WA[WhatsApp / Web Share]
    UI --> K
    K --> LS
    F1 --> K
    F2 --> K
    F3 --> K
    F4 --> CAM
    F4 --> NAT
    F5 --> WA
    F6 --> K
    F7 --> K
    AS --> UI
    SW --> UI
```

## Componentes

| Componente | Tipo | Responsabilidade | Origem (legado / novo / fundido) |
|---|---|---|---|
| Kernel | Serviço (módulo lógico) | `state`, `carregarEstado`, `salvarEstado`, `salvarImediato`, `esc`, `padEAN13`, tema, modais | legado (fundido de várias seções) |
| Notas Fiscais | Serviço | Wizard NF-e/boleto, validações e mensagem | legado |
| Coletas | Serviço | 3 tipos, lançamentos, revisão, arquivo | legado |
| Controle de Validade | Serviço | Itens com validade, filtros, CSV, aviso de vencimento | fundido (teste E → Coletas) |
| Catálogo | Serviço | Produtos EAN-13 + descrição, importação, busca | legado |
| Scanner/Foto | Serviço | Rotas nativas/HTML/foto/manual | legado |
| Envio/Compartilhamento | Serviço | Web Share, WhatsApp, download, cópia | legado |
| Histórico | Serviço | Coletas/notas salvas, busca, backup, exclusão | legado |
| Configuração/Licença | Serviço | Perfil, empresa, WhatsApp, tema/som, licença | legado + novo (licença) |
| PWA/Offline | Worker | Service worker e manifesto | legado |
| `AssetServer` | Servidor local | Serve assets do APK em `127.0.0.1` | legado (invólucro) |
| `localStorage` | DB | Fonte única de persistência | legado |

## Bounded contexts

### BC-01: Kernel
- **Responsabilidade**: estado global, persistência versionada, utilidades, tema, primitivas de UI (modal/drawer/toast).
- **Justificativa do agrupamento / separação**: invariantes transversais que falham juntas (serialização, migração, escaping) e são consumidas por todos os contextos; separado para não virar "gaveta de utilidades" dentro das features.
- **Componentes internos**: `estadoDefault`, `carregarEstado`, `salvarEstado`, `salvarImediato`, `esc`, `padEAN13`, `toast`, `abrirModal`, `abrirDrawer`, `aplicarTema`.
- **Eventos publicados / consumidos**: não aplicável (paradigma procedural).

### BC-02: Notas Fiscais
- **Responsabilidade**: registrar NF-e recebida com boletos e montar mensagem de envio.
- **Justificativa do agrupamento / separação**: invariantes fiscais (chave, DV, linha digitável) que devem falhar juntas; mantido separado das coletas porque tem ciclo e entidades próprios.
- **Componentes internos**: `validarChaveNFe`, `extrairChaveNFe`, `validarCodigoBarrasBoleto`, `validarLinha47`, `validarLinha48`, `fatorParaData`, `msgNota`, `enviarNota`.
- **Eventos publicados / consumidos**: não aplicável.

### BC-03: Coletas
- **Responsabilidade**: sessões de inventário, devolução e validade; itens, lançamentos, revisão e arquivo.
- **Justificativa do agrupamento / separação**: três tipos compartilham as mesmas invariantes de sessão e lançamento; o Controle de Validade é um caso especializado dentro do mesmo contexto local.
- **Componentes internos**: `novaColeta`, `colecaoAtiva`, `adicionarProdutoPeloScanner`, `somaItem`, `conteudoArquivoCol`, `nomeArquivoColeta`, `filtrarItens`, `ordenarItens`, `cv*` (controle de validade).
- **Eventos publicados / consumidos**: não aplicável.

### BC-04: Catálogo
- **Responsabilidade**: manter produtos EAN-13 + descrição e servir de base às coletas.
- **Justificativa do agrupamento / separação**: invariante de unicidade por código e importação posicional; separado porque é referência compartilhada, não transação.
- **Componentes internos**: `catalogoExemplo`, `seedExemplo`, `importarCatalogo`, `renderCatalogo`, `abrirDrawerItem`.

### BC-05: Scanner
- **Responsabilidade**: capturar códigos por câmera nativa, câmera HTML, foto ou manual, com debounce e modos single/multi.
- **Justificativa do agrupamento / separação**: lida com hardware/plataforma (câmera, ponte nativa) e é a borda mais instável entre aparelhos; isolado para poder degradar sem derrubar o domínio.
- **Componentes internos**: `abrirScannerGenerico`, `abrirFotoGenerica`, `processarFrameScanner`, `pararScanner`, `alternarFlashScanner`, `window.ViaNativeScanner`.

### BC-06: Compartilhamento
- **Responsabilidade**: entregar texto/arquivo por Web Share, WhatsApp ou download.
- **Justificativa do agrupamento / separação**: estratégia de entrega comum a notas e coletas; invariante de cancelamento (`AbortError`) e fallback.
- **Componentes internos**: `linkWhatsApp`, `baixarArquivo`, `compartilharComAnexo`, `planoB`, `copiarTexto`.

### BC-07: Histórico
- **Responsabilidade**: memória operacional local de coletas/notas salvas, com busca, autor, backup e exclusão.
- **Justificativa do agrupamento / separação**: leitura/gestão de dados já persistidos; separado das transações que os criam.
- **Componentes internos**: `renderHistorico`, `tipoInfo`, `tab-historico`, `copiar-chave-hist` + novas ações de backup/exclusão/busca (BR-MIGRAR-030/031).

### BC-08: Configuração e Licença
- **Responsabilidade**: identidade do aparelho (filial, gerente, empresa, WhatsApp), perfis, tema/som e portão de licença.
- **Justificativa do agrupamento / separação**: dados de contexto e preferências; a licença é um portão de entrada, não uma regra de negócio operacional, por isso fica junto da configuração e não no domínio de notas/coletas.
- **Componentes internos**: `renderCadastro`, `renderTopbar`, `aplicarTema`, `ACOES['toggle-tema'/'toggle-som'/'salvar-cadastro'/'limpar-cadastro'/'undo']`, `licencaPermite`.

### BC-09: PWA/Offline
- **Responsabilidade**: manifesto e service worker (apenas fora do APK).
- **Justificativa do agrupamento / separação**: infraestrutura de entrega; separado porque só atua no navegador e é explicitamente ignorado no WebView do APK.
- **Componentes internos**: `sw.js`, `manifest.webmanifest`, registro condicional.

## Decisões arquiteturais (ADR-style resumido)

### AD-01: Manter arquivo único com fronteiras de contrato
- **Decisão**: continuar single-file (`indexoficial.html`), organizando por seções-feature nomeadas e um kernel de contrato.
- **Alternativas descartadas**: split em múltiplos arquivos JS; framework SPA; microfrontends.
- **Justificativa**: o brief fixa HTML/JS single-file; a estratégia é Parallel Run com risco baixo; o ganho de quebrar em módulos não justifica o risco na promoção de um app finalizado.
- **Rastreabilidade**: `_reversa_sdd/architecture.md` §2–3 (D-1), `topology_decision.md` § Decisão.

### AD-02: `localStorage` como fonte única de verdade
- **Decisão**: manter `localStorage` (`viaDocumentos_v12`) com migração tolerante e export/import como backup.
- **Alternativas descartadas**: IndexedDB, SQLite no WebView, backend.
- **Justificativa**: offline-first sem backend; migrar v10→v12 já existe; export/import cobre a perda por limpeza do WebView.
- **Rastreabilidade**: `domain.md` § 3.7 (SI-1/SI-2), BR-MIGRAR-041, BR-HUMANA-008.

### AD-03: Cascata de scanner com degradação
- **Decisão**: nativo > `BarcodeDetector` > foto (libs locais) > manual.
- **Alternativas descartadas**: exigir `BarcodeDetector`; somente scanner nativo.
- **Justificativa**: cobre aparelhos novos e antigos; é diferencial declarado pelo usuário (Q12).
- **Rastreabilidade**: `architecture.md` §5, ADR 003 do legado, BR-MIGRAR-038.

### AD-04: Ponte nativa opcional no WebView
- **Decisão**: manter `AndroidScanner`/`ViaNativeScanner` como dependência opcional, e pular o service worker quando ela existe.
- **Alternativas descartadas**: app nativo puro; somente PWA.
- **Justificativa**: já validado no celular; o HTML continua funcionando fora do APK.
- **Rastreabilidade**: `architecture.md` §5, `domain.md` § 3.7 (SI-3), BR-MIGRAR-034.

### AD-05: Bibliotecas de leitura vendorizadas
- **Decisão**: empacotar Boletos-desc-br, JsQR e DANFE em `HTML/vendor/`, sem CDN.
- **Alternativas descartadas**: CDN com cache do SW.
- **Justificativa**: o uso em loja exige offline real; CDN não é cacheado hoje.
- **Rastreabilidade**: BR-DESCARTAR-002, BR-MIGRAR-036.

### AD-06: Parallel Run na promoção
- **Decisão**: `indexoficial.html` convive com `index.html` até a validação no aparelho; o build oficial troca a entrada depois.
- **Alternativas descartadas**: Big Bang.
- **Justificativa**: apetite balanced e regras fiscais críticas; rollback trivial.
- **Rastreabilidade**: `migration_strategy.md` § Decisão humana, `cutover_plan.md`.

## Honra ao paradigma escolhido

> Seção obrigatória quando há mudança de paradigma. Demonstra que a arquitetura honra a decisão de `paradigm_decision.md`.

- **Paradigma alvo**: procedural/imperativo (vanilla JS, sem framework OO) — gap **nenhum**.
- **Como a arquitetura honra esse paradigma**:
  - Fluxo explícito de dados: entrada (input/click/scan) → handler global (`data-act`) → ação/mutação de `state` → `salvarEstado()` → `render()`.
  - Sem interfaces/containers de DI nem eventos de domínio obrigatórios; funções puras ficam nos validadores.
  - Fronteiras são convenções de seção + contratos nomeados, não camadas formais.

## Bordas com o legado durante a migração

- Durante o Parallel Run, `HTML/index.html` (legado) e `HTML/indexoficial.html` (novo) coexistem no mesmo pacote.
- O APK oficial aponta para o novo; o antigo permanece instalável/restaurável via backup.
- `HTML/teste-*.html` e o menu de testes ficam fora do oficial.

## Notas

Não há fila, banco remoto ou serviço externo: os "componentes" são módulos lógicos dentro do mesmo arquivo. O diagrama representa dependências de chamada, não processos separados.
