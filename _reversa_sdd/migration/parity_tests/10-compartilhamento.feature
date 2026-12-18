# language: pt
# spec-id: PT-010
# rastreabilidade:
#   process_flows: _reversa_sdd/domain.md § 3.5
#   target_architecture: BC-06 Compartilhamento
#   paradigma_alvo: procedural (sem mudança)

Funcionalidade: Compartilhamento de registros
  Como operador da filial
  Quero enviar notas e coletas
  Para entregar o trabalho ao responsável

  @paridade @critico
  Cenário: Coleta com anexo quando suportado
    Dado um aparelho com canShare de arquivos
    Quando envio uma coleta
    Então o share abre com texto e o .txt anexado

  @paridade @critico
  Cenário: Fallback baixa o arquivo e abre o WhatsApp
    Dado um aparelho sem share de arquivos
    Quando envio uma coleta
    Então o .txt é baixado
    E o link wa.me abre com a mensagem

  @paridade @critico
  Cenário: Cancelamento não é sucesso nem falha
    Dado que estou no share de uma coleta
    Quando o usuário cancela
    Então a coleta não é movida para o histórico
    E resultadoEnvio indica cancelado

  @paridade
  Cenário: Número do WhatsApp em dígitos
    Dado o cadastro com "(11) 99999-9999"
    Quando envio
    Então o link usa "11999999999"
    E cadastro vazio gera "wa.me/?text="
