---
schemaVersion: 1
generatedAt: 2026-12-13T20:30:00-03:00
reversa:
  version: "desconhecida"
kind: target_business_rules
producedBy: curator
hash: "sha256:13a8e91cb15bab59c1a18fd3c014d6342bbd1805be2bbbced39695bd5d163d03"
---

# Target Business Rules

> Catálogo das regras de negócio do legado com decisão de migração: MIGRAR, DESCARTAR ou DECISÃO HUMANA.
> Cada item rastreia para a origem em `_reversa_sdd/` e respeita o `paradigm_decision.md`.

## Resumo

- Total de regras analisadas: 57
- MIGRAR: 43
- DESCARTAR: 6 (detalhe em `discard_log.md`)
- DECISÃO HUMANA: 8

## Regras MIGRAR

### BR-MIGRAR-001
- **Origem**: `_reversa_sdd/notas-fiscais/requirements.md` § Regras de Negócio; `_reversa_sdd/domain.md` § 3.1 (NF-1, NF-2, NF-3)
- **Confiança original**: 🟢
- **Descrição**: Chave NFe exige 44 dígitos e DV módulo 11 (pesos 2→9 da direita; `dv ≥ 10 → 0`); a chave codifica UF, AAMM, CNPJ, modelo, série, número, tpEmis, cNF e DV.
- **Justificativa de migração**: regra core do fluxo de notas, confirmada no código.
- **Compatibilidade com paradigma alvo**: manter como função pura de validação, já coberta por `tests/validadores.test.js`.

### BR-MIGRAR-002
- **Origem**: `_reversa_sdd/notas-fiscais/requirements.md` § Regras de Negócio (NF-4)
- **Confiança original**: 🟢
- **Descrição**: Só avança para revisão com chave válida, fornecedor preenchido e valor total > 0 (aceita vírgula decimal).
- **Justificativa de migração**: gate do wizard de nota.
- **Compatibilidade com paradigma alvo**: mantém `podeIrRevisarNota()` como função de decisão.

### BR-MIGRAR-003
- **Origem**: `_reversa_sdd/notas-fiscais/requirements.md` § Regras de Negócio; § RF-04/RF-06
- **Confiança original**: 🟢
- **Descrição**: Boletos são opcionais e múltiplos (linha digitável, valor, vencimento) e podem preencher valor/vencimento a partir da linha válida.
- **Justificativa de migração**: composição 1:N faz parte do caso de uso da nota.
- **Compatibilidade com paradigma alvo**: manter o array de boletos no `state.notaAtual`.

### BR-MIGRAR-004
- **Origem**: `_reversa_sdd/notas-fiscais/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.2 (BO-1, BO-2, BO-3)
- **Confiança original**: 🟢
- **Descrição**: Código de barras de boleto com 44 dígitos tem DV módulo 11 (posição 5; `dv ∈ {0,10,11} → 1`); linha 47 valida três campos por módulo 10 + DV geral módulo 11; linha 48 (concessionária) usa módulo 10 ou 11 de concessionária conforme o primeiro dígito do segmento.
- **Justificativa de migração**: validações de domínio corretas e essenciais.
- **Compatibilidade com paradigma alvo**: funções puras; manter testes.

### BR-MIGRAR-005
- **Origem**: `_reversa_sdd/notas-fiscais/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.2 (BO-4)
- **Confiança original**: 🟢
- **Descrição**: Vencimento = data base FEBRABAN `2022-05-29` + fator em dias; fator ausente ou < 1000 retorna sem vencimento.
- **Justificativa de migração**: derivação usada no boleto da nota.
- **Compatibilidade com paradigma alvo**: manter `fatorParaData()` testada.

### BR-MIGRAR-006
- **Origem**: `_reversa_sdd/notas-fiscais/requirements.md` § Regras (NF-7)
- **Confiança original**: 🟢
- **Descrição**: A mensagem da nota inclui filial, gerente, fornecedor, número/série, valor total, chave, CNPJ do emitente e boletos.
- **Justificativa de migração**: é o entregável do fluxo de nota.
- **Compatibilidade com paradigma alvo**: template de string mantido.

### BR-MIGRAR-007
- **Origem**: `_reversa_sdd/notas-fiscais/requirements.md` § Regras (Q1, Q2)
- **Confiança original**: 🟢
- **Descrição**: Valores monetários exibidos sem arredondamento; CNPJ do emitente apenas exibido, sem validação de DV.
- **Justificativa de migração**: decisões explícitas do usuário.
- **Compatibilidade com paradigma alvo**: mantém formatação atual.

