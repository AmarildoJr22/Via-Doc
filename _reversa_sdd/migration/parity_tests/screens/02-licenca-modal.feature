# language: pt
# spec-id: SCR-VIS-002
# rastreabilidade:
#   target_screens: _reversa_sdd/migration/target_screens.md#tela-licenca-modal
#   inventory: _reversa_sdd/screens/inventory.json#SCR-0002
#   deviations: DEV-001, DEV-002, DEV-003
# golden: _reversa_sdd/screens/golden/licenca-modal.png (present: false - validação manual)

@paridade-visual
Funcionalidade: Tela licenca-modal (literal)
  Cenário: Paridade visual com o legado
    Dado que não há licença válida
    Quando o modal de licença abre
    Então a hierarquia corresponde a target_screens.md#tela-licenca-modal
    E os textos são literais do legado
    E cores e tipografia usam tokens de tokens-derived.md
