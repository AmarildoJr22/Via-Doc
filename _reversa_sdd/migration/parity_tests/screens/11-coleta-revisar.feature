# language: pt
# spec-id: SCR-VIS-011
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-coleta-revisar
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0011
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/coleta-revisar.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela coleta-revisar (literal)
  Cenário: Paridade visual com o legado
    Dado uma coleta com itens
    Quando a revisão renderiza
    Então o resumo, o aviso de fornecedor (devolução) e os botões correspondem a target_screens.md#tela-coleta-revisar
