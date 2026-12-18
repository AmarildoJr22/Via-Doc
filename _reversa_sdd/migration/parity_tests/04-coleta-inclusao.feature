# language: pt
# spec-id: PT-004
# rastreabilidade:
#   process_flows: _reversa_sdd/flowcharts/coletas.md
#   target_architecture: BC-03 Coletas / AGG-Coleta
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Inclusão de itens na coleta
  Como operador da filial
  Quero incluir produtos por scanner ou digitação
  Para contar o estoque

  @paridade @critico
  Cenário: Código novo cria item com descrição do catálogo
    Dado que o catálogo tem o EAN "7891000315507"
    E estou numa coleta de inventário
    Quando incluo o código "7891000315507"
    Então o item é criado com a descrição do catálogo
    E o item tem 1 lançamento

  @paridade @critico
  Cenário: Código existente soma lançamento
    Dado que o item "7891000315507" já está na coleta
    Quando incluo o mesmo código
    Então um novo lançamento de 1 unidade é adicionado
    E a soma do item aumenta em 1

  @paridade @critico
  Cenário: Código fora do catálogo é aceito com aviso
    Dado que "9999999999999" não está no catálogo
    Quando o scanner lê o código
    Então o aviso "Produto não cadastrado" oferece Sim/Não
    Quando escolho Sim
    Então o item é criado com descrição vazia e 1 lançamento
    Quando escolho Não
    Então nenhum item é criado
