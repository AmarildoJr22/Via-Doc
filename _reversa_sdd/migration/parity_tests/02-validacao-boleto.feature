# language: pt
# spec-id: PT-002
# rastreabilidade:
#   process_flows: _reversa_sdd/flowcharts/notas-fiscais-validarCodigoBarrasBoleto.md
#   target_architecture: BC-02 Notas Fiscais / VO LinhaDigitavel
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Validação de boleto
  Como operador da filial
  Quero validar linha digitável e código de barras
  Para anexar boleto correto à nota

  @paridade @critico
  Cenário: Linha de 47 dígitos válida deriva valor e vencimento
    Dado que estou no passo 2 da nota
    Quando informo a linha "75691314070101146180132914510014116770000408010"
    Então a validação retorna ok
    E o valor derivado é 4080.10
    E o vencimento derivado é "2026-12-31"

  @paridade @critico
  Cenário: Linha truncada é rejeitada
    Dado que estou no passo 2 da nota
    Quando informo uma linha de 46 dígitos
    Então a validação retorna não ok
    E o boleto permanece editável manualmente

  @paridade @critico
  Cenário: Código de barras de 44 dígitos com DV inválido
    Dado um código de barras de boleto
    Quando o dígito verificador não confere no módulo 11
    Então o código é rejeitado
