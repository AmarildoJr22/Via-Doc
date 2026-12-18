# language: pt
# spec-id: PT-007
# rastreabilidade:
#   process_flows: _reversa_sdd/teste-e/plano-controle-validade.md
#   target_architecture: BC-03 Coletas / AGG-ControleValidade
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Controle de validade
  Como operador da filial
  Quero registrar itens com data de validade
  Para controlar vencimento e rebaixa

  @paridade @critico
  Cenário: Inclusão exige código e validade
    Dado o formulário de validade
    Quando tento adicionar sem data
    Então o botão Adicionar permanece bloqueado
    Quando escolho a data
    Então o botão libera

  @paridade
  Cenário: Mesmo produto com datas diferentes são itens distintos
    Dado o item "7891000315507" com validade 31/12/2026
    Quando incluo o mesmo código com validade 30/06/2027
    Então existem dois itens, um por data

  @paridade
  Cenário: Status e filtros
    Dado itens com status ativo, conferido, marcado e excluído
    Quando filtro por cada situação
    Então a lista mostra apenas os correspondentes
    E itens vencidos usam a cor crimson

  @paridade
  Cenário: Exportação CSV
    Dado que há itens não excluídos
    Quando exporto
    Então o CSV inclui cabeçalho, validade, dias para vencer, status, preço e demais campos
    E o arquivo é salvo em Download quando o aparelho permite
