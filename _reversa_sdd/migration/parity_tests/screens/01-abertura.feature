# language: pt
# spec-id: SCR-VIS-001
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-abertura
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0001
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/abertura.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela abertura (literal)
  Cenário: Paridade visual com o legado
    Dado o estado inicial do app
    Quando abro a tela abertura
    Então a hierarquia corresponde a target_screens.md#tela-abertura
    E os textos são literais do legado
    E cores e tipografia usam tokens de tokens-derived.md
    E a comparação com golden é manual até a captura
