# language: pt
# spec-id: SCR-VIS-015
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-validade-controle
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0015
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/validade-controle.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela validade-controle (literal)
  Cenário: Paridade visual com o legado
    Dado itens com diferentes situações
    Quando a tela renderiza
    Então filtros, busca, cards com cor semântica e ações correspondem a target_screens.md#tela-validade-controle
    E os textos são literais do legado
