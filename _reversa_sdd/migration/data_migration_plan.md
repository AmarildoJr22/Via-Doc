---
schemaVersion: 1
generatedAt: 2026-12-13T20:36:00-03:00
reversa:
  version: "desconhecida"
kind: data_migration_plan
producedBy: designer
hash: "sha256:093d21d375f2b1f3e9a0451fe8e5531e8435f787338005edaf70316971f960b3"
---

# Data Migration Plan

> Plano de migração dos dados do legado para o sistema novo: mapeamento, transformações, ETL, cutover de dados e validação.

## Resumo

- **Volume estimado**: um documento JSON por aparelho (de KB a poucos MB com histórico longo); catálogo típico de milhares de linhas.
- **Janela de migração**: durante o cutover de `cutover_plan.md` (~1h30, mesmo dia).
- **Estratégia**: preservação in-place da mesma chave + backfill de campos novos no boot + backup exportado antes do corte.

## Mapeamento legado → novo

| Origem | Destino | Tipo | Notas |
|---|---|---|---|
| `localStorage["viaDocumentos_v12"]` | mesmo documento | preservação | Mesma chave; o oficial lê os dados já existentes |
| `localStorage["viaDocumentos_v11"]` | `v12` | promoção | Migração já existente no boot |
| `localStorage["viaDocumentos_v10"]` | `v12` | promoção | Migração já existente no boot |
| `state.EMPRESAS` (fixas) | `state.empresas[]` | divisão | Seed com as 3 empresas atuais + filiais |
| `state.filial/gerente/empresa/whatsapp` | `state.perfis[0]` / perfil ativo | divisão | Perfil padrão criado se não existir |
| `state.catalogo` | `state.catalogo` | renomeação | Sem mudança de shape |
| `state.coletas`, `coletasSalvas`, `notasSalvas` | mesmas seções | preservação | Histórico sem limite de 30 é preservado |
| registros salvos sem autor | campo `autor` | novo | Preencher com "operador" ou perfil ativo |
| `state.controleValidade` | mesma seção | preservação | Cópia E |
| licença | `state.licenca` | novo | Ler do armazenamento existente da E |

## Transformações

### Transformação T-01: Migração de versão do documento
- **Aplica em**: documento inteiro (`versao`)
- **Regra**: v10 → v11 → v12, campo a campo, validando tipo; campo inválido/ausente herda default.
- **Tratamento de inválidos**: preencher com default (nunca descartar o documento)
- **Origem da regra**: BR-MIGRAR-041 / SI-1/SI-2

### Transformação T-02: Empresas fixas → configuráveis
- **Aplica em**: `state.empresas[]`
- **Regra**: se `empresas` não existe, criar a partir da lista fixa legada (Empresa 1/2/3 com suas filiais) e apontar `perfilAtivo.empresaId`.
- **Tratamento de inválidos**: referência quebrada → primeira empresa
- **Origem da regra**: BR-MIGRAR-028 (Q14)

### Transformação T-03: Criar perfil padrão
- **Aplica em**: `state.perfis[]`, `state.perfilAtivo`
- **Regra**: se `perfis` não existe, criar 1 perfil com filial/gerente/empresa/whatsapp atuais; `perfilAtivo` = esse id.
- **Tratamento de inválidos**: `perfilAtivo` inexistente → primeiro perfil
- **Origem da regra**: BR-MIGRAR-029 (Q15)

### Transformação T-04: Autor nos registros salvos
- **Aplica em**: `coletasSalvas[].autor`, `notasSalvas[].autor`
- **Regra**: se ausente, preencher com o nome do perfil ativo (ou "operador").
- **Tratamento de inválidos**: string vazia → "operador"
- **Origem da regra**: BR-MIGRAR-031 (Q11)

### Transformação T-05: Limpeza do limite legado de 30 coletas
- **Aplica em**: `coletasSalvas[]`
- **Regra**: não truncar; se um legado tiver exatamente 30 e houver export anterior, preservar tudo.
- **Tratamento de inválidos**: registro sem `protocolo` → gerar `VD-...`
- **Origem da regra**: BR-DESCARTAR-001 / BR-MIGRAR-012

## Estratégia de ETL

- **Ferramenta**: migração client-side no `carregarEstado()` do próprio app (sem ETL externo) + script de backup/import JSON opcional.
- **Fluxo**:
  1. Exportar o documento atual (`localStorage`) para `ViaDocumentos-backup-<data>.json` antes do corte.
  2. Abrir o oficial; `carregarEstado()` promove v10/v11/v12 e aplica T-01..T-05.
  3. `salvarEstado()` grava o documento promovido.
  4. Reimportar o backup se a validação falhar.
- **Idempotência**: cada transformação verifica se o campo já existe; reexecutar não duplica.
- **Throughput esperado**: instantâneo (documento único, em memória).

## Backfill e delta

- **Backfill**: na primeira abertura do oficial, sobre o documento existente.
- **Captura de delta**:
  - **Mecanismo**: não há servidor; o delta é o próprio uso do aparelho. Manter a porta fixa do `AssetServer` (8787) para preservar a origem do `localStorage`.
  - **Latência aceitável**: imediata (cada ação salva no aparelho).
- **Reconciliação periódica**: conferência manual após o cutover (contagens do histórico antes/depois).

## Cutover de dados

> Ver também `cutover_plan.md`. Aqui apenas a parte específica de dados.

- **Janela**: 2026-12-13, junto do cutover.
- **Sequência de corte**:
  1. Exportar backup do `localStorage` atual.
  2. Instalar o APK oficial (mesma origem `127.0.0.1:8787`).
  3. Abrir e conferir a migração automática.
  4. Comparar contagens (catálogo, coletas salvas, notas salvas, itens de validade).
- **Verificação pós-corte**:
  - **Contagens**: catálogo, `coletasSalvas`, `notasSalvas`, `controleValidade` iguais ± 0.
  - **Checksums**: SHA-256 do JSON exportado antes e depois (com campos novos normalizados).

## Validação de qualidade

| Métrica | Alvo | Fonte de medição |
|---|---|---|
| Contagem por entidade | igual ± 0% | comparação backup × estado migrado |
| Registros do histórico | nenhum perdido | contagem por aba/protocolo |
| Itens de validade | igual ± 0 | contagem por `id` |
| Integridade referencial | 0 referências quebradas visíveis | tela de configuração/histórico |
| Documento carrega sem erro | 100% | abertura no aparelho |

## Riscos específicos de dados

- RISK-006: perda de `localStorage` por limpeza do WebView ou mudança de porta do `AssetServer` (ver `risk_register.md`).
- RISK-002: perda do `index.html` original (backup).
- Dados sem autor prévio: preenchimento aproximado (T-04) é inferido, não histórico.

## Notas

Como o oficial usa a mesma chave e a mesma origem (`127.0.0.1:8787`), na prática não há "ETL": o documento é promovido no lugar. O plano serve para garantir que a promoção seja idempotente e reversível pelo backup.
