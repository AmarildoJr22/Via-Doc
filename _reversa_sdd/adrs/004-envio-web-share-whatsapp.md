# ADR 004 — Envio por Web Share API com fallback WhatsApp + download

- **Status:** Aceito (retroativo)
- **Data:** 2026-11-28 (reconstruído)
- **Confiança:** 🟢 CONFIRMADO · 🟡 INFERIDO (motivação)

## Contexto

Os registros (notas, coletas) precisam sair do aparelho para o responsável, sem backend, e o canal real usado pela operação é o WhatsApp. O arquivo `.txt` da coleta é parte do entregável.

## Decisão

Usar `navigator.share` (com `files` quando `canShare` permitir) como caminho principal; se indisponível ou falhar, **baixar** o `.txt` e abrir `https://wa.me/<numero>?text=<mensagem>`.

## Alternativas consideradas

| Alternativa | Prós | Contras |
|-------------|------|---------|
| API oficial do WhatsApp Business | Integração formal | Exige backend, tokens, custo |
| E-mail (`mailto:`) | Simples | Menos usado na operação; anexo limitado |
| Clipboard apenas | Zero dependência | Usuário precisa colar manualmente |
| Web Share + fallback (escolhido) | Nativo no Android; cobre desktop; sem backend | Depende do suporte do navegador; fallback exige ação do usuário |

## Consequências

**Positivas:** integração com o app de mensagens nativo; anexo do arquivo quando suportado; funciona sem servidor.
**Negativas:** comportamento varia por navegador; `wa.me` abre o WhatsApp mas exige toque em "enviar"; sem confirmação real de entrega; número precisa estar no cadastro.
**Dívida:** registrar/confirmar entrega; suportar múltiplos destinatários; considerar API oficial se a operação exigir rastreio.
