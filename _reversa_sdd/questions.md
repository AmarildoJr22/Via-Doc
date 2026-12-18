# Perguntas para Validação — Via Documentos Metro Edition

> Gerado pelo Revisor em 2026-11-28 · **respondido por Junior em 2026-11-28** (modo chat).
> Legenda: ✅ Respondida (spec atualizada) · ⏳ Pendente (permanece 🔴).

---

## A. Notas Fiscais

## Pergunta 1 — ✅ Respondida

**Contexto:** Unit `notas-fiscais` — valor total e boletos usam `parseFloat(replace(',','.'))` (`HTML/index.html:2878`).
**Spec afetada:** [`_reversa_sdd/notas-fiscais/requirements.md`]
**Pergunta:** Regra de arredondamento do valor total e dos boletos?
**Impacto:** Define requisito de cálculo.
**Resposta:** **Não deve haver arredondamento.** Os valores exibidos são os valores reais dos totais e dos boletos. → 🟢

---

## Pergunta 2 — ✅ Respondida

**Contexto:** Unit `notas-fiscais` — CNPJ do emitente só formatado (`fmtCNPJ`, `:2076`).
**Spec afetada:** [`_reversa_sdd/notas-fiscais/requirements.md`]
**Pergunta:** CNPJ do emitente precisa ser validado (DV) ou só exibido?
**Resposta:** Apenas **exibido**, sem validação. → 🟢

---

## Pergunta 3 — ✅ Respondida

**Contexto:** Unit `notas-fiscais` — nota só entra em `notasSalvas` em envio OK (`:3580-3606`).
**Pergunta:** Salvar a nota no histórico mesmo em envio cancelado/falho?
**Resposta:** **Só salva em envio OK.** (comportamento atual confirmado) → 🟢

---

## Pergunta 4 — ✅ Respondida

**Contexto:** Unit `notas-fiscais` — `state.notaAtual` volátil.
**Pergunta:** Rascunho de nota persistente entre sessões?
**Resposta:** Rascunho persiste **até a conclusão do envio**. → 🟢

---

## B. Coletas

## Pergunta 5 — ✅ Respondida

**Contexto:** Unit `coletas` — `slice(-30)` (`:3698`).
**Pergunta:** Limite de 30 coletas é regra de negócio ou técnica? Exportar antes de descartar?
**Resposta:** **Sem limite de coletas.** Permitido exportar quantas vezes for necessário. Deve haver a opção **"Excluir Base de Dados"**. Por segurança, a base deve estar disponível, **a menos que o próprio usuário a exclua**. → 🟢

---

## Pergunta 6 — ✅ Respondida

**Contexto:** Unit `coletas` — modais de quantidade (`:2148-2173`).
**Pergunta:** Quantidades inteiras ou decimais? Mínimo/máximo?
**Resposta:** **Padrão inteiro**; decimais (peso) apenas se **configurado pelo usuário**, devendo informar — **"Estoque KG"**. → 🟢

---

## Pergunta 7 — ✅ Respondida

**Contexto:** Unit `coletas` — devolução só sugere fornecedor (`:3673-3691`).
**Pergunta:** Devolução deve exigir fornecedor?
**Resposta:** **Sim, deve exigir fornecedor.** → 🟢

---

## Pergunta 8 — ✅ Respondida

**Contexto:** Unit `coletas` — `conteudoArquivoCol` (`:1999-2010`).
**Pergunta:** O `.txt` deve seguir layout específico de ERP?
**Resposta:** Mantém o **atual** (`EAN13;qtd`). A **validade** deve ser exibida no **histórico, relatório** e, se necessário, em mensagens de acompanhamento da coleta — **não vai no arquivo**. → 🟢

---

## C. Histórico / Auditoria

## Pergunta 9 — ✅ Respondida

**Contexto:** Unit `historico` — tela somente-leitura (`:3326-3353`).
**Pergunta:** Permitir excluir registros?
**Resposta:** **Sim, deve permitir excluir registros.** → 🟢

---

## Pergunta 10 — ✅ Respondida

