# Coletas — Tarefas de Implementação

## Pré-requisitos
- [ ] Catálogo disponível (`catalogo-produtos`)
- [ ] Scanner disponível (`scanner-codigos`)
- [ ] Envio/arquivo disponível (`compartilhamento-whatsapp`)

## Tarefas

- [ ] T-01, Definir `TIPOS_ITEM` e `TIPOS_LIST`
  - Origem no legado: `HTML/index.html:1493-1498`
  - Critério de pronto: 3 tipos com ícone/cor/descrição
  - Confiança: 🟢

- [ ] T-02, Implementar `novaColeta` e `colecaoAtiva`
  - Origem no legado: `HTML/index.html:1572-1578`
  - Critério de pronto: coleta por tipo criada/recuperada
  - Confiança: 🟢

- [ ] T-03, Implementar `somaItem`, `linhasCol`, `unidadesCol`
  - Origem no legado: `HTML/index.html:1990-1998`
  - Critério de pronto: totais corretos para múltiplos lançamentos
  - Confiança: 🟢

- [ ] T-04, Implementar `adicionarProdutoPeloScanner` (normalização EAN)
  - Origem no legado: `HTML/index.html:2513-2529`
  - Critério de pronto: EAN 13 dígitos; item existente +1 lançamento
  - Confiança: 🟢

- [ ] T-05, Implementar `conteudoArquivoCol` e `nomeArquivoColeta`
  - Origem no legado: `HTML/index.html:1999-2010, 1721-1724`
  - Critério de pronto: `.txt` no formato `EAN;qtd[;validade]`
  - Confiança: 🟢

- [ ] T-06, Implementar `filtrarItens`/`ordenarItens`
  - Origem no legado: `HTML/index.html:3145-3164`
  - Critério de pronto: filtros e ordens conforme seleção
  - Confiança: 🟢

- [ ] T-07, Telas: menu, itens, revisão, enviado
  - Origem no legado: `HTML/index.html:2988-3287`
  - Critério de pronto: wizard 1→2→3 navega e volta
  - Confiança: 🟢

- [ ] T-08, Modais de quantidade/validade e edição de lançamentos
  - Origem no legado: `HTML/index.html:2148-2173, 3792-3838`
  - Critério de pronto: add/edit/rm lançamento e validade funcionam
  - Confiança: 🟢

- [ ] T-09, Salvar/enviar/pausar coleta **sem limite de retenção** + opção "Excluir Base de Dados"
  - Origem no legado: `HTML/index.html:3692-3750` (remover o `slice(-30)` de `3698`)
  - Critério de pronto: arquivo + protocolo + histórico (ilimitado); ativa limpa; exclusão só com confirmação
  - Confiança: 🟢 *(revisão Q5)*

- [ ] T-10, Modo de quantidade (inteiro/KG) + exigência de fornecedor na devolução
  - Origem no legado: `HTML/index.html:2148-2173` (modal de quantidade), `3673-3691` (revisão da devolução)
  - Critério de pronto: inteiro por padrão; KG habilita decimais; devolução bloqueia sem fornecedor
  - Confiança: 🟢 *(revisão Q6, Q7)*

- [ ] T-11, Mensagens `msgDevolucao`/`msgValidade`
  - Origem no legado: `HTML/index.html:2011-2057`
  - Critério de pronto: textos com filial, gerente, itens, totais
  - Confiança: 🟢

- [ ] T-12, Persistência no `beforeunload`
  - Origem no legado: `HTML/index.html:4154-4158`
  - Critério de pronto: coleta em andamento retomada após reload
  - Confiança: 🟢

## Tarefas de Teste

- [ ] TT-01, Happy path de cada tipo (inventário/devolução/validade)
- [ ] TT-02, Item existente incrementa; novo cria
- [ ] TT-03, Salvar gera arquivo e limpa ativa
- [ ] TT-04, Salvar N coletas mantém todas (sem descarte); exclusão só com confirmação
- [ ] TT-05, Reload com coleta em andamento retoma
- [ ] TT-06, Share cancelado não move para histórico

## Tarefas de Migração de Dados (se aplicável)

- [ ] TM-01, Garantir `coletas`, `coletasSalvas`, flags de exibição na migração v10/v11→v12
  - Origem no legado: `HTML/index.html:1590-1602`

## Ordem Sugerida
1. T-01..T-03 (modelo e cálculos)
2. T-04..T-06 (entrada e listagem)
3. T-07..T-11 (telas, envio, persistência)

## Lacunas Pendentes (🔴)
- Política de retenção além de 30 coletas (exportar antes de descartar?).
- Validação de quantidade (mínimo/máximo/decimais).
