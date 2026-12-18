# Dependências — Via Documentos Metro Edition (HTML/PWA)

> Gerado pelo **Scout** em 2026-11-28. Confiança: 🟢 CONFIRMADO.

## Resumo

**Não há dependências locais.** O projeto não possui `package.json`, `node_modules`, nem qualquer gerenciador de pacotes. É uma aplicação de arquivo único, sem build step.

## Dependências de plataforma (navegador)

| Tecnologia | Papel | Requisito |
|------------|-------|-----------|
| `localStorage` | Persistência de estado | Presente em todos os navegadores modernos |
| Service Worker API | Cache offline do app shell | HTTPS obrigatório |
| Web App Manifest | Instalação como PWA | HTTPS |
| `navigator.mediaDevices.getUserMedia` | Câmera para scanner em tempo real | HTTPS + permissão |
| `BarcodeDetector` | Decodificação nativa de código de barras | Chrome/Edge Android; **ausente em Safari/Firefox** 🟡 |
| Web Share API (`navigator.share`, `canShare` com `files`) | Compartilhamento com anexo | Chrome Android; degrada para fallback |
| File/Blob/URL.createObjectURL | Download de arquivos .txt | Universal |

## Dependências externas carregadas em runtime (CDN)

| Biblioteca | Versão | Fonte | Quando carrega |
|------------|--------|-------|----------------|
| `zxing-wasm` (IIFE reader) | 2.0.0 | `https://cdn.jsdelivr.net/npm/zxing-wasm@2.0.0/dist/iife/reader/index.js` (fallback: `unpkg.com`) | Sob demanda, apenas na decodificação de **foto** de código de barras (quando não há ponte nativa) |

⚠️ **Risco offline:** o ZXing-WASM vem de CDN pública e **não** está no cache do service worker (`APP_SHELL` só cobre `./`, `index.html`, `manifest`, ícones). Em modo offline, a decodificação por foto falha silenciosamente (resolve `null` e cai para digitação manual). 🟡 INFERIDO a partir do código do `sw.js` + `carregarZXing()`.

## Ponte nativa (opcional, quando embutido em APK/WebView)

| Interface | Direção | Função |
|-----------|---------|--------|
| `window.AndroidScanner` | Detecção de presença | Se existir, registro do service worker é **pulado** |
| `window.ViaNativeScanner.onScan/onClosed/onError` | Nativo → JS | Callback do scanner nativo do APK |

## Versões de dependências críticas

Nenhuma versão local para gerenciar. A única versão pinada é `zxing-wasm@2.0.0` (hardcoded nas URLs de CDN).
