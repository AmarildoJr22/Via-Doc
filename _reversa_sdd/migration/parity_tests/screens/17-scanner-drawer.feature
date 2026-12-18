# language: pt
# spec-id: SCR-VIS-017
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-scanner-drawer
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0017
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/scanner-drawer.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela scanner-drawer (literal)
  Cenário: Paridade visual com o legado
    Dado que abro o scanner
    Quando o drawer renderiza
    Então o preview da câmera, o painel de leitura e os botões correspondem a target_screens.md#tela-scanner-drawer
    E o fallback manual continua disponível
