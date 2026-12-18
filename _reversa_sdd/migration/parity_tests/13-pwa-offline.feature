# language: pt
# spec-id: PT-013
# rastreabilidade:
#   process_flows: _reversa_sdd/pwa-offline/requirements.md
#   target_architecture: BC-09 PWA/Offline
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: PWA e uso offline
  Como operador da filial
  Quero abrir e operar sem rede
  Para trabalhar mesmo sem conexão

  @paridade @critico
  Cenário: Service worker não registra dentro do APK
    Dado que estou no WebView do APK
    E window.AndroidScanner existe
    Quando o app carrega
    Então o service worker NÃO é registrado

  @paridade
  Cenário: Shell abre offline
    Dado que o app já foi carregado uma vez em HTTPS
    Quando perco a conexão
    Então o app abre do cache
    E requisições cross-origin não são interceptadas

  @paridade @critico
  Cenário: Leitura por foto offline
    Dado o modo avião
    Quando leio um código por foto
    Então a biblioteca local decodifica
    E nenhuma requisição a CDN ocorre
