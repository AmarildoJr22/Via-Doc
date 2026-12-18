# language: pt
# spec-id: SCR-VIS-010
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-coleta-itens
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0010
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/coleta-itens.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela coleta-itens (literal)
  Cenário: Paridade visual com o legado
    Dado um inventário com 3 itens
    Quando a tela renderiza
    Então entrada de código/quantidade, filtros, lista e totais correspondem a target_screens.md#tela-coleta-itens
    E os textos são literais do legado
