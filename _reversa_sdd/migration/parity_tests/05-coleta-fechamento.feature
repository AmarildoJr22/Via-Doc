# language: pt
# spec-id: PT-005
# rastreabilidade:
#   process_flows: _reversa_sdd/flowcharts/coletas.md
#   target_architecture: BC-03 Coletas / AGG-Coleta + BC-07 Histórico
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Fechamento da coleta
  Como operador da filial
  Quero revisar, salvar e enviar a coleta
  Para gerar o arquivo e registrar no histórico

  @paridade @critico
  Cenário: Devolução exige fornecedor
    Dado uma coleta do tipo devolução
    Quando tento revisar sem fornecedor
    Então a revisão é bloqueada

  @paridade @critico
  Cenário: Arquivo .txt no formato EAN;qtd
    Dado uma coleta com o item "7891000315507" e 3 unidades
    Quando gero o arquivo
    Então o conteúdo é "7891000315507;3" com CRLF
    E a validade não aparece no arquivo

  @paridade @critico
  Cenário: Salvar gera protocolo e limpa a coleta ativa
    Dado uma coleta com itens
    Quando salvo
    Então um protocolo "VD-*" é gerado
    E a coleta entra no histórico
    E a coleta ativa do tipo é limpa
    E sou levado à tela de coleta enviada com Abrir/Ver/Compartilhar

  @paridade
  Cenário: Base ilimitada
    Dado que já existem 100 coletas salvas
    Quando salvo outra
    Então nenhuma coleta anterior é descartada
