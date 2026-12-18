# C4 — Nível 2: Containers

> Gerado pelo **Architect** em 2026-11-28. Confiança: 🟢 CONFIRMADO.

```mermaid
C4Container
    title Via Documentos Metro Edition — Containers

    Person(gerente, "Gerente de filial", "Operador")

    Container_Boundary(device, "Dispositivo do usuário") {
        Container(browser, "Navegador / WebView", "Chrome Android / WebView", "Executa a SPA e as APIs do dispositivo")
        Container(spa, "Aplicação SPA", "HTML+CSS+JS single-file", "UI, regras de negócio, estado e render")
        Container(sw, "Service Worker", "JavaScript (sw.js)", "Cache-first do app shell; fallback offline")
        ContainerDb(ls, "localStorage", "Web Storage", "Estado completo em JSON (viaDocumentos_v12)")
        Container(icons, "Assets PWA", "PNG/SVG/WebManifest", "Ícones e manifesto de instalação")
    }

    System_Ext(whatsapp, "WhatsApp", "App de mensagens")
    System_Ext(cdn, "CDN jsdelivr/unpkg", "zxing-wasm 2.0.0")
    System_Ext(native, "Scanner nativo (APK)", "AndroidScanner/ViaNativeScanner")

    Rel(gerente, spa, "Interage", "touch/teclado")
    Rel(spa, ls, "Lê/grava estado", "JSON")
    Rel(spa, sw, "Registra", "serviceWorker.register")
    Rel(sw, browser, "Serve app shell do cache", "Cache API")
    Rel(spa, whatsapp, "Compartilha", "Web Share / wa.me")
    Rel(spa, cdn, "Carrega ZXing sob demanda", "HTTPS script")
    Rel(spa, native, "Solicita leitura", "Ponte JS")
    Rel(icons, spa, "Provê ícones/manifesto", "URLs")
```

**Observações:**
- O service worker só é registrado em `http(s)` e quando **não** há `AndroidScanner` (i.e., fora do APK).
- Não há container de servidor/banco: toda a lógica e os dados estão no dispositivo.
