# Lacunas (Gaps) — Via Documentos Metro Edition

> Gerado pelo Revisor em 2026-11-28 · atualizado após as respostas de Junior (Q1–Q17).
> Status: ✅ Resolvida · 🟡 Parcial (com decisão, falta detalhe) · 🔴 Aberta.

## Crítico

| ID | Lacuna | Status | Resultado da validação |
|----|--------|--------|------------------------|
| G-C1 | Sem fonte de verdade (L-1) | 🟡 | Existe um **HTML primário** (anterior ao tema adicionado por IA); pode ser fornecido sob demanda (Q17). Ainda sem git/testes. |
| G-C2 | Sem testes automatizados (L-2) | 🔴 | Confirmado — suíte a criar do zero (TT-01+ por unit). |
| G-C3 | Dados presos ao dispositivo (L-4) | 🟡 | **Inicialmente sem sincronização**; dashboard administrativo/gerencial é evolução futura (Q16). Backup/export pleno fica com G-M2/G-C5. |
| G-C4 | Persistência/migração (v10→v12) sem unit dedicada | 🔴 | Ainda aparece só em `tasks.md` (TM-01) — recomenda-se unit dedicada. |
| G-C5 | Layout do `.txt` de coleta | ✅ | Mantém `EAN13;qtd`; **validade sai do arquivo** e vai para histórico/relatório/mensagens (Q8). |

## Moderado

| ID | Lacuna | Status | Resultado |
|----|--------|--------|-----------|
| G-M1 | ZXing offline (L-5) | ✅ | Empacotar **Boletos-desc-br** (boleto), **JsQR** (QR/GTIN) e lib de **DANFE**; manter [ESCANEAR] + [FOTO]; fotos em pasta temporária (Q12). |
| G-M2 | Limite de 30 coletas (L-7) | ✅ | **Sem limite**; exportar livremente; opção **"Excluir Base de Dados"** com confirmação (Q5). |
| G-M3 | Sem RBAC/auditoria (L-3) | ✅ | **Múltiplos perfis** (Q15) + **trilha de auditoria com autor** e **busca/filtro** (Q11), implementadas de forma leve (sem impacto relevante de tamanho/memória). |
| G-M4 | Arredondamento monetário | ✅ | **Sem arredondamento** — valores reais exibidos (Q1). |
| G-M5 | Validação de quantidade | ✅ | Padrão **inteiro**; decimais (KG) só quando configurado e informado (Q6). |
| G-M6 | Empresas fixas no código (L-6) | ✅ | Passam a ser **configuráveis** (Q14). |

## Cosmético

| ID | Lacuna | Status | Resultado |
|----|--------|--------|-----------|
| G-X1 | `ui-tema-metro` sem unit própria | 🔴 | Ainda só em ADR/CSS — recomenda-se documento de design system. |
| G-X2 | Sem aviso de nova versão (PWA) | 🟡 | Política proposta pelo Revisor (Q13): versionamento + aviso de atualização. |
| G-X3 | CNPJ do emitente sem validação | ✅ | Apenas exibido, **sem** validação de DV (Q2). |
| G-X4 | Versionamento de schema manual (L-8) | 🟡 | Tratado junto da política de cache/versão (Q13, 🟡). |

## Pendências que sobraram (🔴)

- **G-C2** — criar suíte de testes automatizados (todas as units).
- **G-C4** — unit dedicada de persistência/migração de estado.
- **G-X1** — documento de design system Metro.

## Observações de revisão

- **Nenhuma contradição interna** nos 3 arquivos canônicos das 8 units.
- **Nenhuma unit faltante** frente a `surface.json.organization_suggestion.features`.
- **Matrizes validadas** (`code-spec-matrix`, `spec-impact-matrix`).
- **Reclassificações para baixo:** nenhuma. Spot-check confirmou as afirmações críticas 🟢.
- **17 de 17 perguntas respondidas** — atualizações in-place aplicadas nas specs.
