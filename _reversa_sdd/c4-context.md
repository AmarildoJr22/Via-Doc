# C4 — Nível 1: Contexto

> Gerado pelo **Architect** em 2026-11-28. Confiança: 🟢 CONFIRMADO.

```mermaid
C4Context
    title Via Documentos Metro Edition — Contexto

    Person(gerente, "Gerente de filial", "Operador do app no celular; registra notas, boletos e coletas")
    System(via, "Via Documentos (PWA)", "SPA offline que registra notas fiscais, boletos e coletas e compartilha resultados")

    System_Ext(whatsapp, "WhatsApp", "Canal de envio das mensagens e arquivos .txt")
    System_Ext(cdn, "CDN (jsdelivr/unpkg)", "Fornece zxing-wasm sob demanda para leitura por foto")
    System_Ext(apk, "APK Android (WebView)", "Wrapper nativo opcional com scanner de hardware")
    System_Ext(storage, "localStorage do navegador", "Persistência local dos dados")

    Rel(gerente, via, "Usa no celular")
    Rel(via, whatsapp, "Envia texto e arquivo .txt", "wa.me / Web Share")
    Rel(via, cdn, "Baixa zxing-wasm", "HTTPS")
    Rel(via, storage, "Lê/grava estado", "JSON")
    Rel(apk, via, "Injeta ViaNativeScanner", "Ponte JS")
```

**Personas:** gerente de filial (único ator).
**Sistemas externos:** WhatsApp, CDN do ZXing, APK/WebView, armazenamento local.
