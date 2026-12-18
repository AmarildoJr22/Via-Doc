# Domínio — Via Documentos Metro Edition

> Gerado pelo **Detective** em 2026-11-28. Nível: **detalhado**.
> ⚠️ O projeto **não é um repositório Git** — não há histórico de commits para arqueologia. Os "porquês" abaixo são inferidos do código (🟡) salvo onde o próprio código confirma (🟢).

## 1. Contexto de negócio

Aplicativo de **uso interno de rede varejista** para operações de loja executadas por **gerente de filial**, em dispositivo móvel, com foco em funcionar **offline** e **sem backend**. O operador registra três fluxos de trabalho:

1. **Notas fiscais** recebidas de fornecedores, com seus **boletos** de pagamento.
2. **Coletas** de estoque: inventário, devolução ao fornecedor e controle de validade.
3. **Catálogo local de produtos** (EAN-13 + descrição), base para as coletas.

O resultado de cada fluxo é **compartilhado por WhatsApp** (mensagem formatada + arquivo `.txt` anexo) ou baixado como arquivo. Não há servidor, banco de dados nem autenticação: os dados vivem no navegador do aparelho.

🟡 Inferido: o modelo "Empresa 1 — Matriz + 17 filiais / Empresa 2 — Matriz + 2 filiais / Empresa 3 — Matriz" sugere uma rede com 3 empresas e ~20 filiais; o app é distribuído por filial, cada aparelho com seus próprios dados.

## 2. Glossário

| Termo | Significado no sistema |
|-------|------------------------|
| **Filial** | Unidade da rede onde o operador está; exibida no chip da topbar e em todas as mensagens enviadas. |
| **Gerente** | Responsável pela filial; assinatura nas mensagens. |
| **Empresa** | Uma das 3 empresas fixas (`EMPRESAS`), selecionada no cadastro. |
| **Coleta** | Sessão de contagem/registro de produtos, de um dos 3 tipos. |
| **Inventário** (`inventario`) | Contagem de estoque (cor cobalt). |
| **Devolução** (`devolucao`) | Retorno de mercadoria ao fornecedor (cor mango); exige fornecedor. |
| **Validade** (`validade`) | Produtos com data de validade (cor magenta); cada lançamento carrega data. |
| **Lançamento** | Uma quantidade individual registrada para um item (permite múltiplas leituras do mesmo produto). |
| **Soma** | Modo de exibição que agrupa os lançamentos de um item em um total. |
| **Protocolo** | Identificador `VD-<timestamp36>-<aleatório>` gerado ao salvar/enviar uma coleta. |
| **Chave NFe** | Chave de acesso de 44 dígitos da nota fiscal eletrônica. |
| **Linha digitável** | Representação numérica do boleto (47 dígitos bancário, 48 concessionária). |
| **Fator de vencimento** | Número que, somado à data base FEBRABAN (2022-05-29), resulta no vencimento do boleto. |
| **Catálogo** | Lista local de produtos (EAN-13 + descrição), importável de arquivo texto. |
| **Seed de exemplo** | Catálogo fictício criado no primeiro uso, substituído na primeira importação real. |
| **Envio** | Ação de compartilhar mensagem/arquivo via Web Share ou WhatsApp. |
| **Bip** | Feedback sonoro de leitura de código (respeita `somAtivo`). |

## 3. Regras de negócio

### 3.1. Nota fiscal

| # | Regra | Evidência | Confiança |
|---|-------|-----------|-----------|
| NF-1 | A chave NFe deve ter exatamente 44 dígitos (máscara é ignorada). | `validarChaveNFe` (1759) | 🟢 |
| NF-2 | O DV da chave é calculado por módulo 11 com pesos cíclicos 2→9 da direita para a esquerda, sobre os 43 primeiros dígitos; `dv ≥ 10` vira `0`. | 1761-1764 | 🟢 |
| NF-3 | A chave codifica UF (2), AAMM (4), CNPJ (14), modelo (2), série (3), número (9), tipo de emissão (1), código numérico (8) e DV (1). | `extrairChaveNFe` (1766) | 🟢 |
| NF-4 | Só é possível avançar para revisão com chave válida, fornecedor preenchido e valor total > 0 (aceita vírgula como decimal). | `podeIrRevisarNota` (2874) | 🟢 |
| NF-5 | Boletos são opcionais e múltiplos; cada um tem linha digitável, valor e vencimento. | `renderNotaDados`, `add-boleto` | 🟢 |
| NF-6 | Ao revisar, a nota exibe checks individuais (chave, fornecedor, valor, boletos) e permite envio ou salvamento. | `renderNotaRevisar`/`renderCheck` (2881-2955) | 🟢 |
| NF-7 | A mensagem enviada inclui filial, gerente, fornecedor, número/série extraídos da chave, valor total, chave, CNPJ do emitente e boletos. | `msgNota` (2059) | 🟢 |

