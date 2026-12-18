# language: pt
# spec-id: SCR-VIS-019
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-produto-detalhe
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0019
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/produto-detalhe.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela produto-detalhe (literal)
  Cenário: Paridade visual com o legado
    Dado um item da coleta
    Quando abro o detalhe
    Então código, descrição, lançamentos e ações correspondem a target_screens.md#tela-produto-detalhe
    E os textos são literais do legado
