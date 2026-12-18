---
schemaVersion: 1
generatedAt: 2026-12-13T20:36:00-03:00
reversa:
  version: "desconhecida"
kind: target_domain_model
producedBy: designer
hash: "sha256:e364e7600477efd267b99a05e2ed234aa36a83dc99091610320d6d8288810147"
---

# Target Domain Model

> Modelo de domínio do sistema novo. Rastreabilidade explícita para o legado (em `_reversa_sdd/domain.md` ou equivalente).

## Aggregates

### AGG-NotaFiscal
- **Aggregate root**: NotaFiscal (`state.notaAtual`)
- **Invariantes**:
  - Chave NFe com 44 dígitos e DV módulo 11 válido.
  - Só vai à revisão com fornecedor preenchido e valor total > 0.
  - Cada boleto tem linha digitável válida quando usada para derivar valor/vencimento.
- **Comandos aceitos**: `nota-continuar`, `usar-valor-venc`, `nota-revisar`, `nota-enviar`, `add-boleto`, `rm-boleto`.
- **Eventos publicados** (se paradigma event-driven): não aplicável.
- **Origem no legado**: `_reversa_sdd/notas-fiscais/`, `domain.md` § 3.1–3.2.

### AGG-Coleta
- **Aggregate root**: Coleta (`state.coletas[tipo]`, uma por tipo)
- **Invariantes**:
  - No máximo uma coleta ativa por tipo.
  - Todo item tem ao menos 1 lançamento; lançamentos são quantidades.
  - Devolução não revisa sem fornecedor.
  - Salvar/enviar gera protocolo e limpa a coleta ativa do tipo.
- **Comandos aceitos**: `adicionarProdutoPeloScanner`, `add-item`, `inc-qtd`, `dec-qtd`, `salvar-validade-item`, `edit-lanc`, `rm-lanc`, `add-lanc`, `coleta-revisar`, `salvar-coleta`, `coleta-enviar`, `pausar-coleta`.
- **Eventos publicados**: não aplicável.
- **Origem no legado**: `_reversa_sdd/coletas/`, `domain.md` § 3.3.

### AGG-ControleValidade
- **Aggregate root**: `state.controleValidade[]`
- **Invariantes**:
  - Item exige código e data de validade.
  - Identidade lógica `codigo|validade` (mesmo produto com datas diferentes é item diferente).
  - Status só entre os valores de `CV_STATUS`.
- **Comandos aceitos**: `cv-incluir`, `cv-salvar`, `cv-status`, `cv-editar`, `cv-exportar`.
- **Origem no legado**: cópia E (`controleValidade`), derivado de `coletas` tipo validade.

### AGG-Catalogo
- **Aggregate root**: Catálogo (`state.catalogo[]`)
- **Invariantes**:
  - Cada produto tem código (EAN-13) e descrição; unicidade por código.
  - Importação posicional: 13 primeiros caracteres + descrição não vazia.
  - Primeira importação substitui o exemplo; as seguintes fazem merge "último vence".
- **Comandos aceitos**: `import-catalogo`, `prod-add-coleta`, `remover-catalogo-exemplo`, `restaurar-catalogo`, `catalogo-mais`.
- **Origem no legado**: `_reversa_sdd/catalogo-produtos/`, `domain.md` § 3.4.

### AGG-Historico
- **Aggregate root**: `state.coletasSalvas[]` + `state.notasSalvas[]`
- **Invariantes**:
  - Coleta salva é snapshot imutável dos itens no momento do salvamento.
  - Nota salva só existe após envio OK.
  - Cada registro guarda `data` e `autor` (operador ativo).
- **Comandos aceitos**: `tab-historico`, `copiar-chave-hist`, + exclusão, backup, busca (BR-MIGRAR-030/031).
- **Origem no legado**: `_reversa_sdd/historico/`, `domain.md` § 3.3/3.5.

### AGG-PerfilCadastro
- **Aggregate root**: Perfil ativo (`state.perfilAtivo`) + `state.perfis[]`
- **Invariantes**:
  - WhatsApp armazenado apenas com dígitos.
  - Chip da topbar reflete filial/gerente ou "pendente".
  - Empresas/filiais vêm do `state`, não do código.
- **Comandos aceitos**: `input-filial`, `change-empresa`, `salvar-cadastro`, `limpar-cadastro`, `undo`.
- **Origem no legado**: `_reversa_sdd/configuracao-empresa/`, `permissions.md`.

### AGG-Licenca
- **Aggregate root**: `state.licenca`
- **Invariantes**:
  - Operações protegidas exigem licença válida (`licencaPermite()`).
  - A chave privada emissora nunca está no APK.
- **Comandos aceitos**: validação na abertura; entrada de chave.
- **Origem no legado**: cópia E (novo em relação às specs).

## Entidades

