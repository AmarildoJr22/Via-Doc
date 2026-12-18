---
schemaVersion: 1
generatedAt: 2026-12-13T20:45:00-03:00
reversa:
  version: "desconhecida"
kind: migration_strategy
producedBy: strategist
hash: "sha256:fcbeda786b7ee2ffbc6fdd9527eef5cb6da78383b6371147d509e492750861b9"
---

# Migration Strategy

> Estratégias de migração avaliadas com trade-offs explícitos. A estratégia recomendada é a sugestão do Strategist; a decisão final é humana.

## Contexto sintetizado

- **Tamanho do legado**: app single-file (~270 KB na cópia E), 8 units, sem backend, sem banco, 6 integrações externas/plataforma (WhatsApp, Web Share, câmera, BarcodeDetector, ponte nativa Android, service worker).
- **Apetite derivado**: `balanced` (gap de paradigma = nenhum).
- **Severidade do gap**: nenhum (procedural → procedural).
- **Restrições do brief**: sem prazo/orçamento definidos; offline; assinatura debug; sem publicação; oficial em `HTML/indexoficial.html`; `index.html` preservado.
- **Regras críticas**: validação fiscal/financeira (chave NFe, boletos), persistência local e envio via WhatsApp.

## Estratégias avaliadas

### Estratégia A: Parallel Run (curto)
- **Descrição**: manter `index.html` (atual) e `indexoficial.html` (novo) lado a lado; validar paridade com as fixtures e no aparelho antes de eleger o novo como padrão.
- **Quando aplica**: lógica crítica (fiscal/financeira) e necessidade de prova de equivalência.
- **Custo**: médio · **Risco**: médio · **Tempo**: médio
- **Adequação ao apetite derivado** (`balanced`): alta — é a combinação recomendada pelo catálogo para `balanced`.
- **Trade-offs**:
  - Prós: paridade comprovada antes do corte; rollback trivial (bastar voltar ao antigo); combina com a validação manual já feita pelo usuário no aparelho.
  - Contras: duas cópias instaladas durante a validação; exige disciplina para comparar.

### Estratégia B: Big Bang
- **Descrição**: criar `indexoficial.html` a partir da E r8, ajustar o build e entregar o APK oficial de uma vez.
- **Quando aplica**: sistema pequeno, janela tolerada, poucas integrações vivas.
- **Custo**: baixo · **Risco**: alto · **Tempo**: curto
- **Adequação ao apetite derivado** (`balanced`): baixa/média — rápida, mas sem prova de paridade.
- **Trade-offs**:
  - Prós: entrega imediata; menos arquivos de acompanhamento.
  - Contras: regressão só aparece no aparelho do operador; rollback depende de backup manual.

### Estratégia C: Branch by Abstraction (troca de entrada)
- **Descrição**: criar `indexoficial.html` e uma camada de entrada (build/menu) que aponta para ele, mantendo `index.html` intacto como fallback; sem reescrever o domínio.
- **Quando aplica**: migração interna em que o domínio fica e só a entrada muda.
- **Custo**: baixo · **Risco**: baixo · **Tempo**: médio
- **Adequação ao apetite derivado** (`balanced`): alta como mecânica; sozinha não prova paridade.
- **Trade-offs**:
  - Prós: `index.html` preservado por construção; reversível com uma linha de build.
  - Contras: não valida comportamento por si só; precisa de testes/parallel run para paridade.

## Comparativo

| Critério | A (Parallel Run) | B (Big Bang) | C (Branch by Abstraction) |
|---|---|---|---|
| Custo | médio | baixo | baixo |
| Risco | médio | alto | baixo |
| Tempo | médio | curto | médio |
| Aderência ao apetite (`balanced`) | alta | baixa | alta |
| Compatibilidade com mudança de paradigma | total (gap nenhum) | total | total |

## Recomendação do Strategist

- **Estratégia recomendada**: **A (Parallel Run curto)**, com a mecânica de entrada da **C**.
- **Justificativa**: o apetite é `balanced`, o sistema é pequeno e o domínio tem regras fiscais/financeiras (chave NFe, boletos) onde uma regressão silenciosa é cara. O usuário já aprovou a E r8 no aparelho, então o Parallel Run pode ser curto (mesmo dia): `indexoficial.html` convive com `index.html`, roda as fixtures e uma validação no aparelho, e só então o build oficial passa a apontar para o novo. Big Bang fica como alternativa se o usuário quiser entrega imediata; Branch by Abstraction é a mecânica, não a estratégia.

## Sinais de alerta específicos

- Gap de paradigma = nenhum → não há alerta de paradigma; o alerta é de **paridade fiscal** (validadores NFe/boleto) e de **perda de dados** (`localStorage`).
- Assinatura debug: o APK oficial não é publicável em loja; se houver intenção de distribuição ampla, decidir keystore de release antes do cutover.
- `index.html` é a única cópia antiga do oficial: backup obrigatório antes de qualquer troca de entrada.

## Decisão humana

- **Estratégia escolhida**: A (Parallel Run curto, com a mecânica de entrada da Branch by Abstraction)
- **Quem decidiu**: Junior
- **Quando**: 2026-12-13T20:32:15-03:00
- **Justificativa do decisor**: "A (recomendada)" — aceita a recomendação do Strategist.
