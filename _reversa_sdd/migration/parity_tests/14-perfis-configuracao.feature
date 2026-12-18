# language: pt
# spec-id: PT-014
# rastreabilidade:
#   process_flows: _reversa_sdd/configuracao-empresa/requirements.md
#   target_architecture: BC-08 Configuração / AGG-PerfilCadastro
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Perfis e configuração
  Como operador da filial
  Quero configurar filial, empresa e WhatsApp
  Para identificar minhas mensagens

  @paridade @critico
  Cenário: Chip da topbar reflete o cadastro
    Dado que filial e gerente estão preenchidos
    Quando abro a home
    Então o chip mostra filial e gerente
    E sem eles o chip mostra "pendente"

  @paridade @critico
  Cenário: Empresas e filiais configuráveis
    Dado que a lista vem do estado
    Quando cadastro uma nova empresa
    Então ela fica disponível na seleção
    E nenhuma lista fixa no código é usada

  @paridade @critico
  Cenário: Múltiplos perfis separam dados
    Dado dois perfis cadastrados
    Quando troco do perfil A para o B
    Então os registros exibidos pertencem ao perfil ativo

  @paridade
  Cenário: Tema persiste
    Dado o tema escuro selecionado
    Quando recarrego o app
    Então o tema escuro permanece
    E o theme-color é atualizado
