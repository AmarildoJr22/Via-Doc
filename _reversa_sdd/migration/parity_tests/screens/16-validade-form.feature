# language: pt
# spec-id: SCR-VIS-016
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-validade-form
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0016
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/validade-form.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela validade-form (literal)
  Cenário: Paridade visual com o legado
    Dado o formulário de inclusão de validade
    Quando renderiza
    Então os campos e os botões Escanear/Foto/Catálogo correspondem a target_screens.md#tela-validade-form
    E Adicionar está bloqueado sem a data
