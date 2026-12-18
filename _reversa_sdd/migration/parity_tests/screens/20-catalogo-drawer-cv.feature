# language: pt
# spec-id: SCR-VIS-020
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-catalogo-drawer-cv
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0020
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/catalogo-drawer-cv.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela catalogo-drawer-cv (literal)
  Cenário: Paridade visual com o legado
    Dado o catálogo no formulário de validade
    Quando o drawer renderiza
    Então busca, lista e seleção correspondem a target_screens.md#tela-catalogo-drawer-cv