### BR-MIGRAR-008
- **Origem**: `_reversa_sdd/notas-fiscais/requirements.md` § Regras (Q3, Q4)
- **Confiança original**: 🟢
- **Descrição**: A nota só entra no histórico quando o envio retorna OK; o rascunho persiste até a conclusão do envio.
- **Justificativa de migração**: evita histórico de envio cancelado/falho.
- **Compatibilidade com paradigma alvo**: mantém `resultadoEnvio` e `notasSalvas`.

### BR-MIGRAR-009
- **Origem**: `_reversa_sdd/coletas/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.3 (CO-1, CO-2)
- **Confiança original**: 🟢
- **Descrição**: Existem exatamente 3 tipos de coleta (`inventario`, `devolucao`, `validade`) e uma coleta ativa por tipo em `state.coletas[tipo]`.
- **Justificativa de migração**: estrutura central do módulo.
- **Compatibilidade com paradigma alvo**: mantém `TIPOS_ITEM` e `colecaoAtiva()`.

### BR-MIGRAR-010
- **Origem**: `_reversa_sdd/coletas/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.3 (CO-3, CO-4)
- **Confiança original**: 🟢
- **Descrição**: O scanner normaliza o EAN para 13 dígitos (zeros à esquerda; >13 → 13 últimos); item existente recebe +1 lançamento, item novo usa a descrição do catálogo (ou vazia) e 1 lançamento.
- **Justificativa de migração**: núcleo da coleta.
- **Compatibilidade com paradigma alvo**: `adicionarProdutoPeloScanner()` mantida; o novo aviso de catálogo é um passo anterior opcional.

### BR-MIGRAR-011
- **Origem**: `_reversa_sdd/coletas/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.3 (CO-4)
- **Confiança original**: 🟢
- **Descrição**: `somaItem` soma os lançamentos numéricos e `unidadesCol` totaliza a coleta; modo soma agrupa por item e o detalhado lista por lançamento.
- **Justificativa de migração**: cálculos exibidos na revisão e no relatório.
- **Compatibilidade com paradigma alvo**: funções puras mantidas (`totalEntrada`, `totalColetadoEntrada` já testadas).

### BR-MIGRAR-012
- **Origem**: `_reversa_sdd/coletas/requirements.md` § Regras (Q5); `_reversa_sdd/questions.md` Q5
- **Confiança original**: 🟢
- **Descrição**: Sem limite de coletas salvas; exportação livre a qualquer momento; a base só é apagada por ação explícita "Excluir Base de Dados" com confirmação.
- **Justificativa de migração**: substitui o limite legado de 30.
- **Compatibilidade com paradigma alvo**: remove o `slice(-30)` do legado.

### BR-MIGRAR-013
- **Origem**: `_reversa_sdd/coletas/requirements.md` § Regras (Q6)
- **Confiança original**: 🟢
- **Descrição**: Quantidade inteira por padrão; decimais (peso) apenas quando o usuário configura "Estoque KG" e informa.
- **Justificativa de migração**: decisão explícita do usuário.
- **Compatibilidade com paradigma alvo**: mantém `parseInt` no modo padrão e validação extra no modo KG.

### BR-MIGRAR-014
- **Origem**: `_reversa_sdd/coletas/requirements.md` § Regras (Q8); `_reversa_sdd/domain.md` § 3.3 (CO-10, CO-11)
- **Confiança original**: 🟢
- **Descrição**: Arquivo `.txt` no formato `EAN13;qtd` (CRLF); a validade não vai no arquivo e é exibida em histórico/relatório/mensagens. Nome: `Inventario|Validade|Coleta-AAAAMMDD-HHMMSSmmm.txt`.
- **Justificativa de migração**: contrato de integração com planilhas.
- **Compatibilidade com paradigma alvo**: mantém `conteudoArquivoCol()` e `nomeArquivoColeta()`.

### BR-MIGRAR-015
- **Origem**: `_reversa_sdd/coletas/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.3 (CO-9)
- **Confiança original**: 🟢
- **Descrição**: Salvar/enviar gera protocolo `VD-*` (timestamp36 + aleatório), baixa o arquivo e limpa a coleta ativa do tipo.
- **Justificativa de migração**: fechamento do ciclo da coleta.
- **Compatibilidade com paradigma alvo**: mantém `protocolo()` e `coleta-salvar-final`.