### 3.2. Boleto

| # | Regra | Evidência | Confiança |
|---|-------|-----------|-----------|
| BO-1 | Código de barras de boleto tem 44 dígitos; o DV (posição 5) é validado por módulo 11; `dv ∈ {0,10,11}` vira `1`. | `validarCodigoBarrasBoleto` (1786) | 🟢 |
| BO-2 | Linha digitável de 47 dígitos (bancário): três campos validados por módulo 10 + DV geral por módulo 11; dela se extrai fator e valor. | `validarLinha47` (1799) | 🟢 |
| BO-3 | Linha digitável de 48 dígitos (concessionária): 4 segmentos de 12; DV por módulo 10 se o segmento começa com 8/9, senão módulo 11 de concessionária. | `validarLinha48` (1812) | 🟢 |
| BO-4 | Vencimento = data base `2022-05-29` + fator dias; fator ausente ou < 1000 retorna `null` (sem vencimento). | `fatorParaData` (1822) | 🟢 |
| BO-5 | Ao ler a linha de um boleto, o sistema pode preencher automaticamente valor e vencimento (`usar-valor-venc`). | `ACOES['usar-valor-venc']` (3561) | 🟢 |

### 3.3. Coletas

| # | Regra | Evidência | Confiança |
|---|-------|-----------|-----------|
| CO-1 | Existem exatamente 3 tipos de coleta: `inventario`, `devolucao`, `validade`. | `TIPOS_ITEM` (1493) | 🟢 |
| CO-2 | Uma coleta ativa por tipo; coletas em andamento ficam em `state.coletas[tipo]`. | `colecaoAtiva` (1575) | 🟢 |
| CO-3 | Adicionar produto pelo scanner: normaliza o código para 13 dígitos (zeros à esquerda; se >13, mantém os 13 últimos); se o item já existe, adiciona **1 lançamento**; se não, cria item com descrição do catálogo (ou vazia). | `adicionarProdutoPeloScanner` (2513) | 🟢 |
| CO-4 | Um item pode ter múltiplos lançamentos; `somaItem` soma todos os lançamentos numéricos. | `somaItem` (1990) | 🟢 |
| CO-5 | Modo soma agrupa lançamentos por item; modo detalhado lista lançamento a lançamento. | `renderListaColetaInline` (4032) | 🟢 |
| CO-6 | Filtros: `todos` / por tipo de item; ordenação: ordem de coleta, alfabética, quantidade. | `filtrarItens`/`ordenarItens` (3145/3156) | 🟢 |
| CO-7 | Coletas com itens são persistidas automaticamente ao fechar/atualizar a página (`beforeunload`). | 4154-4158 | 🟢 |
| CO-8 | O histórico mantém **no máximo 30 coletas salvas** (descarta as mais antigas). | 3698, 3726, 3740 | 🟢 |
| CO-9 | Salvar/enviar uma coleta gera protocolo `VD-*`, baixa o arquivo `.txt` e limpa a coleta ativa do tipo. | 3692-3745 | 🟢 |
| CO-10 | Formato do arquivo: `EAN13;quantidade` (ou `EAN13;quantidade;validade` no tipo validade), separado por CRLF. | `conteudoArquivoCol` (1999) | 🟢 |
| CO-11 | Nome do arquivo: `Inventario-AAAAMMDD-HHMMSSmmm.txt`, `Validade-...`, `Coleta-...` (devolução). | `nomeArquivoColeta` (1721) | 🟢 |
| CO-12 | Devolução exige fornecedor (sugerido por histórico; `sugerir-fornecedor`). | `ACOES['sugerir-fornecedor']` (3673) | 🟢 |
| CO-13 | Validade permite gravar a data de validade por item; a mensagem exibe a data curta. | `salvar-validade-item` (3792), `msgValidade` (2038) | 🟢 |
| CO-14 | Pausar coleta salva o estado e volta ao menu, permitindo retomar na próxima abertura. | `ACOES['pausar-coleta']` (3702) | 🟢 |

### 3.4. Catálogo

| # | Regra | Evidência | Confiança |
|---|-------|-----------|-----------|
| CA-1 | Cada produto tem `codigo` EAN de 13 dígitos e `descricao`. | `importarCatalogo` (4059) | 🟢 |
| CA-2 | Importação lê arquivo texto em **ISO-8859-1**; cada linha = 13 primeiros caracteres (código) + restante como descrição. | 4070-4074, 4093 | 🟢 |
| CA-3 | Linhas sem código de 13 dígitos ou sem descrição são **ignoradas** e contadas no resumo. | 4071-4073 | 🟢 |
| CA-4 | A primeira importação **substitui** o catálogo de exemplo; as seguintes fazem **merge por código** (última ocorrência vence). | 4077-4086 | 🟢 |
| CA-5 | A listagem renderiza no máximo 120 itens, com botão para carregar mais 120. | `catalogoLimite` (1567), `catalogo-mais` (3853) | 🟢 |
| CA-6 | Remover/restaurar o catálogo é reversível via undo (1 nível). | `remover-catalogo-exemplo` (3840) | 🟢 |

