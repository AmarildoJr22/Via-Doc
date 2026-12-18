# language: pt
# spec-id: SCR-VIS-013
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-catalogo
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0013
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/catalogo.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela catalogo (literal)
  Cenário: Paridade visual com o legado
    Dado um catálogo com produtos
    Quando a tela renderiza
    Então contador, importação, busca e lista limitada correspondem a target_screens.md#tela-catalogo
    E o botão de carregar mais aparece quando há mais de 120