**Contexto:** Unit `historico` — sem exportação completa.
**Pergunta:** Exportação/backup do histórico completo?
**Resposta:** **Sim, deve haver exportação/backup do histórico completo.** → 🟢

---

## Pergunta 11 — ✅ Respondida

**Contexto:** Unit `historico` — sem busca/filtro; registro tem só `data`.
**Pergunta:** São necessários busca/filtro e trilha de auditoria (autor)?
**Resposta:** **Sim** — busca/filtro e trilha de auditoria com o **autor**, desde que **não aumentem muito o tamanho do app nem consumam muita memória**. → 🟢 (implementação leve, ver `historico/design.md`)

---

## D. PWA / Offline

## Pergunta 12 — ✅ Respondida

**Contexto:** Units `scanner-codigos`/`pwa-offline` — ZXing via CDN, não cacheado.
**Pergunta:** Cachear o ZXing para leitura por foto offline?
**Resposta:** Para uso offline deve ser implementado: **"Boletos-desc-br"** (código de barras de boleto), **JsQR** (QR e GTIN) e, se necessário, uma específica para a **chave DANFE** das notas. Essas funcionalidades devem atender ao botão **[ESCANEAR]**; a opção **[FOTO]** deve continuar — leitura de GTIN, código de barras de DANFE e boletos por foto, e as fotos devem ir para uma **pasta temporária** (para não sobrecarregar a galeria). Diferencial do app: oferecer as **duas opções** e cobrir aparelhos novos e antigos. → 🟢

---

## Pergunta 13 — ✅ Respondida (sugestão do Revisor)

**Contexto:** Unit `pwa-offline` — `CACHE_NAME` manual (`sw.js:2`), sem aviso de atualização.
**Pergunta:** Aviso de "nova versão" e política de invalidação de cache?
**Resposta:** "Sugira o mais adequado para esse caso." → **Proposta aceita como base (🟡, a confirmar na implementação):** versionar o cache por build + pré-cachear shell **e** libs de leitura + limpeza de caches antigos no `activate` + aviso "Nova versão disponível" via `onupdatefound`/`waiting`, atualizando só no `load`/ação do usuário (sem interromper coleta em andamento). Detalhe em `_reversa_sdd/pwa-offline/design.md`.

---

## E. Transversal / Configuração

## Pergunta 14 — ✅ Respondida

**Contexto:** Unit `configuracao-empresa` — `EMPRESAS` hardcoded (`:1488-1492`).
**Pergunta:** Empresas/filiais configuráveis fora do código?
**Resposta:** **Sim, devem ser configuráveis (fora do código).** → 🟢

---

## Pergunta 15 — ✅ Respondida

**Contexto:** Unit `configuracao-empresa` — sem múltiplos perfis.
**Pergunta:** Suportar múltiplos perfis/operadores?
**Resposta:** **Sim, deve suportar.** → 🟢

---

## Pergunta 16 — ✅ Respondida

**Contexto:** Lacuna L-4 — dados presos ao dispositivo.
**Pergunta:** Sincronizar entre aparelhos/filiais?
**Resposta:** **Inicialmente não.** No futuro haverá sincronização com **dashboard administrativo e gerencial**. Neste momento, o desafio é um **app 100% funcional e, se possível, offline**. → 🟢 (escopo definido)

---

## Pergunta 17 — ✅ Respondida

**Contexto:** Lacuna L-1 — sem git/testes/fonte original.
**Pergunta:** Existe fonte original além do `HTML/index.html`?
**Resposta:** Apenas o **HTML modificado por IA** (que adicionou o tema). Existe um **HTML primário** anterior; pode ser solicitado se necessário. → 🟢 (fonte disponível sob demanda)

---

## Resumo do processamento

- **17 de 17** perguntas respondidas.
- Reclassificações: **Q1–Q12, Q14–Q17 → 🟢**; **Q13 → 🟡** (proposta do Revisor).
- Specs atualizadas in-place: `notas-fiscais`, `coletas`, `historico`, `scanner-codigos`, `pwa-offline`, `configuracao-empresa`, `traceability/code-spec-matrix`.
