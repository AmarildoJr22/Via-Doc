# Compartilhamento / WhatsApp — Design Técnico

## Interface

| Símbolo | Assinatura | Retorno | Observação |
|---------|-----------|---------|------------|
| `linkWhatsApp` | `(texto: string)` | `string` | `https://wa.me/<dígitos>?text=...` |
| `baixarArquivo` | `(nome, conteudo, mime?)` | `boolean` | Blob + `<a download>` |
| `compartilharComAnexo` | `(texto, nome, conteudo, onDone)` | `void` | Share c/ arquivo → planoB |
| `planoB` | `(texto, nome, conteudo, onDone)` | `void` | Download + `wa.me` |
| `enviarNota` | `(texto, onDone)` | `void` | Share texto → `wa.me` |
| `copiarTexto` / `copiarFallback` | `(txt)` | `void` | Clipboard API + fallback |

## Fluxo Principal

1. A coleta prepara `envioAtual` (texto, nome, conteúdo) ao entrar na revisão.
2. `ACOES['coleta-enviar']` (3716) chama `compartilharComAnexo`.
3. `compartilharComAnexo` (2108): cria `File` do conteúdo; se `canShare({files})`, chama `navigator.share` com arquivo.
4. Sucesso → `onDone({ok:true, via:'anexo'})`; `AbortError` → `onDone({cancelado:true})`; erro → `planoB`.
5. `planoB` (2125): baixa `.txt` e `location.href = linkWhatsApp(texto)`.
6. Nota: `enviarNota` (2131) usa `navigator.share({text})` ou `wa.me`.

## Fluxos Alternativos

- **Sem `navigator.share`:** `planoB` imediato.
- **`canShare` falso:** `planoB`.
- **Exceção no `share`:** `planoB`.
- **Clipboard indisponível:** `copiarFallback` via `execCommand` (3912).

## Dependências

- **Mensagens** — `msgNota`/`msgDevolucao`/`msgValidade`.
- **Coletas/Notas** — consumidores.
- **Navegador** — Web Share, Clipboard, Blob.

## Decisões de Design Identificadas

| Decisão | Evidência no código | Confiança |
|---------|---------------------|-----------|
| Sem backend; entrega via share/deep link (ver ADR 004) | 2108-2146 | 🟢 |
| Fallback em cascata com `onDone` unificado | 2108-2130 | 🟢 |
| Anexo `.txt` apenas para coletas | 2108, 2131 | 🟢 |
| Número do WhatsApp só com dígitos | 2093 | 🟢 |

## Estado Interno

`state.whatsapp`, `state.resultadoEnvio`, `envioAtual` (transitório: `{tipo, texto, nome, conteudo}`).

## Observabilidade

- `toast` de sucesso/erro; `resultadoEnvio` exibido na tela de enviado.

## Riscos e Lacunas

- 🔴 Sem confirmação real de entrega (não há callback do WhatsApp).
- 🟡 `wa.me` depende de o app do WhatsApp estar instalado.
- 🟡 Sem suporte a múltiplos destinatários.
