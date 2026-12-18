# language: pt
# spec-id: SCR-VIS-007
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-notas-revisar
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0007
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/notas-revisar.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela notas-revisar (literal)
  Cenário: Paridade visual com o legado
    Dado uma nota pronta para revisão
    Quando o passo 3 renderiza
    Então a lista de checks e o resumo correspondem a target_screens.md#tela-notas-revisar
    E cada check mostra ok/warn como no legado
