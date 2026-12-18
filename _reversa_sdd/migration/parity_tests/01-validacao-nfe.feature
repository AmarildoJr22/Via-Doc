# language: pt
# spec-id: PT-001
# rastreabilidade:
#   process_flows: _reversa_sdd/flowcharts/notas-fiscais-validarChaveNFe.md
#   target_architecture: BC-02 Notas Fiscais / VO ChaveNFe
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Validação da chave NF-e
  Como operador da filial
  Quero que a chave de 44 dígitos seja validada
  Para não registrar nota com chave errada

  @paridade @critico @regulatorio
  Cenário: Chave válida habilita a continuidade
    Dado que estou no passo 1 da nota
    Quando colo a chave "35201100776574002108550010006165601815565355"
    Então o DV módulo 11 é aceito
    E o botão Continuar é habilitado
    E os metadados UF/AAMM/CNPJ/série/número são extraídos

  @paridade @critico @regulatorio
  Cenário: Chave com DV errado bloqueia
    Dado que estou no passo 1 da nota
    Quando colo a chave "35201100776574002108550010006165601815565354"
    Então o botão Continuar permanece desabilitado
    E o hint informa que a chave é inválida

  @paridade @critico
  Cenário: Chave curta é rejeitada
    Dado que estou no passo 1 da nota
    Quando colo apenas "123"
    Então a chave é tratada como inválida
