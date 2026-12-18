# language: pt
# spec-id: SCR-VIS-014
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-historico
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0014
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/historico.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela historico (literal)
  Cenário: Paridade visual com o legado
    Dado registros salvos
    Quando o histórico renderiza
    Então abas com contadores, cards e botão copiar chave correspondem a target_screens.md#tela-historico
    E o estado vazio usa a mensagem literal do legado
