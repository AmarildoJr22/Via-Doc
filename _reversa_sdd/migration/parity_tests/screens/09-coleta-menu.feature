# language: pt
# spec-id: SCR-VIS-009
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-coleta-menu
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0009
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/coleta-menu.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela coleta-menu (literal)
  Cenário: Paridade visual com o legado
    Dado que abro o módulo de coletas
    Quando o menu renderiza
    Então os 3 tiles por tipo e as cores correspondem a target_screens.md#tela-coleta-menu
    E o estado da coleta ativa é exibido
