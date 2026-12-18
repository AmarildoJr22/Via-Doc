---
schemaVersion: 1
generatedAt: 2026-12-13T20:34:36-03:00
reversa:
  version: "desconhecida"
kind: topology_decision
producedBy: designer
hash: "sha256:b7d44c2429946c7250eda18972fe4ea745794f4ad6238e48b3cb8cdc0ffb0da2"
---

# Topology Decision

> Decisão consciente sobre como organizar o sistema novo: preservar a topologia do legado, adotar uma topologia moderna ou aplicar um híbrido.
> Este artefato é leitura obrigatória do próprio Designer (para decompor bounded contexts) e do agente de codificação (para criar a árvore de pastas).

## Topologia do legado detectada

- **Padrão organizacional**: monolito sem fronteiras claras (arquivo único, organização por seções/comentários)
- **Confiança**: 🟢 CONFIRMADO
- **Evidências**:
  - `_reversa_sdd/architecture.md` §2: "Monólito client-side, arquivo único, sem camadas formais"; §3: "a separação existe por convenção de seções/comentários no arquivo, não por módulos físicos".
  - `_reversa_sdd/inventory.md`: 1 HTML com CSS (~1.470 linhas) e JS (~2.680 linhas) embutidos, zero build, zero dependências locais.
  - `_reversa_sdd/dependencies.md`: sem `package.json`/gerenciador de pacotes.
- **Mapa da árvore legada** (resumido):
  ```
  HTML/index.html
    ├─ CSS Metro (tokens, temas)
    └─ JS (IIFE)
       ├─ tema/UI              ├─ notas fiscais
       ├─ estado/persistência  ├─ coletas
       ├─ cadastro/empresa     ├─ catálogo
       ├─ scanner/foto         ├─ envio/compartilhamento
       ├─ histórico            └─ utilidades/validações
  ```

## Diagnóstico estrutural

- **Acoplamento**: alto — estado global único (`state`) e mapa `ACOES`; toda feature lê/escreve o mesmo objeto (`architecture.md` §2–3).
- **Coesão por módulo**: média — as seções são coerentes, mas não há contrato explícito entre elas.
- **Módulos órfãos / mortos**: nenhum identificado nas specs.
- **Camadas redundantes**: nenhuma formal; a separação é por convenção.
- **Violações de fronteira**: nenhuma formal (não há fronteiras declaradas).
- **Mistura de paradigmas/estilos**: homogêneo (procedural imperativo + UI orientada a eventos).
- **Avaliação geral**: parcialmente problemática — o app é pequeno, mas o arquivo único concentra tudo e cada nova implementação pode regredir outra feature.

## Topologia moderna proposta

- **Padrão**: feature-sliced dentro do arquivo único (fronteiras explícitas por feature + kernel compartilhado + testes por feature)
- **Justificativa**: honra a stack alvo decidida no brief (HTML/JS single-file PWA + WebView Android), o paradigma procedural (`paradigm_decision.md`) e a estratégia Parallel Run (`migration_strategy.md`). Não propõe quebra de arquivo nem framework, que contrariariam o brief.
- **Ganhos concretos esperados**:
  - Testabilidade isolada por feature (funções puras continuam extraíveis para `tests/`).
  - Menor risco de regressão entre módulos ao adicionar implementações futuras.
  - Onboarding mais rápido por fronteiras nomeadas.
- **Custo / risco**:
  - Esforço de reorganização das seções existentes.
  - Risco de refatoração acidental na promoção; mitigado por mudanças incrementais e paridade com a E r8.
- **Esboço da árvore proposta**:
  ```
  HTML/indexoficial.html
    ├─ kernel: utils, estado, persistência, tema, modais
    ├─ feature: notas (+ validação NF-e/boleto)
    ├─ feature: coletas (+ inventário, devolução, validade)
    ├─ feature: catálogo
    ├─ feature: scanner/foto
    ├─ feature: envio/compartilhamento
    ├─ feature: histórico
    ├─ feature: configuração/licença
    └─ pwa/offline
  ```

## Opções apresentadas ao usuário

1. **Preservar topologia legada** (conservador)
   - Consequências: mantém o mapa mental atual; perpetua o acoplamento; reduz risco de migração.
2. **Adotar topologia moderna proposta** (transformacional)
   - Consequências: rompe com o débito estrutural; exige reorganização; maximiza os ganhos do padrão.
3. **Híbrido** (equilibrado)
   - Consequências: preserva a UI single-file como está e isola apenas o núcleo de domínio/persistência (validadores, storage, estado) em seções-contrato testáveis; o restante das features mantém as seções atuais com nomes explícitos.

## Decisão do usuário

- **Escolha**: 3
- **Justificativa do usuário**: "opção 3"
- **Decidido em**: 2026-12-13T20:34:36-03:00

## Mapeamento legado → novo

| Módulo / pasta legada | Bounded context novo | Tipo | Observações |
|---|---|---|---|
| state + persistência + utils | Kernel compartilhado | preservado | Fronteira de contrato: `state`, `carregarEstado`, `salvarEstado`, `salvarImediato`, `esc`, `padEAN13` |
| validações NFe/boleto | Domínio fiscal (dentro de Notas) | preservado | Funções puras, testadas em `tests/validadores.test.js` |
| notas fiscais | Notas Fiscais | preservado | Wizard 3 passos |
| coletas (inventário, devolução, validade) | Coletas | preservado | 3 tipos no mesmo contexto local |
| controle de validade (teste E) | Coletas · Validade | fundido | Já vive no módulo de coletas da cópia E |
| catálogo | Catálogo | preservado | Base das coletas |
| scanner/foto | Scanner | preservado | Rotas em cascata |
| envio/WhatsApp | Compartilhamento | preservado | Sem backend |
| histórico | Histórico | preservado | Inclui backup/export (BR-HUMANA-008) |
| cadastro/empresa/tema/som | Configuração | preservado | Empresas configuráveis e perfis (BR-MIGRAR-028/029) |
| licença (teste E) | Licença | novo | Não consta nas specs; aprovado migrar (BR-HUMANA-001) |
| PWA/offline | PWA/Offline | preservado | SW condicional no APK |

## Implicações pendentes para próximos passos do Designer

| Etapa do Designer | Implicação | Como honrar |
|---|---|---|
| Bounded contexts | Kernel + 8 contextos de feature | Agrupar por invariantes e frequência de mudança, não 1-para-1 |
| target_architecture | Sem servidor; componentes são módulos lógicos do WebView + `AssetServer` local | Diagrama Mermaid com camadas kernel/feature/infra |
| target_domain_model | Validadores fiscais como funções puras; agregado local por coleta/nota | Mapear cada BR-MIGRAR ao local novo |
| target_data_model | `localStorage` como único armazenamento; chaves versionadas e separação por perfil | Modelar entidades e chaves, sem DDL SQL |

## Notas

A topologia híbrida é organizacional, não física: o app continua single-file. O agente de codificação deve manter os nomes das seções-contrato estáveis e evitar mover código de UI para dentro do kernel.
