# language: pt
# spec-id: PT-009
# rastreabilidade:
#   process_flows: _reversa_sdd/flowcharts/historico-e-persistencia.md
#   target_architecture: BC-01 Kernel / persistência
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Persistência e migração do estado
  Como operador da filial
  Quero que meus dados sobrevivam a atualizações do app
  Para não perder coletas, notas e catálogo

  @paridade @critico
  Cenário: Documento v12 é carregado direto
    Dado um documento salvo em viaDocumentos_v12
    Quando o app abre
    Então todos os campos válidos são restaurados

  @paridade @critico
  Cenário: Migração v10/v11 → v12 preserva dados
    Dado um documento salvo em viaDocumentos_v11
    Quando o app abre
    Então os dados são promovidos para v12
    E campos inválidos herdam o default
    E nenhum registro é descartado

  @paridade
  Cenário: Falha no boot oferece recuperação
    Dado um documento corrompido
    Quando o app não consegue inicializar
    Então aparece o painel com Recarregar e Restaurar exemplo
    E restaurar exemplo remove a chave do storage
