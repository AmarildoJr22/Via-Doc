# language: pt
# spec-id: SCR-VIS-008
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-notas-enviado
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0008
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/notas-enviado.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela notas-enviado (literal)
  Cenário: Paridade visual com o legado
    Dado um resultado de envio
    Quando a tela renderiza
    Então o banner de resultado e as ações correspondem a target_screens.md#tela-notas-enviado
    E os textos são literais do legado
