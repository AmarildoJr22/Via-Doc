# ADR 005 — PWA offline com service worker cache-first

- **Status:** Aceito (retroativo)
- **Data:** 2026-11-28 (reconstruído)
- **Confiança:** 🟢 CONFIRMADO · 🟡 INFERIDO (motivação)

## Contexto

O uso acontece em loja, com rede instável ou ausente. O app deve abrir mesmo offline e poder ser instalado na tela inicial, sem loja de aplicativos.

## Decisão

Distribuir como PWA: `manifest.webmanifest` (standalone, portrait, tema preto) + `sw.js` com **cache-first** para o app shell (`./`, `index.html`, manifest e ícones), interceptando apenas GET same-origin. Falha de rede cai no `index.html` cacheado.

## Alternativas consideradas

| Alternativa | Prós | Contras |
|-------------|------|---------|
| Só app nativo (APK) | Controle total | Exige instalação por fora; sem versão web |
| Cache network-first | Conteúdo sempre fresco | Offline lento/frágil |
| Cache-first (escolhido) | Abertura instantânea, offline garantido | Pode servir versão antiga até o cache renovar |
| Sem PWA (só online) | Simples | Inútil sem rede na loja |

## Consequências

**Positivas:** abertura offline; instalação na tela inicial; atualização do cache em background.
**Negativas:** versões antigas podem persistir até o próximo fetch; ZXing-WASM (CDN externo) **não** é cacheado, então a leitura por foto não funciona offline; sem versionamento explícito de release além do nome do cache.
**Dívida:** estratégia de atualização (stale-while-revalidate) e aviso de nova versão; cache local do ZXing se offline com foto for requisito.