### BR-MIGRAR-016
- **Origem**: `_reversa_sdd/coletas/requirements.md` § Regras (Q7); `_reversa_sdd/domain.md` § 3.3 (CO-12)
- **Confiança original**: 🟢
- **Descrição**: Devolução exige fornecedor para revisar; o fornecedor pode ser sugerido a partir do histórico.
- **Justificativa de migração**: regra de negócio confirmada.
- **Compatibilidade com paradigma alvo**: mantém bloqueio na revisão e `sugerir-fornecedor`.

### BR-MIGRAR-017
- **Origem**: `_reversa_sdd/coletas/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.3 (CO-7)
- **Confiança original**: 🟢
- **Descrição**: Coletas com itens são persistidas no `beforeunload`, permitindo retomar ao reabrir.
- **Justificativa de migração**: proteção contra perda de trabalho.
- **Compatibilidade com paradigma alvo**: mantém `salvarEstado` no evento.

### BR-MIGRAR-018
- **Origem**: `_reversa_sdd/coletas/requirements.md` § RF-05/RF-06; `_reversa_sdd/domain.md` § 3.3 (CO-5, CO-6)
- **Confiança original**: 🟢
- **Descrição**: A lista da coleta permite filtro por tipo/texto, ordenação (coleta/alfabética/quantidade) e alternância entre modo soma e compacto.
- **Justificativa de migração**: usabilidade operacional.
- **Compatibilidade com paradigma alvo**: mantém `filtrarItens`/`ordenarItens` e toggles.

### BR-MIGRAR-019
- **Origem**: `_reversa_sdd/catalogo-produtos/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.4 (CA-1)
- **Confiança original**: 🟢
- **Descrição**: Produto do catálogo é `{codigo: EAN-13, descricao}`; existe catálogo de exemplo no primeiro uso.
- **Justificativa de migração**: base das coletas.
- **Compatibilidade com paradigma alvo**: mantém `state.catalogo` e seed.

### BR-MIGRAR-020
- **Origem**: `_reversa_sdd/catalogo-produtos/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.4 (CA-2, CA-3)
- **Confiança original**: 🟢
- **Descrição**: Importação lê o arquivo em ISO-8859-1; cada linha = 13 primeiros caracteres (código, `^\d{13}$`) + descrição não vazia; linhas inválidas são ignoradas e contadas.
- **Justificativa de migração**: formato real dos arquivos do varejo.
- **Compatibilidade com paradigma alvo**: mantém `FileReader.readAsText(file,'ISO-8859-1')`.

### BR-MIGRAR-021
- **Origem**: `_reversa_sdd/catalogo-produtos/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.4 (CA-4)
- **Confiança original**: 🟢
- **Descrição**: A primeira importação substitui o catálogo de exemplo (`catalogoEhExemplo=true`); as seguintes fazem merge por código com "último vence".
- **Justificativa de migração**: evita duplicatas e mantém o seed inicial.
- **Compatibilidade com paradigma alvo**: mantém o mapa de dedupe.

### BR-MIGRAR-022
- **Origem**: `_reversa_sdd/catalogo-produtos/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.4 (CA-5, CA-6)
- **Confiança original**: 🟢
- **Descrição**: A listagem renderiza no máximo 120 itens com "carregar mais" (+120); remover/restaurar o catálogo é reversível por undo de 1 nível.
- **Justificativa de migração**: performance e recuperação de erro.
- **Compatibilidade com paradigma alvo**: mantém `catalogoLimite` e `ultimaAcao`.

### BR-MIGRAR-023
- **Origem**: `_reversa_sdd/compartilhamento-whatsapp/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.5 (EN-3)
- **Confiança original**: 🟢
- **Descrição**: O destino do WhatsApp vem do cadastro, normalizado para dígitos; vazio gera `wa.me/?text=` (usuário escolhe o contato).
- **Justificativa de migração**: rota de entrega sem backend.
- **Compatibilidade com paradigma alvo**: mantém `linkWhatsApp()`.

