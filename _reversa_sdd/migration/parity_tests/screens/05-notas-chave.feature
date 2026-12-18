# language: pt
# spec-id: SCR-VIS-005
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-notas-chave
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0005
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/notas-chave.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela notas-chave (literal)
  Cenário: Paridade visual com o legado
    Dado que abro o fluxo de notas
    Quando o passo 1 renderiza
    Então o stepper, o campo da chave e os botões correspondem a target_screens.md#tela-notas-chave
    E Continuar está desabilitado com a chave inválida
