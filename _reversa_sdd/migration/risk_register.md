---
schemaVersion: 1
generatedAt: 2026-12-13T20:45:00-03:00
reversa:
  version: "desconhecida"
kind: risk_register
producedBy: strategist
hash: "sha256:7215b73c3b8f191f77685aefb36c13f3390d20354da0dffb096978bdd93f41f7"
---

# Risk Register

> Registro de riscos da migração com probabilidade, impacto, mitigação e responsável.

## Riscos

### RISK-001
- **Descrição**: regressão funcional ao promover a cópia E r8 como Via Doc oficial.
- **Categoria**: técnico
- **Probabilidade**: média
- **Impacto**: alto
- **Severidade combinada**: alta
- **Trigger / sinal de alerta**: módulo que funcionava na E deixa de funcionar no `indexoficial.html`; teste de paridade falhando.
- **Mitigação**: Parallel Run curto com as fixtures e validação no aparelho; rodar `tests/validadores.test.js` e `tests/produto-catalogo.test.js` a cada edição; diff byte a byte entre E e o oficial antes de buildar.
- **Plano de contingência**: manter `index.html` e o APK anterior; reverter a entrada do build.
- **Owner**: Junior (usuário/validador) + agente de codificação.
- **Status**: mitigando

### RISK-002
- **Descrição**: perda do `index.html` original ao criar/alterar a entrada oficial.
- **Categoria**: operacional
- **Probabilidade**: baixa
- **Impacto**: alto
- **Severidade combinada**: média
- **Trigger / sinal de alerta**: `index.html` modificado sem backup verificável.
- **Mitigação**: copiar `index.html` para backup datado e registrar SHA-256 antes de qualquer mudança de entrada; a decisão é criar `indexoficial.html`, não sobrescrever.
- **Plano de contingência**: restaurar do backup e comparar SHA-256.
- **Owner**: agente de codificação.
- **Status**: mitigando

### RISK-003
- **Descrição**: APK oficial assinado com keystore de debug não é adequado a publicação em loja e permite depuração.
- **Categoria**: operacional
- **Probabilidade**: alta (fato declarado)
- **Impacto**: médio
- **Severidade combinada**: média
- **Trigger / sinal de alerta**: intenção de distribuir em loja ou a terceiros.
- **Mitigação**: documentar que é artefato de distribuição interna; se houver publicação futura, criar keystore de release com custódia.
- **Plano de contingência**: assinar novamente com keystore de release antes de publicar.
- **Owner**: Junior.
- **Status**: aceito

### RISK-004
- **Descrição**: exposição da chave privada de licença (`licenca/chave-privada.pem`).
- **Categoria**: regulatório
- **Probabilidade**: baixa
- **Impacto**: crítico
- **Severidade combinada**: alta
- **Trigger / sinal de alerta**: chave aparecendo em APK, commit, chat ou backup não seguro.
- **Mitigação**: manter fora do APK e de repositório; empacotar apenas a chave pública/validação; backup seguro.
- **Plano de contingência**: revogar licenças emitidas e gerar novo par de chaves.
- **Owner**: Junior.
- **Status**: mitigando

### RISK-005
- **Descrição**: bibliotecas de leitura vendorizadas ausentes no APK oficial, quebrando a leitura por foto/câmera offline.
- **Categoria**: técnico
- **Probabilidade**: média
- **Impacto**: alto
- **Severidade combinada**: alta
- **Trigger / sinal de alerta**: scanner cai para erro/entrada manual em modo avião.
- **Mitigação**: conferir `HTML/vendor/` nos assets do APK (build.ps1 copia `vendor`); testar em modo avião no aparelho.
- **Plano de contingência**: reempacotar as libs faltantes e re-gerar o APK.
- **Owner**: agente de codificação + Junior.
- **Status**: aberto

### RISK-006
- **Descrição**: perda de dados locais (`localStorage`) por limpeza do WebView ou troca de origem/porta.
- **Categoria**: dados
- **Probabilidade**: média
- **Impacto**: alto
- **Severidade combinada**: alta
- **Trigger / sinal de alerta**: histórico vazio após atualização; mudança de porta do `AssetServer`.
- **Mitigação**: manter a porta fixa do `AssetServer`; export/import completo do estado (BR-HUMANA-008 aceita); backup antes do cutover.
- **Plano de contingência**: restaurar do export/backup.
- **Owner**: agente de codificação + Junior.
- **Status**: mitigando

### RISK-007
- **Descrição**: regras-alvo revisadas por Q (empresas configuráveis, múltiplos perfis, histórico editável/backup/busca, base ilimitada, KG decimal, aviso de versão PWA, libs offline) não estarem todas implementadas na E r8.
- **Categoria**: técnico
- **Probabilidade**: média
- **Impacto**: médio
- **Severidade combinada**: média
- **Trigger / sinal de alerta**: auditoria de paridade contra `target_business_rules.md` apontando regra ausente.
- **Mitigação**: checklist regra a regra (AMB-014) antes de declarar o oficial pronto; implementar o que faltar sem quebrar a paridade.
- **Plano de contingência**: registrar como pendência pós-oficial se não for essencial ao uso imediato.
- **Owner**: agente de codificação + Junior.
- **Status**: aberto

### RISK-008
- **Descrição**: o pipeline de migração completo consome tempo de sessão antes de entregar o APK.
- **Categoria**: organizacional
- **Probabilidade**: baixa
- **Impacto**: baixo
- **Severidade combinada**: baixa
- **Trigger / sinal de alerta**: sessão longa sem artefato executável.
- **Mitigação**: entregar o APK ao final da etapa de codificação deste mesmo ciclo; salvar checkpoints a cada agente.
- **Plano de contingência**: retomar via `--resume` em `_reversa_sdd/migration/.state.json`.
- **Owner**: agente de codificação.
- **Status**: mitigando

### RISK-009
- **Descrição**: build oficial apontar para o arquivo errado (usar `index.html` em vez de `indexoficial.html`).
- **Categoria**: técnico
- **Probabilidade**: baixa
- **Impacto**: alto
- **Severidade combinada**: média
- **Trigger / sinal de alerta**: `assets/index.html` do APK diferente de `HTML/indexoficial.html`.
- **Mitigação**: ajustar o `build.ps1` com parâmetro explícito e conferir o hash do asset dentro do APK antes da entrega.
- **Plano de contingência**: rebuild com a entrada correta.
- **Owner**: agente de codificação.
- **Status**: aberto

## Resumo por severidade

| Severidade | Quantidade | IDs |
|---|---|---|
| Crítica | 0 | — |
| Alta | 4 | RISK-001, RISK-004, RISK-005, RISK-006 |
| Média | 4 | RISK-002, RISK-003, RISK-007, RISK-009 |
| Baixa | 1 | RISK-008 |

## Riscos relacionados ao paradigma alvo

> Subseção dedicada quando há mudança de paradigma. Listar apenas riscos cuja origem direta é o gap registrado em `paradigm_decision.md`.

- Nenhum: o gap de paradigma é **nenhum** (procedural → procedural). Os riscos acima são de paridade, dados e operação.
