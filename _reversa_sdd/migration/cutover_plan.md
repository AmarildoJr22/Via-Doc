---
schemaVersion: 1
generatedAt: 2026-12-13T20:45:00-03:00
reversa:
  version: "desconhecida"
kind: cutover_plan
producedBy: strategist
hash: "sha256:7a5eb6182ab32aa9a5b282249e6a0f0d5559f645e55d8ecd42ef7f968af7e70b"
---

# Cutover Plan

> Plano de corte do legado para o sistema novo, alinhado à estratégia escolhida em `migration_strategy.md`.

## Estratégia base

- **Estratégia confirmada**: Estratégia A — Parallel Run curto (com a mecânica de entrada da Branch by Abstraction). A estratégia escolhida pelo usuário substitui esta base depois, se diferente.

## Pré-requisitos

- [ ] `HTML/indexoficial.html` criado a partir da cópia E r8, com diff conferido.
- [ ] Backup datado de `HTML/index.html` + SHA-256 registrado.
- [ ] `tests/validadores.test.js` e `tests/produto-catalogo.test.js` passando (16/16 e 7/7).
- [ ] Build oficial ajustado para usar `indexoficial.html` como entrada (parâmetro explícito, sem tocar no `index.html`).
- [ ] APK oficial de debug gerado, `zipalign`/`apksigner` exit 0.
- [ ] Asset `assets/index.html` do APK com hash igual ao `indexoficial.html`.

## Janela de cutover

- **Data alvo**: 2026-12-13 (mesma sessão, após a aprovação da estratégia).
- **Duração estimada**: 1h30.
- **Ambiente afetado**: aparelho do operador (Redmi 12C) / emulador de validação.
- **Comunicação prévia**: Junior é o decisor e validador; sem outros stakeholders.

## Passos do cutover

| # | Passo | Owner | Duração | Reversível? |
|---|---|---|---|---|
| 1 | Backup de `HTML/index.html` + SHA-256 | agente de codificação | 5 min | sim |
| 2 | Criar `HTML/indexoficial.html` = cópia da E r8 | agente de codificação | 5 min | sim |
| 3 | Ajustar `build.ps1` com entrada oficial explícita | agente de codificação | 15 min | sim |
| 4 | Rodar testes e checagem de sintaxe | agente de codificação | 10 min | sim |
| 5 | Gerar APK oficial (debug) | agente de codificação | 10 min | sim |
| 6 | Conferir hash do asset `assets/index.html` dentro do APK | agente de codificação | 5 min | sim |
| 7 | Instalar o APK oficial em paralelo ao atual | Junior | 5 min | sim |
| 8 | Validar no aparelho: notas, boletos, coletas, validade, catálogo, scanner/foto, envio, licença | Junior | 30 min | sim |
| 9 | Eleger e distribuir o oficial (substituir o padrão) | Junior | 10 min | sim (backup) |
| 10 | Registrar SHA-256 do APK e atualizar `RETOMAR.md` | agente de codificação | 5 min | sim |

## Plano de rollback

- **Critérios de acionamento**: falha bloqueante em qualquer fluxo crítico (nota, boleto, coleta, validade, licença), perda de dados locais, ou APK não instala.
- **Passos**:
  1. Reinstalar o APK anterior aceito e reabrir.
  2. Restaurar `HTML/index.html` do backup e conferir o SHA-256.
  3. Reverter a entrada do `build.ps1`.
  4. Registrar o motivo da reversão em `_reversa_sdd/migration/ambiguity_log.md`.
- **Tempo máximo aceitável até rollback**: 30 minutos.
- **Owner do rollback**: Junior / agente de codificação.

## Critérios de go / no-go

- **Go**:
  - Testes automatizados passando e assinatura verificada.
  - Todos os módulos abrem e os fluxos críticos executam no aparelho.
  - Histórico e dados locais preservados após atualizar.
  - Leitura por scanner/foto funciona com rede desligada.
- **No-go**:
  - Qualquer regra da lista MIGRAR quebrada.
  - Perda de dados do `localStorage`.
  - APK aponta para o arquivo errado ou não instala.

## Pós-cutover

- [ ] Monitoramento estendido por 7 dias (uso real do operador).
- [ ] Validação de paridade conforme os critérios de aceitação das 8 units.
- [ ] Decommission do `index.html` só após o período de observação (fica como backup).

## Notas

Este projeto não tem infraestrutura remota: o "cutover" é a eleição do novo arquivo oficial e a distribuição do APK. Não há janela de indisponibilidade de servidor; a reversão é local.
