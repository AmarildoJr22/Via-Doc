# language: pt
# spec-id: SCR-VIS-012
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-coleta-enviado
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0012
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/coleta-enviado.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela coleta-enviado (literal)
  Cenário: Paridade visual com o legado
    Dado uma coleta salva
    Quando a tela de resultado renderiza
    Então protocolo, nome do arquivo e ações correspondem a target_screens.md#tela-coleta-enviado
    E os textos são literais do legado
