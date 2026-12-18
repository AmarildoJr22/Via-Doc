# language: pt
# spec-id: SCR-VIS-004
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-cadastros-lista
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0004
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/cadastros-lista.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela cadastros-lista (literal)
  Cenário: Paridade visual com o legado
    Dado que abro a configuração
    Quando a tela renderiza
    Então os campos, toggles e botões correspondem a target_screens.md#tela-cadastros-lista
    E os textos são literais do legado
