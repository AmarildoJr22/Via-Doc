# Compartilhamento / WhatsApp — Tarefas de Implementação

## Pré-requisitos
- [ ] Mensagens (`msgNota`/`msgDevolucao`/`msgValidade`) disponíveis
- [ ] `nomeArquivoColeta`/`conteudoArquivoCol` disponíveis

## Tarefas

- [ ] T-01, Implementar `linkWhatsApp`
  - Origem no legado: `HTML/index.html:2092-2095`
  - Critério de pronto: link com dígitos do cadastro e texto URL-encoded
  - Confiança: 🟢

- [ ] T-02, Implementar `baixarArquivo` (Blob + revoke)
  - Origem no legado: `HTML/index.html:2097-2107`
  - Critério de pronto: arquivo baixado; URL revogada após 1.5s
  - Confiança: 🟢

- [ ] T-03, Implementar `compartilharComAnexo` (share c/ arquivo → planoB)
  - Origem no legado: `HTML/index.html:2108-2124`
  - Critério de pronto: `canShare` decide; AbortError tratado
  - Confiança: 🟢

- [ ] T-04, Implementar `planoB` (download + `wa.me`)
  - Origem no legado: `HTML/index.html:2125-2130`
  - Critério de pronto: baixa e abre WhatsApp
  - Confiança: 🟢

- [ ] T-05, Implementar `enviarNota` (share texto → `wa.me`)
  - Origem no legado: `HTML/index.html:2131-2146`
  - Critério de pronto: envia texto ou abre WhatsApp
  - Confiança: 🟢

- [ ] T-06, Implementar `copiarTexto`/`copiarFallback`
  - Origem no legado: `HTML/index.html:3906-3953`
  - Critério de pronto: copia via Clipboard API com fallback
  - Confiança: 🟢

- [ ] T-07, Integrar resultado ao fluxo (`resultadoEnvio`, histórico)
  - Origem no legado: `HTML/index.html:3716-3731`
  - Critério de pronto: sucesso salva; cancelado não salva
  - Confiança: 🟢

## Tarefas de Teste

- [ ] TT-01, Share com anexo entrega texto + arquivo
- [ ] TT-02, Fallback baixa `.txt` e abre `wa.me`
- [ ] TT-03, Cancelamento não salva no histórico
- [ ] TT-04, Sem número cadastrado abre `wa.me/?text=`
- [ ] TT-05, Copiar texto funciona com e sem Clipboard API

## Tarefas de Migração de Dados (se aplicável)
- n/a

## Ordem Sugerida
1. T-01..T-02 (primitivas)
2. T-03..T-05 (envio)
3. T-06..T-07 (copiar e integrar)

## Lacunas Pendentes (🔴)
- Confirmar entrega (sem callback do WhatsApp)?
- Suportar múltiplos destinatários / grupo?
