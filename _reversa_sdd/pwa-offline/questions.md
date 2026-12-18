# PWA / Offline — Perguntas em Aberto

| # | Pergunta | Impacto | Origem |
|---|----------|---------|--------|
| Q-01 | O ZXing-WASM deve ser empacotado/cacheado para permitir leitura por foto offline? Hoje depende de CDN. | Falha offline na leitura por foto | `HTML/index.html:2174-2206` |
| Q-02 | Deve haver aviso de "nova versão disponível" ao usuário após deploy? Hoje não existe. | Usuário fica em versão antiga | `HTML/sw.js:2` |
| Q-03 | Qual a política de invalidação do cache (SLA de atualização)? Hoje é manual via `CACHE_NAME`. | Assets obsoletos | `HTML/sw.js:2,15-16` |
| Q-04 | O app deve funcionar plenamente em `file://` (fora do APK)? Hoje o SW não registra nesse contexto. | Portabilidade | `HTML/index.html:4169` |
| Q-05 | O `manifest.webmanifest` deve declarar screenshots/shortcuts ou outros campos de instalação? | Qualidade da instalação | `HTML/manifest.webmanifest` |
