# Catálogo de Produtos — Design Técnico

## Interface

| Símbolo | Assinatura | Retorno | Observação |
|---------|-----------|---------|------------|
| `catalogoExemplo` | `()` | `Produto[]` | Lista fixa de exemplo |
| `seedExemplo` | `()` | `object` | Estado inicial (catálogo + defaults) |
| `importarCatalogo` | `(file: File)` | `void` | Lê, parseia e mescla |
| `renderCatalogo` | `()` | `string (HTML)` | Lista + busca + ações |
| `abrirDrawerItem` | `(cod: string)` | `void` | Detalhe do produto na coleta |
| `ACOES['abrir-produto']` | `(el)` | `void` | Detalhe do produto no catálogo |
| `ACOES['prod-add-coleta']` | `(el)` | `void` | Adiciona à coleta ativa |

## Fluxo Principal

1. `ACOES['abrir-catalogo']` (3839) → `state.tela='catalogo'`.
2. `renderCatalogo` (3288) lista até `catalogoLimite` (120), filtrando por `catalogoBusca`.
3. `input-catalogo-busca` (4022) atualiza busca e re-renderiza mantendo foco.
4. Importação: `input type=file` com `data-act="import-catalogo"` → `handleChange` (4057) → `importarCatalogo` (4059).
5. `FileReader.readAsText(file,'ISO-8859-1')`; por linha: `slice(0,13)` (código) + `slice(13).trim()` (descrição).
6. Validação `^\d{13}$` + descrição não vazia; inválidas incrementam `ignoradas`.
7. Se `catalogoEhExemplo` → substitui; senão merge por mapa de código.
8. `salvarImediato()` + `toast` + `render()`.

## Fluxos Alternativos

- **Nenhum produto válido:** `toast('Nenhum produto válido encontrado')`, nada muda.
- **Erro de leitura:** `reader.onerror` → toast de erro.
- **Catálogo vazio no boot:** `inicializar` (4132) chama `seedExemplo`, preservando filial/gerente/empresa/whatsapp.
- **Lista grande:** botão "carregar mais" soma +120 ao limite (3853).

## Dependências

- **Persistência** — `salvarImediato`.
- **Coletas** — `prod-add-coleta` usa `colecaoAtiva`.
- **Domínio** — `padEAN13` para exibir/ligar.

## Decisões de Design Identificadas

| Decisão | Evidência no código | Confiança |
|---------|---------------------|-----------|
| Formato de importação posicional (13 dígitos + texto) | 4070-4074 | 🟢 |
| Encoding ISO-8859-1 | 4093 | 🟢 |
| Dedupe por código com "último vence" | 4082-4085 | 🟢 |
| Paginação por limite crescente | 3853 | 🟢 |

## Estado Interno

`state.catalogo` (Produto[]), `state.catalogoEhExemplo`, `state.catalogoBusca`, `state.catalogoLimite`, `ultimaAcao` (undo de catálogo).

## Observabilidade

- `toast` com contagem de importados/ignorados.
- Sem logs remotos.

## Riscos e Lacunas

- 🔴 Formato rígido: arquivos com separador (CSV) não são suportados.
- 🟡 `slice(0,13)` assume código no início da linha, sem trim.
- 🟡 Sem validação de dígito verificador do EAN.
