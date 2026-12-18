---
schemaVersion: 1
generatedAt: 2026-12-13T20:30:00-03:00
reversa:
  version: "desconhecida"
kind: ambiguity_log
producedBy: curator
hash: "sha256:4bcd2261655d9a94d6e0995cd990dc04b6dd7539c58fbcc0ea30fa87186c4d66"
---

# Ambiguity Log

> Consolidação de todos os itens ⚠️ AMBÍGUOS ou pendentes detectados pelos agentes ao longo do pipeline.
> Status final esperado quando o pipeline conclui: nenhum item PENDENTE.

## Resumo

- Total de itens: 14
- PENDENTES: 0
- RESOLVIDOS COM DECISÃO HUMANA: 8
- REFERIDOS À CODIFICAÇÃO: 6

## Itens

### AMB-001
- **Descrição**: Licença offline existe no app E r8 mas não nas specs.
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/migration/target_business_rules.md` § BR-HUMANA-001
- **Status**: RESOLVIDO COM DECISÃO HUMANA
- **Decisão tomada**:
  - **Escolha**: recomendação do Curator aceita
  - **Decisor**: Junior
  - **Quando**: 2026-12-13
  - **Justificativa**: "ACEITO TODAS"

### AMB-002
- **Descrição**: Aviso "Produto não cadastrado" após [ESCANEAR]/[FOTO] de produto não está nas specs.
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/migration/target_business_rules.md` § BR-HUMANA-002
- **Status**: RESOLVIDO COM DECISÃO HUMANA
- **Decisão tomada**:
  - **Escolha**: recomendação do Curator aceita
  - **Decisor**: Junior
  - **Quando**: 2026-12-13
  - **Justificativa**: "ACEITO TODAS"

### AMB-003
- **Descrição**: Histórico exibe só 30 registros por aba, embora o armazenamento seja ilimitado.
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/migration/target_business_rules.md` § BR-HUMANA-003
- **Status**: RESOLVIDO COM DECISÃO HUMANA
- **Decisão tomada**:
  - **Escolha**: recomendação do Curator aceita
  - **Decisor**: Junior
  - **Quando**: 2026-12-13
  - **Justificativa**: "ACEITO TODAS"

### AMB-004
- **Descrição**: Undo tem apenas 1 nível.
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/migration/target_business_rules.md` § BR-HUMANA-004
- **Status**: RESOLVIDO COM DECISÃO HUMANA
- **Decisão tomada**:
  - **Escolha**: recomendação do Curator aceita
  - **Decisor**: Junior
  - **Quando**: 2026-12-13
  - **Justificativa**: "ACEITO TODAS"

### AMB-005
- **Descrição**: Suíte de testes automatizados incompleta (G-C2).
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/migration/target_business_rules.md` § BR-HUMANA-005
- **Status**: RESOLVIDO COM DECISÃO HUMANA
- **Decisão tomada**:
  - **Escolha**: recomendação do Curator aceita
  - **Decisor**: Junior
  - **Quando**: 2026-12-13
  - **Justificativa**: "ACEITO TODAS"

### AMB-006
- **Descrição**: Falta unit dedicada de persistência/migração (G-C4).
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/migration/target_business_rules.md` § BR-HUMANA-006
- **Status**: RESOLVIDO COM DECISÃO HUMANA
- **Decisão tomada**:
  - **Escolha**: recomendação do Curator aceita
  - **Decisor**: Junior
  - **Quando**: 2026-12-13
  - **Justificativa**: "ACEITO TODAS"

### AMB-007
- **Descrição**: Falta documento de design system Metro (G-X1).
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/migration/target_business_rules.md` § BR-HUMANA-007
- **Status**: RESOLVIDO COM DECISÃO HUMANA
- **Decisão tomada**:
  - **Escolha**: recomendação do Curator aceita
  - **Decisor**: Junior
  - **Quando**: 2026-12-13
  - **Justificativa**: "ACEITO TODAS"

### AMB-008
- **Descrição**: Backup completo do estado (além do histórico) não existe (D-6/P-5).
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/migration/target_business_rules.md` § BR-HUMANA-008
- **Status**: RESOLVIDO COM DECISÃO HUMANA
- **Decisão tomada**:
  - **Escolha**: recomendação do Curator aceita
  - **Decisor**: Junior
  - **Quando**: 2026-12-13
  - **Justificativa**: "ACEITO TODAS"

### AMB-009
- **Descrição**: App single-file monolítico (~270 KB na E): qualquer nova implementação aumenta o risco de regressão. Manter enquanto o app for "finalizado com evoluções pontuais"; modularizar só se o custo justificar.
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/architecture.md` § 6 (D-1)
- **Status**: REFERIDO À CODIFICAÇÃO

### AMB-010
- **Descrição**: Renderização por `innerHTML` com concatenação de strings (D-3). Usar sempre `esc()` em dados externos (descrição do catálogo, fornecedor, observações).
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/architecture.md` § 6 (D-3)
- **Status**: REFERIDO À CODIFICAÇÃO

### AMB-011
- **Descrição**: Estado global mutável + re-render total (D-4). Manter o padrão atual; evitar novas estruturas profundas de estado sem necessidade.
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/architecture.md` § 6 (D-4)
- **Status**: REFERIDO À CODIFICAÇÃO

### AMB-012
- **Descrição**: APK oficial será gerado a partir de `HTML/indexoficial.html` com assinatura de debug. O `build.ps1 -App` hoje copia `index.html`; precisa de ajuste para a nova entrada.
- **Detectado por**: curator
- **Origem**: `migration_brief.md` § Notas livres; `HTML/apk-wrapper/build.ps1`
- **Status**: REFERIDO À CODIFICAÇÃO

### AMB-013
- **Descrição**: A chave privada de licença (`licenca/chave-privada.pem`) nunca deve ir para o APK nem para repositório público; o APK só carrega a chave pública/validação.
- **Detectado por**: curator
- **Origem**: `migration_brief.md` § Fatores de risco; `RETOMAR.md` § Pendências
- **Status**: REFERIDO À CODIFICAÇÃO

### AMB-014
- **Descrição**: Regras-alvo revisadas por Q (empresas configuráveis, múltiplos perfis, histórico editável/backup/busca, base ilimitada, KG decimal, aviso de versão PWA, libs offline) podem ainda não estar todas na cópia E r8. Validar uma a uma na codificação e implementar o que faltar sem quebrar a paridade.
- **Detectado por**: curator
- **Origem**: `_reversa_sdd/questions.md` Q5–Q16; `target_business_rules.md` § Regras MIGRAR
- **Status**: REFERIDO À CODIFICAÇÃO

## Itens referidos à codificação

> Lista somente itens com status `REFERIDO À CODIFICAÇÃO`. Aparecem destacados em `handoff.md`.

- AMB-009: single-file monolítico (D-1)
- AMB-010: `innerHTML` e escaping (D-3)
- AMB-011: estado global + re-render total (D-4)
- AMB-012: build oficial a partir de `indexoficial.html`, assinatura debug
- AMB-013: custódia da chave privada da licença
- AMB-014: regras-alvo Q-revisadas não verificadas na cópia E r8

## Notas

Os 8 itens PENDENTES são exatamente as DECISÃO HUMANA do Curator e serão resolvidos na pausa de revisão antes do Strategist.
