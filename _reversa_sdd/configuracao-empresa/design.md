# Configuração / Empresa — Design Técnico

## Interface

| Símbolo | Assinatura | Retorno | Observação |
|---------|-----------|---------|------------|
| `renderCadastro` | `()` | `string (HTML)` | Formulário de identidade |
| `renderTopbar` | `()` | `void` | Atualiza chip (filial/gerente) |
| `nomeEmpresa` | `(id)` | `string` | Nome a partir de `EMPRESAS` |
| `aplicarTema` | `()` | `void` | `data-theme` + `theme-color` |
| `ACOES['salvar-cadastro']` | `()` | `void` | Persiste e volta |
| `ACOES['limpar-cadastro']` | `()` | `void` | Snapshot + limpa |
| `ACOES['undo']` | `()` | `void` | Restaura por tipo |

## Fluxo Principal

1. `ACOES['ir-cadastro']` (3388) → `state.tela='cadastro'`.
2. `renderCadastro` (2711) desenha campos; `input-filial` (3968) grava `filial/gerente/whatsapp`; `change-empresa` (4055) grava `empresa`.
3. `ACOES['salvar-cadastro']` (3403) persiste e retorna à home.
4. `renderTopbar` (2574) reflete filial/gerente ou estado pendente.
5. Preferências: `toggle-tema` (3390) chama `aplicarTema`; `toggle-som` (3397) alterna `somAtivo`.

## Fluxos Alternativos

- **Cadastro incompleto:** chip mostra estado "pendente" (2577-2582).
- **`limpar-cadastro`:** grava `ultimaAcao={tipo:'cadastro',...}` antes de limpar (3417-3423).
- **Undo:** `ACOES['undo']` restaura cadastro/itens/catálogo conforme `ultimaAcao.tipo` (3424-3442).

## Dependências

- **Persistência** — `salvarEstado`.
- **UI/tema** — `aplicarTema`, `renderTopbar`.
- **Envio** — consome `state.whatsapp`.

## Decisões de Design Identificadas

| Decisão | Evidência no código | Confiança |
|---------|---------------------|-----------|
| Empresas fixas (hardcoded) | 1488-1492 | 🟢 |
| WhatsApp normalizado para dígitos | 3970 | 🟢 |
| Tema via atributo `data-theme` + `meta theme-color` | 2569-2573 | 🟢 |
| Undo genérico por `ultimaAcao.tipo` | 3424-3442 | 🟢 |

## Estado Interno

`state.filial`, `state.gerente`, `state.empresa`, `state.whatsapp`, `state.tema`, `state.somAtivo`, `ultimaAcao`.

## Observabilidade

- `toast('✓ Desfeito'|'Cadastro salvo')`; sem telemetria.

## Riscos e Lacunas

- ✅ Empresas/filiais passam a ser configuráveis fora do código (revisão Q14).
- 🟡 Sem validação de formato do WhatsApp (DDI/DDD).
- ✅ Múltiplos perfis/operadores passam a ser suportados (revisão Q15).
