# language: pt
# spec-id: PT-003
# rastreabilidade:
#   process_flows: _reversa_sdd/flowcharts/notas-fiscais.md
#   target_architecture: BC-02 Notas Fiscais / AGG-NotaFiscal
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Envio da nota fiscal
  Como operador da filial
  Quero revisar e enviar a nota
  Para registrar a NF-e recebida no histórico

  @paridade @critico
  Cenário: Revisão exige chave, fornecedor e valor
    Dado que estou no passo 2 da nota
    Quando deixo o fornecedor vazio
    Então o botão Revisar permanece desabilitado
    Quando preencho fornecedor e valor maior que zero
    Então o botão Revisar é habilitado

  @paridade @critico
  Cenário: Envio OK salva no histórico
    Dado que estou na revisão com dados completos
    Quando envio e o compartilhamento retorna OK
    Então a nota aparece em notasSalvas
    E o rascunho é concluído

  @paridade @critico
  Cenário: Cancelamento não salva
    Dado que estou na revisão com dados completos
    Quando o compartilhamento é cancelado (AbortError)
    Então a nota NÃO entra no histórico
    E o rascunho permanece para nova tentativa
