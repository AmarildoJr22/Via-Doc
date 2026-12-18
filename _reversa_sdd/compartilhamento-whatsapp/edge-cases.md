# Compartilhamento / WhatsApp — Casos Extremos

| # | Cenário | Comportamento esperado | Evidência | Confiança |
|---|---------|------------------------|-----------|-----------|
| EC-01 | Dispositivo sem `navigator.share` | `planoB`: baixa `.txt` e abre `wa.me` | `HTML/index.html:2133-2145` | 🟢 |
| EC-02 | `canShare({files})` falso | `planoB` | `HTML/index.html:2112-2123` | 🟢 |
| EC-03 | Usuário cancela o share | `AbortError` → `onDone({cancelado:true})` | `HTML/index.html:2119` | 🟢 |
| EC-04 | `navigator.share` lança exceção síncrona | `planoB` | `HTML/index.html:2116` | 🟢 |
| EC-05 | WhatsApp não cadastrado | `wa.me/?text=` (usuário escolhe contato) | `HTML/index.html:2093` | 🟢 |
| EC-06 | Baixar arquivo falha (Blob indisponível) | `baixarArquivo` retorna false; envia mesmo assim | `HTML/index.html:2126-2129` | 🟢 |
| EC-07 | Clipboard API indisponível | `copiarFallback` via `execCommand` | `HTML/index.html:3912` | 🟢 |
| EC-08 | URL de download não revogada | Revogada após 1.5s | `HTML/index.html:2104` | 🟢 |
| EC-09 | Nota com share cancelado | Não salva; usuário permanece na revisão | `HTML/index.html:2136-2140` | 🟢 |
