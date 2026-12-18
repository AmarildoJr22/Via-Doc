# Inventário — Via Documentos Metro Edition (HTML/PWA)

> Gerado pelo **Scout** em 2026-11-28. Confiança: 🟢 CONFIRMADO (extraído diretamente dos arquivos).

## Visão geral

Aplicação web de **gestão local de notas fiscais, boletos e coleta de produtos** (inventário, devolução, validade), distribuída como **PWA single-file** com tema visual "Metro / Windows Phone 8". É a versão HTML de um projeto-fonte Android (APK) — o pacote analisado contém apenas a distribuição web.

- **Arquitetura:** SPA monolítica em arquivo único (`index.html`, ~178 KB) — CSS e JS embutidos, zero build step, zero dependências instaladas localmente.
- **Persistência:** `localStorage` (chave `viaDocumentos_v12`, com migração de `v11`/`v10`).
- **Offline:** service worker com cache do app shell (cache-first).
- **Integração nativa:** ponte `window.AndroidScanner` (APK) e `window.ViaNativeScanner` (WebView wrapper) — detectadas e opcionais.

## Estrutura de pastas

```
Via_Documentos_Metro_Edition_HTML_PWA_Pacote/
├── HTML/                        # raiz de deploy (hospedar em HTTPS)
│   ├── index.html               # aplicação completa (HTML+CSS+JS) — 178.135 bytes
│   ├── manifest.webmanifest     # manifesto PWA (standalone, portrait, pt-BR)
│   ├── sw.js                    # service worker (app shell offline)
│   ├── icon.svg                 # ícone vetorial
│   ├── icon-192.png             # ícone PWA 192px
│   ├── icon-512.png             # ícone PWA 512px
│   └── LEIA-ME.md               # instruções de hospedagem/instalação PWA
└── .reversa/                    # (gerado pelo Reversa)
```

**Total de arquivos do projeto:** 7 (excluindo `.reversa`).

## Linguagens (contagem)

| Linguagem | Extensões | Arquivos | Observação |
|-----------|-----------|----------|------------|
| HTML | `.html` | 1 | Contém CSS (~1.470 linhas) e JS (~2.680 linhas) embutidos |
| JavaScript | `.js` | 1 | `sw.js` (service worker, 25 linhas) |
| Manifesto Web | `.webmanifest` | 1 | JSON do PWA |
| SVG | `.svg` | 1 | Ícone |
| PNG | `.png` | 2 | Ícones binários |
| Markdown | `.md` | 1 | Documentação de deploy |

**Linguagem primária:** JavaScript (ES5-style, IIFE, `'use strict'`), embutido em HTML.

## Pontos de entrada

| Arquivo | Tipo | Descrição |
|---------|------|-----------|
| `HTML/index.html` | app_entry | Único ponto de entrada; boot via `inicializar()` no script inline (linha ~4132) |
| `HTML/sw.js` | service_worker | Registro condicional (linha ~4169): apenas se `'serviceWorker' in navigator`, protocolo `http(s)` e **sem** `window.AndroidScanner` |
| `HTML/manifest.webmanifest` | pwa_manifest | `start_url: ./index.html`, `display: standalone` |

## Configuração

- Sem `package.json`, sem gerenciador de pacotes, sem build, sem CI/CD, sem Docker, sem `.env`.
- Configuração de deploy é manual: hospedar a pasta `HTML/` em HTTPS (ver `LEIA-ME.md`).

## Módulos funcionais identificados (dentro do `index.html`)

Organizados por seções de código (comentários de seção + funções):

1. **Tema/UI Metro** — CSS custom properties, temas dark/light (`aplicarTema`), ícones SVG geométricos (`iconSVG`).
2. **Estado & persistência** — `estadoDefault()`, `carregarEstado()` (migração v10→v11→v12), `salvarEstado()`/`salvarImediato()` em `localStorage`.
3. **Empresas & cadastro** — 3 empresas fixas (`EMPRESAS`), campos filial/gerente/WhatsApp.
4. **Notas fiscais (wizard 3 passos)** — chave NFe (validação de 44 dígitos), fornecedor/valor, boletos (validação de linha digitável + fator de vencimento), revisão, envio.
5. **Coletas (3 tipos)** — `inventario`, `devolucao`, `validade` (`TIPOS_ITEM`); wizard com stepper, itens de catálogo, lançamentos múltiplos, soma, revisão, envio.
6. **Catálogo de produtos** — seed de exemplo, importação de arquivo texto (código 13 dígitos + descrição, ISO-8859-1), busca/limite de render.
7. **Scanner de códigos** — 3 rotas: (a) `BarcodeDetector` nativo do navegador + `getUserMedia` com flash e multi-read; (b) ZXing-WASM carregado de CDN (jsdelivr → unpkg fallback) para decodificar **foto**; (c) scanner **nativo** via ponte `window.ViaNativeScanner` / `AndroidScanner` (APK).
8. **Compartilhamento** — Web Share API (com anexo de arquivo .txt), fallback download Blob + deep link `wa.me` (WhatsApp).
9. **Histórico** — coletas salvas e notas salvas, com exportação/compartilhamento.
10. **Utilidades** — formatação (data, moeda, CNPJ), validadores (NFe, boleto), protocolos `VD-*`, toasts, modais, drawers, áudio beep, undo (Ctrl+Z).
11. **Tratamento de falha de boot** — painel de erro com restauração de dados de exemplo.

## Integrações externas

| Integração | Tipo | Evidência |
|------------|------|-----------|
| `cdn.jsdelivr.net` / `unpkg.com` | CDN (ZXing-WASM 2.0.0, sob demanda) | `index.html` linhas 2178–2181 |
| `wa.me` | Deep link WhatsApp (envio de notas/coletas) | linha 2094 |
| Web Share API | `navigator.share` / `canShare` | linhas 2112–2145 |
| BarcodeDetector API | Detecção nativa de barcode | linhas 2320, 2361 |
| getUserMedia | Câmera do navegador | linha 2399 |
| `AndroidScanner` / `ViaNativeScanner` | Ponte nativa Android (quando embutido em WebView/APK) | linhas 2279–2296, 4169 |

**Banco de dados:** ausente — persistência exclusivamente em `localStorage` do navegador. Sem DDL/migrations/ORM.

**Testes:** ausentes — nenhum arquivo de teste, nenhum framework de teste.

## Observações de deploy (do LEIA-ME)

- Câmera exige contexto seguro: **HTTPS** (ou origem local autorizada); `file://` e `content://` não funcionam de forma confiável.
- `BarcodeDetector` não existe em todos os navegadores — nesses casos, usar o APK do projeto-fonte Android.
- Primeira abertura exige internet para o service worker armazenar o shell; depois funciona offline (exceto ZXing-WASM, que vem de CDN).

## Sugestão de organização das specs

- **Granularidade sugerida:** `feature` (fallback)
- **Razão:** aplicação single-file sem pastas de domínio, sem roteamento de servidor e sem specs BDD; os limites naturais são as features embutidas no JS (notas, coletas, catálogo, scanner, histórico).
- **Features identificadas:** `notas-fiscais`, `coletas` (inventario/devolucao/validade), `catalogo-produtos`, `scanner-codigos`, `compartilhamento-whatsapp`, `configuracao-empresa`, `historico`, `pwa-offline`.
