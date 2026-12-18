# PWA / Offline — Decisões

> Decisões arquiteturais extraídas do código (referência ao ADR 005).

## D-1 — Estratégia cache-first para o app shell

- **Decisão:** o service worker intercepta GET same-origin e serve do cache; só vai à rede em cache miss.
- **Racional (🟡 inferido):** app é usado em ambiente de loja com rede instável; priorizar disponibilidade e velocidade do shell.
- **Evidência:** `sw.js:10-24`.
- **Consequências:** abertura offline e instantânea; porém assets atualizados só chegam ao trocar o nome do cache.
- **Confiança:** 🟢 (estrutura) · 🟡 (motivação).

## D-2 — Registro condicional (fora do APK, apenas HTTP/S)

- **Decisão:** registrar o SW só quando não há `window.AndroidScanner` e o protocolo é HTTP(S).
- **Racional (🟡):** evitar conflito entre o SW e o scanner nativo / origem `file://` do APK.
- **Evidência:** `index.html:4167-4176`.
- **Consequências:** uma base única serve web e APK sem duplicar código; comportamento difere por ambiente.
- **Confiança:** 🟢.

## D-3 — Fallback SPA para `index.html`

- **Decisão:** quando a rede falha e não há cache do recurso, retornar o `index.html` cacheado.
- **Racional (🟡):** garantir que a navegação offline sempre resolva para o app shell.
- **Evidência:** `sw.js:23`.
- **Consequências:** navegação robusta offline; erros de rede podem mascarar 404 reais.
- **Confiança:** 🟢.

## D-4 — Recursos cross-origin (CDN ZXing) fora do cache

- **Decisão:** não cachear requisições de outro domínio.
- **Racional (🟡):** manter o cache do shell simples e restrito ao first-party.
- **Evidência:** `sw.js:13-14`.
- **Consequências:** simplicidade e menor risco de conteúdo obsoleto; leitura por foto falha offline (lacuna L-5).
- **Confiança:** 🟢/🟡.
