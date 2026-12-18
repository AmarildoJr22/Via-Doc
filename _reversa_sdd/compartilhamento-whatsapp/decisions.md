# Compartilhamento / WhatsApp — Decisões

> Decisões arquiteturais extraídas do código (referência ao ADR 004).

## D-1 — Entrega sem backend via Web Share + deep link

- **Decisão:** usar `navigator.share` (com arquivo quando suportado) e `wa.me` como fallback; sem servidor.
- **Racional (🟡):** operação usa WhatsApp; não há infraestrutura para API oficial.
- **Evidência:** `HTML/index.html:2108-2146`.
- **Consequências:** integração natural, mas sem confirmação de entrega; comportamento varia por navegador.
- **Confiança:** 🟢/🟡.

## D-2 — Anexo `.txt` apenas para coletas

- **Decisão:** coletas compartilham o arquivo de dados; notas enviam apenas texto.
- **Racional (🟡):** a coleta é consumida em planilha/sistema; a nota é só informativa.
- **Evidência:** `HTML/index.html:2108` vs `2131`.
- **Consequências:** formato `.txt` vira contrato de integração (ver unit `coletas`).
- **Confiança:** 🟢/🟡.

## D-3 — Callback único `onDone` com estado de resultado

- **Decisão:** todas as rotas de envio convergem em `onDone({ok|via|cancelado|baixou})`.
- **Racional (🟡):** unificar tratamento de sucesso/erro/cancelamento.
- **Evidência:** `HTML/index.html:2108-2130, 3716-3731`.
- **Consequências:** fluxo previsível; `resultadoEnvio` dirigido por esse callback.
- **Confiança:** 🟢.