### 3.5. Envio e compartilhamento

| # | Regra | Evidência | Confiança |
|---|-------|-----------|-----------|
| EN-1 | Estratégia de envio: `navigator.share` com arquivo anexo (se `canShare` suportar) → fallback download do `.txt` + abertura de `wa.me?text=...`. | `compartilharComAnexo` (2108), `planoB` (2125) | 🟢 |
| EN-2 | Notas usam `navigator.share` sem anexo, com fallback `wa.me`. | `enviarNota` (2131) | 🟢 |
| EN-3 | O WhatsApp de destino vem do cadastro (`state.whatsapp`), normalizado para dígitos; vazio gera `wa.me/?text=` (usuário escolhe contato). | `linkWhatsApp` (2092) | 🟢 |
| EN-4 | Envio bem-sucedido de coleta registra `resultadoEnvio` com protocolo e move a coleta para o histórico. | 3716-3731 | 🟢 |
| EN-5 | Cancelar o share (`AbortError`) não salva nem apaga a coleta; registra `cancelado`. | 2119, 3722 | 🟢 |

### 3.6. Cadastro e identidade

| # | Regra | Evidência | Confiança |
|---|-------|-----------|-----------|
| CD-1 | Filial + gerente preenchidos ativam o chip da topbar (sem eles, chip fica "pendente"). | `renderTopbar` (2574) | 🟢 |
| CD-2 | A empresa é escolhida entre 3 opções fixas (hardcoded). | `EMPRESAS` (1488) | 🟢 |
| CD-3 | O WhatsApp é gravado apenas com dígitos e usado como destino do envio. | `input-filial` (3968) | 🟢 |
| CD-4 | Alterações de cadastro podem ser desfeitas (1 nível de undo). | `ultimaAcao.tipo==='cadastro'` (3426) | 🟢 |

### 3.7. Sistema

| # | Regra | Evidência | Confiança |
|---|-------|-----------|-----------|
| SI-1 | Persistência exclusiva em `localStorage` sob `viaDocumentos_v12`; leitura com fallback v11 → v10. | 1487, 1583-1587 | 🟢 |
| SI-2 | Migração mescla campo a campo validando tipo; campo inválido/ausente herda o default. | 1590-1602 | 🟢 |
| SI-3 | PWA: service worker registrado apenas em `http(s)` e quando **não** há `window.AndroidScanner`. | 4169 | 🟢 |
| SI-4 | Service worker: cache-first para GET same-origin; falha de rede cai no `index.html` cacheado. | `sw.js` 10-24 | 🟢 |
| SI-5 | ZXing-WASM é carregado de CDN **apenas** para decodificar foto; não é cacheado pelo SW (sem uso offline). | 2178-2201 + `sw.js` | 🟢 |
| SI-6 | Erro no boot mostra painel com "Recarregar" e "Restaurar exemplo" (remove a chave do storage). | 4113-4130 | 🟢 |
| SI-7 | Undo tem **1 nível** e cobre apenas: cadastro, remoção de item e catálogo. | 3424-3442 | 🟢 |
| SI-8 | Tema claro/escuro persiste e atualiza o `theme-color` do navegador. | `aplicarTema` (2569) | 🟢 |

## 4. Lacunas (🔴)

| # | Lacuna | Por que importa | Pergunta sugerida |
|---|--------|-----------------|-------------------|
| L-1 | **Sem histórico Git** | Não é possível reconstruir decisões/refatorações anteriores. | Existe um repositório-fonte (o projeto Android citado no LEIA-ME)? |
| L-2 | **Sem testes** | Nenhuma especificação executável de comportamento; regras acima são extraídas por leitura. | Há casos de teste manuais/planilhas de homologação? |
| L-3 | **Sem autenticação/RBAC** | Qualquer pessoa com o aparelho acessa e altera os dados. | É intencional (uso pessoal por gerente) ou falta controle de acesso? |
| L-4 | **Dados presos ao aparelho** | `localStorage` não sincroniza; limpar o navegador perde tudo. | Há necessidade de backup/exportação completa? |
| L-5 | **ZXing offline** | Leitura por foto não funciona sem internet. | O uso offline precisa cobrir leitura por foto? |
| L-6 | **Empresas fixas** | `EMPRESAS` está hardcoded (3 empresas). | A lista de empresas/filiais deve virar configurável? |
| L-7 | **Limite de 30 coletas** | Histórico descarta registros antigos silenciosamente. | 30 é suficiente? Deve haver exportação antes de descartar? |
| L-8 | **Sem versionamento de schema além de `versao: 12`** | Migrações futuras dependem de manter o merge tolerante. | Existe roadmap de novas versões do app? |