| Entidade | Aggregate dono | Atributos principais | Origem no legado |
|---|---|---|---|
| Produto | AGG-Catalogo | `codigo`, `descricao` | `catalogo-produtos` |
| Coleta | AGG-Coleta | `tipo`, `fornecedor`, `itens[]`, `observacao`, `iniciadaEm` | `coletas` |
| ItemColeta | AGG-Coleta | `codigo`, `descricao`, `tipo`, `lancamentos[]`, `validade` | `coletas` |
| Lancamento | AGG-Coleta | quantidade (inteiro ou decimal KG) | `coletas` |
| ControleValidadeItem | AGG-ControleValidade | `id`, `codigo`, `descricao`, `validade`, `preco`, `qtd`, `estoque`, `departamentoId`, `lote`, `fornecedor`, `obs`, `status` | cópia E |
| NotaFiscal | AGG-NotaFiscal | `chave`, `fornecedor`, `valorTotal`, `boletos[]`, `observacao` | `notas-fiscais` |
| Boleto | AGG-NotaFiscal | `linha`, `valor`, `vencimento`, `obs` | `notas-fiscais` |
| ColetaSalva | AGG-Historico | `protocolo`, `data`, `tipo`, `fornecedor`, `arquivoNome`, `linhas`, `produtos`, `unidades`, `itens[]`, `autor` | `historico` |
| NotaSalva | AGG-Historico | `numero`, `serie`, `fornecedor`, `valor`, `parcelas`, `chave`, `data`, `autor` | `historico` |
| Perfil | AGG-PerfilCadastro | `id`, `nome`, `filial`, `gerente`, `empresaId`, `whatsapp` | `configuracao-empresa` + Q15 |
| Empresa/Filial | AGG-PerfilCadastro | `id`, `nome`, filiais | `configuracao-empresa` + Q14 |

## Value objects

| Value object | Atributos | Validações | Origem |
|---|---|---|---|
| EAN13 | 13 dígitos | normaliza zeros à esquerda; >13 usa os 13 últimos | `padEAN13` |
| ChaveNFe | 44 dígitos | DV módulo 11, `dv ≥ 10 → 0` | `validarChaveNFe` |
| LinhaDigitavel | 47/48/44 dígitos | módulo 10/11 conforme tipo | `validarLinha47/48` |
| FatorVencimento | inteiro | base 2022-05-29; `< 1000 → null` | `fatorParaData` |
| Protocolo | `VD-<timestamp36>-<aleatório>` | gerado ao salvar/enviar | `coletas` |
| Quantidade | inteiro ou decimal | decimal só em modo KG configurado | Q6 |
| DataValidade | `YYYY-MM-DD` | obrigatória no controle e na coleta validade | `coletas` |
| Preco | número | sem arredondamento na exibição | Q1 |
| Autor | nome/ID do operador | obrigatório em registros salvos | Q11 |

## Eventos de domínio

> Seção obrigatória se o paradigma é event-driven ou híbrido.

Não aplicável: o paradigma escolhido é procedural/imperativo. As transições relevantes (nota enviada, coleta salva, item de validade alterado) são comandos síncronos com persistência imediata.

## Regras de domínio

> Mapeamento de regras vindas de `target_business_rules.md` (apenas as MIGRAR) para os aggregates / serviços onde elas vivem agora.