### BR-MIGRAR-024
- **Origem**: `_reversa_sdd/compartilhamento-whatsapp/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.5 (EN-1, EN-5)
- **Confiança original**: 🟢
- **Descrição**: Envio usa `navigator.share` com anexo quando `canShare({files})`; senão baixa o `.txt` e abre `wa.me`. `AbortError` (cancelamento) não é falha nem sucesso e não move a coleta para o histórico.
- **Justificativa de migração**: estratégia de entrega comprovada no aparelho.
- **Compatibilidade com paradigma alvo**: mantém `compartilharComAnexo`/`planoB`.

### BR-MIGRAR-025
- **Origem**: `_reversa_sdd/compartilhamento-whatsapp/requirements.md` § Regras
- **Confiança original**: 🟢
- **Descrição**: Notas usam share somente de texto; coletas usam share com anexo `.txt` (nome e conteúdo de `nomeArquivoColeta`/`conteudoArquivoCol`).
- **Justificativa de migração**: comportamento por fluxo.
- **Compatibilidade com paradigma alvo**: mantém `enviarNota` vs `compartilharComAnexo`.

### BR-MIGRAR-026
- **Origem**: `_reversa_sdd/configuracao-empresa/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.6 (CD-1, CD-3)
- **Confiança original**: 🟢
- **Descrição**: Filial + gerente preenchidos ativam o chip da topbar; sem eles o chip fica "pendente". O WhatsApp é gravado apenas com dígitos.
- **Justificativa de migração**: identidade das mensagens.
- **Compatibilidade com paradigma alvo**: mantém `renderTopbar()` e handlers de input.

### BR-MIGRAR-027
- **Origem**: `_reversa_sdd/configuracao-empresa/requirements.md` § Regras
- **Confiança original**: 🟢
- **Descrição**: O tema (claro/escuro) persiste e atualiza o `theme-color`; o som (beeps) é alternável e persistido.
- **Justificativa de migração**: preferências do operador.
- **Compatibilidade com paradigma alvo**: mantém `aplicarTema()` e `toggle-som`.

### BR-MIGRAR-028
- **Origem**: `_reversa_sdd/configuracao-empresa/requirements.md` § Regras (Q14)
- **Confiança original**: 🟢
- **Descrição**: Empresas e filiais devem ser configuráveis fora do código (legado tinha 3 empresas fixas).
- **Justificativa de migração**: decisão explícita do usuário.
- **Compatibilidade com paradigma alvo**: mantém a UI procedural; a lista passa a vir do `state`.

### BR-MIGRAR-029
- **Origem**: `_reversa_sdd/configuracao-empresa/requirements.md` § Regras (Q15)
- **Confiança original**: 🟢
- **Descrição**: O aparelho suporta múltiplos perfis/operadores, com separação de dados por perfil.
- **Justificativa de migração**: decisão explícita do usuário.
- **Compatibilidade com paradigma alvo**: `state.perfis` + perfil ativo; sem RBAC completo.

### BR-MIGRAR-030
- **Origem**: `_reversa_sdd/historico/requirements.md` § Regras (Q9, Q10)
- **Confiança original**: 🟢
- **Descrição**: O histórico é editável (registros podem ser excluídos) e deve haver exportação/backup do histórico completo.
- **Justificativa de migração**: decisões explícitas do usuário.
- **Compatibilidade com paradigma alvo**: exclusão com confirmação; exportação via arquivo/JSON local.

### BR-MIGRAR-031
- **Origem**: `_reversa_sdd/historico/requirements.md` § Regras (Q11)
- **Confiança original**: 🟢
- **Descrição**: Busca/filtro (data, tipo, fornecedor) e trilha de auditoria com o autor (operador) de cada registro, implementados de forma leve sobre os dados já carregados.
- **Justificativa de migração**: decisão explícita do usuário com restrição de pegada.
- **Compatibilidade com paradigma alvo**: campo curto `autor` + filtro em memória, sem índice persistido.

