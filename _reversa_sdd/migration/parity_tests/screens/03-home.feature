# language: pt
# spec-id: SCR-VIS-003
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-home
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0003
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/home.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela home (literal)
  Cenário: Paridade visual com o legado
    Dado cadastro preenchido e licença válida
    Quando abro a home
    Então a grade de tiles e as cores por módulo correspondem a target_screens.md#tela-home
    E o chip da topbar mostra filial e gerente
    E os textos são literais do legado
