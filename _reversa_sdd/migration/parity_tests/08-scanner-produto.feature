# language: pt
# spec-id: PT-008
# rastreabilidade:
#   process_flows: _reversa_sdd/flowcharts/scanner-codigos-processarFrameScanner.md
#   target_architecture: BC-05 Scanner
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Leitura de produto pelo scanner
  Como operador da filial
  Quero ler códigos por câmera ou foto
  Para preencher o produto rapidamente

  @paridade @critico
  Cenário: Leitura entrega o código ao consumidor
    Dado o scanner aberto numa tela de produto
    Quando um código é detectado
    Então o callback recebe o valor lido
    E um bipe toca se o som está ativo

  @paridade @critico
  Cenário: Mesmo código não duplica na moldura
    Dado que acabei de ler "7891000315507"
    Quando o mesmo código permanece na moldura
    Então ele só conta de novo após 4 frames sem leitura

  @paridade @critico
  Cenário: Aviso de produto não cadastrado
    Dado que o código lido não está no catálogo
    Quando a leitura é processada
    Então aparece "Produto não cadastrado" com Sim/Não
    E escolher Sim prossegue com a coleta
    E escolher Não descarta a leitura

  @paridade
  Cenário: Fallback quando não há detector
    Dado um aparelho sem BarcodeDetector
    Quando abro o scanner
    Então a rota cai para foto/manual