### BR-MIGRAR-032
- **Origem**: `_reversa_sdd/historico/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.3
- **Confiança original**: 🟢
- **Descrição**: Cada aba do histórico exibe no máximo 30 registros, do mais recente para o mais antigo; a aba ativa persiste em `state.historicoAba`.
- **Justificativa de migração**: comportamento atual de exibição (o limite de armazenamento foi removido na BR-MIGRAR-012).
- **Compatibilidade com paradigma alvo**: `reverse().slice(0,30)` mantido; ver BR-HUMANA-003.

### BR-MIGRAR-033
- **Origem**: `_reversa_sdd/historico/requirements.md` § Regras (Q16)
- **Confiança original**: 🟢
- **Descrição**: Sem sincronização entre aparelhos/filiais nesta versão; sincronização com dashboard é evolução futura.
- **Justificativa de migração**: restrição de escopo explícita.
- **Compatibilidade com paradigma alvo**: mantém `localStorage` como fonte única.

### BR-MIGRAR-034
- **Origem**: `_reversa_sdd/pwa-offline/requirements.md` § Regras; `_reversa_sdd/domain.md` § 3.7 (SI-3, SI-4)
- **Confiança original**: 🟢
- **Descrição**: O service worker só é registrado se `'serviceWorker' in navigator`, protocolo `http(s)` e **sem** `window.AndroidScanner`. Estratégia cache-first para GET same-origin, fallback para `index.html` cacheado, e limpeza de caches antigos na ativação.
- **Justificativa de migração**: offline no navegador/PWA sem conflitar com o APK.
- **Compatibilidade com paradigma alvo**: mantém `sw.js` e o registro condicional.

### BR-MIGRAR-035
- **Origem**: `_reversa_sdd/pwa-offline/requirements.md` § Regras
- **Confiança original**: 🟢
- **Descrição**: O manifesto declara `standalone`, `portrait`, `pt-BR`, ícones 192/512 e `start_url` / `scope` no diretório do app.
- **Justificativa de migração**: instalabilidade do PWA.
- **Compatibilidade com paradigma alvo**: `manifest.webmanifest` mantido (ajustar `start_url` para `indexoficial.html`).

### BR-MIGRAR-036
- **Origem**: `_reversa_sdd/pwa-offline/requirements.md` § Regras (Q12); `_reversa_sdd/scanner-codigos/requirements.md` § Regras
- **Confiança original**: 🟢
- **Descrição**: As bibliotecas de leitura (Boletos-desc-br, JsQR e a de DANFE) devem ser empacotadas localmente para funcionar offline; o [ESCANEAR] e o [FOTO] devem coexistir.
- **Justificativa de migração**: decisão explícita do usuário; diferencial do app.
- **Compatibilidade com paradigma alvo**: manter `HTML/vendor/` local e as duas rotas.

### BR-MIGRAR-037
- **Origem**: `_reversa_sdd/pwa-offline/requirements.md` § Regras (Q13)
- **Confiança original**: 🟡
- **Descrição**: Deve haver aviso de "nova versão disponível" e política de invalidação de cache (versão em `CACHE_NAME` + prompt de atualização, sem interromper coleta em andamento).
- **Justificativa de migração**: proposta do Revisor aceita como base.
- **Compatibilidade com paradigma alvo**: `onupdatefound`/`waiting` + toast "Nova versão"; validar na codificação.

### BR-MIGRAR-038
- **Origem**: `_reversa_sdd/scanner-codigos/requirements.md` § Regras; `_reversa_sdd/architecture.md` § 5
- **Confiança original**: 🟢
- **Descrição**: A leitura usa a rota disponível em cascata: scanner nativo (`AndroidScanner`/`ViaNativeScanner`) > `BarcodeDetector` + `getUserMedia` > foto (ZXing) > digitação manual.
- **Justificativa de migração**: degradação graciosa entre aparelhos.
- **Compatibilidade com paradigma alvo**: mantém `abrirScannerGenerico`/`abrirFotoGenerica`.

### BR-MIGRAR-039
- **Origem**: `_reversa_sdd/scanner-codigos/requirements.md` § Regras; `_reversa_sdd/flowcharts/scanner-codigos-processarFrameScanner.md`
- **Confiança original**: 🟢
- **Descrição**: Leitura contínua aceita um código como novo apenas se diferir do último ou após 4 frames sem leitura; modo single encerra no primeiro código e multi acumula; câmera exige contexto seguro, `facingMode: environment`, e flash só quando a track expõe `torch`.
- **Justificativa de migração**: evita duplicidade de bipes e garante fallback.
- **Compatibilidade com paradigma alvo**: mantém `_scanner` (estado transitório não persistido).

### BR-MIGRAR-040
- **Origem**: `_reversa_sdd/scanner-codigos/requirements.md` § Regras (Q12)
- **Confiança original**: 🟢
- **Descrição**: Fotos capturadas para leitura vão para uma pasta temporária (privada), não para a galeria do aparelho.
- **Justificativa de migração**: decisão explícita do usuário.
- **Compatibilidade com paradigma alvo**: mantém `FotoProvider`/`cache/fotos` no invólucro Android.

### BR-MIGRAR-041
- **Origem**: `_reversa_sdd/domain.md` § 3.7 (SI-1, SI-2)
- **Confiança original**: 🟢
- **Descrição**: Persistência exclusiva em `localStorage` sob `viaDocumentos_v12`, com leitura de fallback v11 → v10 e migração campo a campo validando tipo (campo inválido/ausente herda o default).
- **Justificativa de migração**: evita perda de dados na atualização do app oficial.
- **Compatibilidade com paradigma alvo**: manter a função tolerante de migração.

### BR-MIGRAR-042
- **Origem**: `_reversa_sdd/domain.md` § 3.7 (SI-6)
- **Confiança original**: 🟢
- **Descrição**: Erro no boot mostra painel com "Recarregar" e "Restaurar exemplo" (remove a chave do storage).
- **Justificativa de migração**: recuperação de falha no aparelho do operador.
- **Compatibilidade com paradigma alvo**: mantém try/catch do `inicializar()`.

### BR-MIGRAR-043
- **Origem**: `_reversa_sdd/domain.md` § 3.7 (SI-7)
- **Confiança original**: 🟢
- **Descrição**: Undo de 1 nível cobre cadastro, remoção de item e catálogo.
- **Justificativa de migração**: recuperação de ação acidental.
- **Compatibilidade com paradigma alvo**: mantém `ultimaAcao`; ver BR-HUMANA-004.

## Regras DESCARTAR (resumo)

| ID | Origem | Motivo curto | Vínculo a paradigma? |
|---|---|---|---|
| BR-DESCARTAR-001 | `_reversa_sdd/domain.md` § 3.3 (CO-8); `coletas/design.md` § Fluxos Alternativos | Limite de armazenamento de 30 coletas imposto pelo legado | não |
| BR-DESCARTAR-002 | `_reversa_sdd/architecture.md` § 5; `scanner-codigos/design.md` § Dependências | Dependência do ZXing-WASM via CDN (jsdelivr/unpkg) para leitura por foto | não |
| BR-DESCARTAR-003 | `_reversa_sdd/historico/requirements.md` § Visão Geral; `domain.md` § 3.6 | Histórico somente-leitura (sem exclusão/edição) | não |
| BR-DESCARTAR-004 | `_reversa_sdd/domain.md` § 3.6 (CD-2); `configuracao-empresa/design.md` | Lista de empresas/filiais hardcoded (`EMPRESAS` fixas) | não |
| BR-DESCARTAR-005 | `_reversa_sdd/permissions.md` § Papel implícito | Pressuposto de operador único, sem perfis | não |
| BR-DESCARTAR-006 | `_reversa_sdd/historico/requirements.md` § Regras (Q16) | Sincronização entre aparelhos/filiais no escopo atual | não |

> Detalhe completo em `discard_log.md`.

## Regras DECISÃO HUMANA

### BR-HUMANA-001
- **Origem**: `HTML/teste-E-controle-validade.html` (módulo de licença) + `_reversa_sdd/` não cobre licença
- **Tipo de ambiguidade**: 🔴 GAP (regra existe no app definitivo mas não nas specs)
- **Descrição**: O app E r8 tem portão de entrada por licença offline (`licenca/`), ausente das specs extraídas.
- **Opções**: (a) MIGRAR a licença como regra oficial; (b) remover o portão no app oficial.
- **Recomendação do Curator**: (a) MIGRAR — é o portão de entrada atual e protege a distribuição do APK.
- **Status**: RESOLVIDA (recomendação aceita; decisor: Junior; 2026-12-13)

### BR-HUMANA-002
- **Origem**: `HTML/teste-E-controle-validade.html` (aviso de catálogo) + pedido do usuário em 13/12/2026
- **Tipo de ambiguidade**: 🔴 GAP (implementado na E r8, não consta nas specs)
- **Descrição**: Após [ESCANEAR]/[FOTO] de produto, se o código não estiver no catálogo, exibir "Produto não cadastrado. Deseja prosseguir? [Sim]/[Não]" sem bloquear a coleta.
- **Opções**: (a) MIGRAR o aviso; (b) manter apenas o comportamento antigo (sem aviso).
- **Recomendação do Curator**: (a) MIGRAR — foi pedido e implementado; ajuda a detectar leitura errada.
- **Status**: RESOLVIDA (recomendação aceita; decisor: Junior; 2026-12-13)

### BR-HUMANA-003
- **Origem**: `_reversa_sdd/historico/design.md` § Riscos; `_reversa_sdd/architecture.md` § 6 (D-10)
- **Tipo de ambiguidade**: ⚠️ AMBÍGUA (limite de exibição de 30 por aba)
- **Descrição**: O histórico mostra só os 30 mais recentes por aba. Com armazenamento ilimitado, registros antigos ficam ocultos.
- **Opções**: (a) manter 30; (b) paginação/"carregar mais"; (c) busca já cobre.
- **Recomendação do Curator**: (b) paginação leve reutilizando o padrão do catálogo; (a) se quiser zero mudança.
- **Status**: RESOLVIDA (recomendação aceita; decisor: Junior; 2026-12-13)

### BR-HUMANA-004
- **Origem**: `_reversa_sdd/domain.md` § 3.7 (SI-7); `_reversa_sdd/architecture.md` § 6 (D-9)
- **Tipo de ambiguidade**: ⚠️ AMBÍGUA (profundidade do undo)
- **Descrição**: Undo tem apenas 1 nível.
- **Opções**: (a) manter 1 nível; (b) pilha de N níveis.
- **Recomendação do Curator**: (a) manter no oficial; (b) é melhoria futura.
- **Status**: RESOLVIDA (recomendação aceita; decisor: Junior; 2026-12-13)

### BR-HUMANA-005
- **Origem**: `_reversa_sdd/gaps.md` § Crítico (G-C2)
- **Tipo de ambiguidade**: 🔴 GAP (suíte de testes automatizados)
- **Descrição**: A suíte cobre hoje validadores e o catálogo do scanner (`tests/validadores.test.js`, `tests/produto-catalogo.test.js`), mas não os fluxos de UI.
- **Opções**: (a) criar suíte por unit; (b) aceitar cobertura parcial.
- **Recomendação do Curator**: (a) ampliar por unit conforme o plano de testes.
- **Status**: RESOLVIDA (recomendação aceita; decisor: Junior; 2026-12-13)

### BR-HUMANA-006
- **Origem**: `_reversa_sdd/gaps.md` § Crítico (G-C4)
- **Tipo de ambiguidade**: 🔴 GAP (unit dedicada de persistência/migração)
- **Descrição**: A migração v10→v12 aparece só em `tasks.md`.
- **Opções**: (a) criar unit dedicada; (b) manter documentada em BR-MIGRAR-041.
- **Recomendação do Curator**: (a) criar unit dedicada.
- **Status**: RESOLVIDA (recomendação aceita; decisor: Junior; 2026-12-13)

### BR-HUMANA-007
- **Origem**: `_reversa_sdd/gaps.md` § Cosmético (G-X1)
- **Tipo de ambiguidade**: 🔴 GAP (design system Metro)
- **Descrição**: O tema Metro não tem documento de design system próprio.
- **Opções**: (a) criar documento; (b) manter apenas ADR/CSS.
- **Recomendação do Curator**: (a) criar, útil para futuras implementações.
- **Status**: RESOLVIDA (recomendação aceita; decisor: Junior; 2026-12-13)

### BR-HUMANA-008
- **Origem**: `_reversa_sdd/architecture.md` § 6 (D-6); `_reversa_sdd/permissions.md` § Riscos (P-5)
- **Tipo de ambiguidade**: ⚠️ AMBÍGUA (backup completo vs apenas histórico)
- **Descrição**: `localStorage` sem backup completo; limpar os dados do WebView apaga tudo.
- **Opções**: (a) export/import completo do estado; (b) apenas o backup do histórico (BR-MIGRAR-030).
- **Recomendação do Curator**: (a) export/import completo, leve.
- **Status**: RESOLVIDA (recomendação aceita; decisor: Junior; 2026-12-13)

## Notas

- O paradigma não mudou (procedural → procedural), então nenhuma regra foi descartada por mudança de paradigma.
- Regras marcadas 🟢 nas specs já refletem as decisões Q1–Q17 do usuário; as que descrevem comportamento-alvo ainda não verificado na cópia E r8 devem ser validadas na codificação (ver `ambiguity_log.md`, REFERIDO À CODIFICAÇÃO).
- Itens técnicos (arquivo único, `innerHTML`, estado global) não são regras de negócio: seguem em `ambiguity_log.md` como referidos à codificação.
