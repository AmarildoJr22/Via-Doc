# language: pt
# spec-id: PT-012
# rastreabilidade:
#   process_flows: HTML/teste-E-controle-validade.html (licencaVerificar/licencaPermite)
#   target_architecture: BC-08 Configuração e Licença / AGG-Licenca
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Portão de licença
  Como dono do app
  Quero restringir o uso a licenças válidas
  Para controlar a distribuição do APK

  @paridade @critico
  Cenário: Licença válida libera o app
    Dado uma licença válida armazenada
    Quando o app abre
    Então a abertura segue para a home

  @paridade @critico
  Cenário: Sem licença bloqueia operações protegidas
    Dado que não há licença válida
    Quando tento uma operação protegida
    Então licencaPermite() retorna falso
    E o modal de licença é exibido

  @paridade @critico
  Cenário: Chave privada não vai ao APK
    Dado o pacote do APK oficial
    Quando inspeciono os assets
    Então "licenca/chave-privada.pem" não está presente
