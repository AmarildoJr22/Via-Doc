# language: pt
# spec-id: SCR-VIS-018
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-foto-drawer
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0018
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/foto-drawer.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela foto-drawer (literal)
  Cenário: Paridade visual com o legado
    Dado que abro a opção Foto
    Quando o drawer renderiza
    Então o seletor de imagem, o preview e o campo de dígitos correspondem a target_screens.md#tela-foto-drawer
