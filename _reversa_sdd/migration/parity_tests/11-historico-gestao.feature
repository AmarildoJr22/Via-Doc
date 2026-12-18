# language: pt
# spec-id: PT-011
# rastreabilidade:
#   process_flows: _reversa_sdd/historico/requirements.md
#   target_architecture: BC-07 Histórico / AGG-Historico
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Gestão do histórico
  Como operador da filial
  Quero consultar, buscar, excluir e exportar registros
  Para manter a memória operacional do aparelho

  @paridade @critico
  Cenário: Abas com contadores e estado vazio
    Dado que há coletas e notas salvas
    Quando abro o histórico
    Então vejo abas Coletas/Notas com contadores
    E a aba ativa persiste ao reabrir
    E sem registros vejo a mensagem de vazio

  @paridade
  Cenário: Busca e filtro leves
    Dado registros de tipos e fornecedores diferentes
    Quando busco por fornecedor
    Então a lista filtra em memória
    E nenhum índice extra é persistido

  @paridade @critico
  Cenário: Exclusão com confirmação
    Dado um registro exibido
    Quando peço excluir e confirmo
    Então o registro é removido
    Quando cancelo
    Então nada muda

  @paridade @critico
  Cenário: Backup/exportação completa
    Dado que há registros no histórico
    Quando exporto o backup
    Então o arquivo contém todos os registros
    E a importação do backup os restaura
