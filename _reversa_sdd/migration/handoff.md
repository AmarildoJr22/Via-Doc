---
schemaVersion: 1
generatedAt: 2026-12-13T20:46:33-03:00
reversa:
  version: "desconhecida"
kind: handoff
producedBy: orchestrator
hash: "sha256:32802bdee75f26292be5af09252e7558bcea65f93088924a0e1b3b16e928417c"
---

# Handoff para o Agente de Codificação

> Este documento é a porta de entrada para o agente de codificação (Claude Code, Codex, Cursor, Antigravity, etc.) que vai escrever o sistema novo a partir das specs.

## ⚠️ Leitura obrigatória primeiro

1. **`paradigm_decision.md`**, leitura inegociável. O paradigma alvo molda como toda a codificação deve acontecer.
2. **`topology_decision.md`**, leitura inegociável. A topologia escolhida (preservar / modernizar / híbrido) define a árvore de pastas e a fronteira entre módulos.
3. **`screen_modernization_decision.md`**, leitura inegociável quando o legado tem UI. O modo escolhido (literal / modernizado / híbrido) define como o codificador vai materializar as telas.

## Ordem de leitura recomendada

1. `paradigm_decision.md` (obrigatório, primeiro)
2. `topology_decision.md` (obrigatório, segundo)
3. `screen_modernization_decision.md` (obrigatório quando há UI)
4. `migration_brief.md`
5. `target_business_rules.md`
6. `migration_strategy.md`
7. `target_architecture.md`
8. `target_domain_model.md`
9. `target_data_model.md`
10. `data_migration_plan.md`
11. `target_screens.md`
12. `parity_specs.md` + `parity_tests/`
13. `screen_deviation_log.md`
14. `risk_register.md` + `cutover_plan.md`
15. `discard_log.md`
16. `ambiguity_log.md`

## Lista de artefatos produzidos

| Artefato | Produzido por | Status |
|---|---|---|
| migration_brief.md | orchestrator | criado |
| paradigm_decision.md | paradigm_advisor | criado |
| target_business_rules.md | curator | criado |
| discard_log.md | curator | criado |
| migration_strategy.md | strategist | criado |
| risk_register.md | strategist | criado |
| cutover_plan.md | strategist | criado |
| topology_decision.md | designer (Fase 1) | criado |
| target_architecture.md | designer | criado |
| target_domain_model.md | designer | criado |
| target_data_model.md | designer | criado |
| data_migration_plan.md | designer | criado |
| screen_modernization_decision.md | screen_translator (Fase 1) | criado |
| target_screens.md | screen_translator | criado |
| screen_deviation_log.md | screen_translator | criado (4 deviations, 0 pendentes) |
| _reversa_sdd/screens/inventory.json | screen_translator | criado (21 telas) |
| _reversa_sdd/screens/golden/manifest.yaml | screen_translator | criado (0 golden capturado) |
| parity_specs.md | inspector | criado |
| parity_tests/*.feature | inspector | 14 arquivos de fluxo |
| parity_tests/screens/*.feature | inspector | 21 arquivos de tela |
| ambiguity_log.md | orchestrator | consolidado (0 pendentes, 8 resolvidos, 6 referidos à codificação) |

## Bloqueadores para começar a implementação

Nenhum bloqueador: todas as decisões humanas foram resolvidas (Curator, Strategist, Designer e Screen Translator aprovados).

## Próximos passos para o agente de codificação

1. **Ler `paradigm_decision.md` e internalizar**: o paradigma alvo é procedural/imperativo (vanilla JS, sem framework OO). Toda escolha de código deve honrar esse paradigma.
2. **Ler `topology_decision.md` e internalizar**: a topologia escolhida é **híbrida** (single-file com fronteiras de contrato). Use o esboço registrado nesse artefato.
3. **Ler `screen_modernization_decision.md` e internalizar**: o modo de tradução de telas é **literal**. Materialize pixel-equivalente o que está em `target_screens.md`, sem redesenhar.
4. **Configurar o repositório novo**: a stack é HTML/JS single-file + WebView Android; o arquivo oficial é `HTML/indexoficial.html` (o `index.html` permanece como backup).
5. **Implementar bottom-up** seguindo `target_architecture.md` e `target_domain_model.md`:
   - kernel (estado/persistência/tema) → catálogo/scanner → notas/coletas/validade → histórico/configuração/licença → PWA.
6. **Implementar as telas** consumindo `target_screens.md` como contrato literal. Sem golden files capturados, a validação visual é manual no emulador até a captura.
7. **Escrever os testes** a partir de `parity_specs.md` e `parity_tests/*.feature`. Honrar § Exceções (DEV-001..004).
8. **Validar paradigma e topologia** em cada componente (seções de honra em `target_architecture.md`).
9. **Migração de dados**: seguir `data_migration_plan.md` (mesma chave `viaDocumentos_v12`, mesma origem `127.0.0.1:8787`).
10. **Cutover**: seguir `cutover_plan.md` (Parallel Run curto, rollback em 30 min).

## Itens referidos à codificação

- AMB-009: single-file monolítico (D-1) — modularizar só se o custo justificar.
- AMB-010: `innerHTML` e escaping (D-3) — sempre `esc()` em dados externos.
- AMB-011: estado global + re-render total (D-4) — manter o padrão atual.
- AMB-012: build oficial a partir de `indexoficial.html`, assinatura debug.
- AMB-013: custódia da chave privada da licença (nunca no APK).
- AMB-014: regras-alvo Q-revisadas não verificadas na cópia E r8 — validar uma a uma.

## Itens auto-decididos (apenas se executado em --auto)

Nenhum: pipeline executado em modo interativo.

## Notas finais

O objetivo imediato é a promoção controlada da cópia E r8 ao Via Doc Oficial (`HTML/indexoficial.html`) e a geração de um APK offline standalone assinado em debug. O app está finalizado, mas pode receber novas implementações: por isso a topologia híbrida e os parity tests ficam como rede de segurança. Não há deploy, publicação ou conexão a serviço de terceiro neste cutover.
