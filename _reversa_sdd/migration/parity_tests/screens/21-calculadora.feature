# language: pt
# spec-id: SCR-VIS-021
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-calculadora
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0021
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/calculadora.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela calculadora (literal)
  Cenário: Paridade visual com o legado
    Dado que abro a calculadora
    Quando o painel renderiza
    Então o display e o teclado correspondem a target_screens.md#tela-calculadora
    E as ações usar no campo / copiar estão disponíveis
