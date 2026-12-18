# language: pt
# spec-id: SCR-VIS-006
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-notas-dados
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0006
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/notas-dados.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela notas-dados (literal)
  Cenário: Paridade visual com o legado
    Dado uma chave NF-e válida
    Quando o passo 2 renderiza
    Então fornecedor, valor e cards de boleto correspondem a target_screens.md#tela-notas-dados
    E os textos são literais do legado
