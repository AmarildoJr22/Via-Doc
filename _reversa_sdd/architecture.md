# Arquitetura — Via Documentos Metro Edition

> Gerado pelo **Architect** em 2026-11-28. Nível: **detalhado**. Confiança: 🟢 CONFIRMADO (estrutura) · 🟡 INFERIDO (motivações).

## 1. Visão geral

Aplicação **web client-side pura** (SPA single-file) distribuída como **PWA**, sem servidor de aplicação, sem banco de dados e sem autenticação. Toda a lógica de negócio roda no navegador; o estado é persistido em `localStorage`; o resultado operacional é compartilhado via Web Share API/WhatsApp ou baixado como arquivo.

```
┌───────────────────────────────────────────────────────────────┐
│  Navegador móvel (Chrome Android) / WebView do APK            │
│                                                               │
│  index.html  ──  UI (CSS Metro) + Lógica (JS IIFE)            │
│      │                                                        │
│      ├── localStorage (viaDocumentos_v12)                     │
│      ├── Service Worker (sw.js, cache-first)                  │
│      ├── getUserMedia + BarcodeDetector (câmera)              │
│      ├── ZXing-WASM via CDN (foto)                            │
│      └── Ponte nativa ViaNativeScanner (APK)                  │
└───────────────────────────────────────────────────────────────┘
        │                                   │
        ▼                                   ▼
  cdn.jsdelivr.net / unpkg.com         wa.me (WhatsApp) / Web Share
```

## 2. Estilo arquitetural

| Aspecto | Decisão |
|---------|---------|
| Estilo | Monólito client-side, arquivo único, sem camadas formais |
| Renderização | Templates de string HTML + `innerHTML`, re-render global (`render()`) |
| Eventos | Delegação global por `data-act` (`handleClick`/`handleInput`/`handleChange`/`handleKeydown`) |
| Estado | Objeto `state` único, serializado em `localStorage` |
| Navegação | Máquina de estados própria (`state.tela` + passos de wizard), sem roteador |
| Persistência | `localStorage` (chave única, migração v10→v11→v12) |
| Offline | Service worker cache-first do app shell |
| UI | Design system Metro (tokens CSS, temas dark/light) |

## 3. Camadas lógicas (implícitas)

1. **Apresentação** — CSS tokens/tema, `render*()` por tela, topbar, modais/drawers/toasts.
2. **Controle** — mapa `ACOES` (67 ações), handlers de evento, navegação (`voltar`, `getAnterior`).
3. **Domínio** — validadores (NFe, boleto), cálculos (soma, unidades, fator de vencimento), mensagens formatadas.
4. **Infraestrutura** — persistência (`carregarEstado`/`salvarEstado`), scanner (3 rotas), envio (share/wa.me/download), PWA.

> 🟡 Inferido: a separação existe por convenção de seções/comentários no arquivo, não por módulos físicos.

## 4. Fluxo de dados (resumo)

```
Entrada do usuário (input/click/scan)
  → handler global (data-act)
    → ação (ACOES[...]) ou mutação de state
      → salvarEstado() (JSON → localStorage)
        → render() (template → innerHTML)
```

## 5. Integrações externas

| Integração | Protocolo/Formato | Direção | Obrigatória? |
|------------|-------------------|---------|--------------|
| `cdn.jsdelivr.net` / `unpkg.com` (zxing-wasm 2.0.0) | HTTPS, script IIFE | Entrada | Não (só foto de código) |
| `wa.me` | HTTPS deep link, texto URL-encoded | Saída | Não (fallback) |
| Web Share API | API do navegador, texto/arquivos | Saída | Não (fallback) |
| BarcodeDetector + getUserMedia | APIs do navegador | Entrada | Não (fallback manual) |
| `ViaNativeScanner` / `AndroidScanner` | Ponte JS↔nativo (WebView) | Bidirecional | Não (só APK) |
| Service Worker Cache API | API do navegador | Interno | Não (progressivo) |

## 6. Dívidas técnicas

| # | Dívida | Impacto | Severidade |
|---|--------|---------|------------|
| D-1 | Arquivo único ~178 KB, sem modularização | Manutenção/regressão | Alta |
| D-2 | Zero testes automatizados | Regras críticas (DV NFe/boleto) sem rede de segurança | Alta |
| D-3 | `innerHTML` com concatenação de strings | Risco de XSS se dados externos não escaparem (há `esc()`, mas uso manual) | Média |
| D-4 | Estado global mutável + re-render total | Performance em listas grandes; acoplamento | Média |
| D-5 | ZXing-WASM depende de CDN e não é cacheado | Leitura por foto falha offline | Média |
| D-6 | `localStorage` sem backup/export completo | Perda de dados ao limpar navegador | Alta |
| D-7 | Empresas/filiais hardcoded | Manutenção exige editar código | Baixa |
| D-8 | Sem RBAC/auditoria | Risco operacional | Média |
| D-9 | Undo de 1 nível apenas | Perda de ações em sequência | Baixa |
| D-10 | Histórico descarta >30 coletas silenciosamente | Perda de registros | Média |

## 7. Pontos fortes

- **Offline-first real** para o app shell (abre sem rede).
- **Degradação graciosa** no scanner (3 rotas + manual).
- **Validações de domínio corretas** (módulo 10/11, NFe, FEBRABAN).
- **Deploy trivial** (host estático HTTPS).
- **Identidade visual** consistente e leve.

## 8. Deployment

Não há Dockerfile, docker-compose ou config de cloud no projeto → `deployment.md` **não gerado** (conforme regra do nível detalhado). O deploy é manual: hospedar a pasta `HTML/` em um host estático **HTTPS** (obrigatório para câmera e service worker). Ver `LEIA-ME.md`.
