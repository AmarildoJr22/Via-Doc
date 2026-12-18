# language: pt
# spec-id: PT-006
# rastreabilidade:
#   process_flows: _reversa_sdd/flowcharts/catalogo-produtos.md
#   target_architecture: BC-04 Catálogo / AGG-Catalogo
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Importação do catálogo
  Como operador da filial
  Quero importar o catálogo real
  Para que as coletas mostrem as descrições

  @paridade @critico
  Cenário: Primeira importação substitui o exemplo
    Dado que o catálogo atual é o de exemplo
    Quando importo um arquivo ISO-8859-1 com linhas válidas
    Então catalogoEhExemplo passa a falso
    E os produtos válidos passam a ser o catálogo

  @paridade @critico
  Cenário: Importações seguintes fazem merge por código
    Dado que o catálogo já é real
    Quando importo um arquivo com um código já existente
    Então não há duplicata
    E a última ocorrência vence

  @paridade
  Cenário: Linhas inválidas são ignoradas e contadas
    Dado um arquivo com linhas sem 13 dígitos iniciais ou sem descrição
    Quando importo
    Então apenas as linhas válidas entram
    E o resumo informa a quantidade de ignoradas
