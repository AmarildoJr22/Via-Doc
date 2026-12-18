# PWA / Offline — Casos Extremos

| # | Cenário | Comportamento esperado | Evidência | Confiança |
|---|---------|------------------------|-----------|-----------|
| EC-01 | App dentro do APK (`window.AndroidScanner`) | Service worker **não** é registrado | `HTML/index.html:4169` | 🟢 |
| EC-02 | Página aberta via `file://`/`content://` | Registro pulado (protocolo não HTTP) | `HTML/index.html:4169` | 🟢 |
| EC-03 | Navegador sem `serviceWorker` | Registro pulado (`'serviceWorker' in navigator`) | `HTML/index.html:4169` | 🟢 |
| EC-04 | Falha no `register` | Apenas `console.warn`; app continua online | `HTML/index.html:4171-4173` | 🟢 |
| EC-05 | Requisição GET cross-origin (CDN ZXing) | Não interceptada; vai para a rede | `HTML/sw.js:13-14` | 🟢 |
| EC-06 | Requisição não-GET (POST etc.) | Não interceptada | `HTML/sw.js:11` | 🟢 |
| EC-07 | Network falha e recurso ausente no cache | Fallback para `./index.html` cacheado | `HTML/sw.js:23` | 🟢 |
| EC-08 | Novo deploy do shell | `activate` deleta caches com nome ≠ atual | `HTML/sw.js:7-9` | 🟢 |
| EC-09 | Primeira visita offline | Shell ainda não cacheado → app não abre (esperado) | `HTML/sw.js:4-6` | 🟢 |
| EC-10 | Leitura por foto offline | ZXing (CDN) não cacheado → decodificação falha | `HTML/index.html:2174-2206` | 🟢 |
| EC-11 | Recurso same-origin atualizado no servidor | Cache-first serve versão antiga até trocar `CACHE_NAME` | `HTML/sw.js:15-16` | 🟢 |
| EC-12 | Cache antigo de versão anterior presente | Removido na ativação (`cacheNames !== CACHE_NAME`) | `HTML/sw.js:7-9` | 🟢 |
