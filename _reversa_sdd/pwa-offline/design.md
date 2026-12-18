# PWA / Offline — Design Técnico

## Interface

| Símbolo | Local | Descrição |
|---------|-------|-----------|
| `CACHE_NAME` | `sw.js:2` | `via-documentos-metro-shell-v1` |
| `APP_SHELL` | `sw.js:3` | `['./','./index.html','./manifest.webmanifest','./icon-192.png','./icon-512.png']` |
| `install` | `sw.js:4-6` | `cache.addAll(APP_SHELL)` + `skipWaiting` |
| `activate` | `sw.js:7-9` | Deleta caches ≠ atual + `clients.claim` |
| `fetch` | `sw.js:10-24` | Cache-first same-origin; fallback `index.html` |
| Registro | `index.html:4167-4176` | Condicional no `load` |

## Fluxo Principal

1. Página carrega; no evento `load`, se aplicável, `navigator.serviceWorker.register('./sw.js')`.
2. SW `install`: abre cache e `addAll(APP_SHELL)`; `skipWaiting`.
3. SW `activate`: remove caches antigos; `clients.claim`.
4. `fetch` (GET same-origin): `caches.match` → se hit, retorna; senão `fetch` e `cache.put` da cópia; erro → `caches.match('./index.html')`.

## Manifesto

| Campo | Valor |
|-------|-------|
| `id` / `start_url` | `./index.html` |
| `scope` | `./` |
| `display` | `standalone` |
| `orientation` | `portrait` |
| `background_color` / `theme_color` | `#000000` |
| `lang` | `pt-BR` |
| ícones | 192/512 PNG `any maskable` |

## Fluxos Alternativos

- **Dentro do APK:** `window.AndroidScanner` presente → registro pulado (4169).
- **Não-HTTP(S):** `file://`/`content://` não registra (regex de protocolo).
- **Erro de registro:** `console.warn` (4171-4173).
- **Requisição cross-origin:** ignorada pelo SW (não interceptada).

## Política de atualização de cache (revisão Q13 — proposta)

Decisão sugerida pelo Revisor (aguarda confirmação → 🟡):

1. **Versionar o cache** por build: `CACHE_NAME = 'via-documentos-metro-shell-v<versão>'` (já há o padrão `-v1`).
2. No `install`, pré-cachear o shell **+ as libs de leitura offline** (Boletos-desc-br, JsQR, DANFE) para garantir o RF-07.
3. Em `activate`, manter a limpeza de caches antigos (já implementada, `sw.js:7-9`).
4. **Aviso de nova versão:** usar `registration.onupdatefound` + `installing.statechange` → quando houver `waiting`, exibir um `toast`/banner "Nova versão disponível — toque para atualizar" que envia `SKIP_WAITING` ao SW e recarrega.
5. **Não** forçar atualização automática durante uso (evita perder coleta em andamento); atualizar só no `load`/ação do usuário.

Justificativa: mantém offline confiável (cache-first), corrige a lacuna do ZXing (G-M1) e evita a armadilha de serviço de versão antiga presa em cache.

## Dependências

- **Navegador** — Service Worker API, Cache API, Web App Manifest.
- **Assets** — `index.html`, `manifest.webmanifest`, ícones.

## Decisões de Design Identificadas

| Decisão | Evidência no código | Confiança |
|---------|---------------------|-----------|
| Cache-first do app shell (ver ADR 005) | `sw.js:15-16` | 🟢 |
| Registro condicional (fora do APK) | `index.html:4169` | 🟢 |
| Fallback SPA para `index.html` | `sw.js:23` | 🟢 |
| CDN externa fora do cache | `sw.js:13-14` | 🟢 |

## Estado Interno

Cache do navegador (`CacheStorage`); não toca no `state` da aplicação.

## Observabilidade

- `console.warn` no falha de registro; sem telemetria.

## Riscos e Lacunas

- 🔴 ZXing-WASM não é cacheado → leitura por foto offline falha.
- 🟡 Versão do cache manual (renomear `CACHE_NAME` a cada release).
- 🟡 Sem aviso de nova versão ao usuário.