| Regra (ID) | Local no domínio novo | Origem (target_business_rules.md) |
|---|---|---|
| BR-MIGRAR-001 | AGG-NotaFiscal.invariante chave válida (VO ChaveNFe) | BR-MIGRAR-001 |
| BR-MIGRAR-002 | AGG-NotaFiscal comando `nota-revisar` | BR-MIGRAR-002 |
| BR-MIGRAR-003 | AGG-NotaFiscal entidade Boleto | BR-MIGRAR-003 |
| BR-MIGRAR-004 | AGG-NotaFiscal VO LinhaDigitavel | BR-MIGRAR-004 |
| BR-MIGRAR-005 | AGG-NotaFiscal VO FatorVencimento | BR-MIGRAR-005 |
| BR-MIGRAR-006 | AGG-NotaFiscal `msgNota` | BR-MIGRAR-006 |
| BR-MIGRAR-007 | AGG-NotaFiscal VO Preco / exibição CNPJ | BR-MIGRAR-007 |
| BR-MIGRAR-008 | AGG-NotaFiscal transição para AGG-Historico | BR-MIGRAR-008 |
| BR-MIGRAR-009 | AGG-Coleta identidade por tipo | BR-MIGRAR-009 |
| BR-MIGRAR-010 | AGG-Coleta `adicionarProdutoPeloScanner` | BR-MIGRAR-010 |
| BR-MIGRAR-011 | AGG-Coleta `somaItem`/`unidadesCol` | BR-MIGRAR-011 |
| BR-MIGRAR-012 | AGG-Historico retenção ilimitada + exclusão | BR-MIGRAR-012 |
| BR-MIGRAR-013 | AGG-Coleta VO Quantidade | BR-MIGRAR-013 |
| BR-MIGRAR-014 | AGG-Coleta `conteudoArquivoCol`/`nomeArquivoColeta` | BR-MIGRAR-014 |
| BR-MIGRAR-015 | AGG-Coleta transição de fechamento (VO Protocolo) | BR-MIGRAR-015 |
| BR-MIGRAR-016 | AGG-Coleta invariante devolução com fornecedor | BR-MIGRAR-016 |
| BR-MIGRAR-017 | Kernel persistência no `beforeunload` | BR-MIGRAR-017 |
| BR-MIGRAR-018 | AGG-Coleta filtros/ordenação/soma | BR-MIGRAR-018 |
| BR-MIGRAR-019 | AGG-Catalogo entidade Produto | BR-MIGRAR-019 |
| BR-MIGRAR-020 | AGG-Catalogo VO importação posicional | BR-MIGRAR-020 |
| BR-MIGRAR-021 | AGG-Catalogo invariante merge por código | BR-MIGRAR-021 |
| BR-MIGRAR-022 | AGG-Catalogo paginação + undo | BR-MIGRAR-022 |
| BR-MIGRAR-023 | BC-Compartilhamento VO destino WhatsApp | BR-MIGRAR-023 |
| BR-MIGRAR-024 | BC-Compartilhamento estratégia de envio | BR-MIGRAR-024 |
| BR-MIGRAR-025 | BC-Compartilhamento por fluxo (nota/coleta) | BR-MIGRAR-025 |
| BR-MIGRAR-026 | AGG-PerfilCadastro identidade da topbar | BR-MIGRAR-026 |
| BR-MIGRAR-027 | AGG-PerfilCadastro preferências tema/som | BR-MIGRAR-027 |
| BR-MIGRAR-028 | AGG-PerfilCadastro lista de empresas | BR-MIGRAR-028 |
| BR-MIGRAR-029 | AGG-PerfilCadastro múltiplos perfis | BR-MIGRAR-029 |
| BR-MIGRAR-030 | AGG-Historico exclusão + backup | BR-MIGRAR-030 |
| BR-MIGRAR-031 | AGG-Historico busca + VO Autor | BR-MIGRAR-031 |
| BR-MIGRAR-032 | AGG-Historico limite de exibição por aba | BR-MIGRAR-032 |
| BR-MIGRAR-033 | AGG-Historico sem sincronização (restrição) | BR-MIGRAR-033 |
| BR-MIGRAR-034 | BC-PWA registro condicional do SW | BR-MIGRAR-034 |
| BR-MIGRAR-035 | BC-PWA manifesto | BR-MIGRAR-035 |
| BR-MIGRAR-036 | BC-Scanner libs vendorizadas | BR-MIGRAR-036 |
| BR-MIGRAR-037 | BC-PWA aviso de nova versão | BR-MIGRAR-037 |
| BR-MIGRAR-038 | BC-Scanner cascata de rotas | BR-MIGRAR-038 |
| BR-MIGRAR-039 | BC-Scanner loop/debounce/modos | BR-MIGRAR-039 |
| BR-MIGRAR-040 | BC-Scanner pasta temporária de fotos | BR-MIGRAR-040 |
| BR-MIGRAR-041 | Kernel persistência e migração | BR-MIGRAR-041 |
| BR-MIGRAR-042 | Kernel recuperação de erro no boot | BR-MIGRAR-042 |
| BR-MIGRAR-043 | Kernel undo de 1 nível | BR-MIGRAR-043 |

## Rastreabilidade para o legado

| Elemento novo | Origem no legado | Tipo de mapeamento |
|---|---|---|
| AGG-NotaFiscal | `_reversa_sdd/notas-fiscais/` + `domain.md` § 3.1–3.2 | 1-para-1 |
| AGG-Coleta | `_reversa_sdd/coletas/` + `domain.md` § 3.3 | 1-para-1 |
| AGG-ControleValidade | cópia E (controle de validade) | novo (não está nas specs) |
| AGG-Catalogo | `_reversa_sdd/catalogo-produtos/` + `domain.md` § 3.4 | 1-para-1 |
| AGG-Historico | `_reversa_sdd/historico/` | 1-para-1 |
| AGG-PerfilCadastro | `_reversa_sdd/configuracao-empresa/` + `permissions.md` | fundido (cadastro + perfis) |
| AGG-Licenca | cópia E (`licenca/`) | novo |
| Kernel | várias utilidades/persistência do `index.html` | fundido |

## Notas

O modelo é intencionalmente léxico (funções e objetos simples), não um DDD cerimonial: aggregates aqui são agrupamentos de invariantes no `state`, não classes com repositórios.
