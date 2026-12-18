# Compartilhamento / WhatsApp

## Visão Geral

Entrega os registros (notas e coletas) ao responsável sem backend: compartilha texto e arquivo `.txt` via Web Share API e, quando indisponível, baixa o arquivo e abre um deep link `wa.me` com a mensagem. 🟢

## Responsabilidades

- Montar a mensagem formatada de cada fluxo (nota, devolução, validade). 🟢
- Compartilhar com anexo quando suportado (`navigator.canShare`). 🟢
- Fazer fallback: download do `.txt` + `wa.me?text=`. 🟢
- Copiar texto para a área de transferência. 🟢
- Registrar o resultado do envio. 🟢

## Regras de Negócio

- Destino do WhatsApp vem do cadastro (`state.whatsapp`, só dígitos); vazio → `wa.me/?text=`. 🟢
- Anexo só quando `canShare({files})` for verdadeiro; senão fallback. 🟢
- `AbortError` (cancelamento) não é tratado como falha nem como sucesso. 🟢
- Notas usam share **sem anexo** (apenas texto). 🟢
- Coletas usam share **com anexo `.txt`**. 🟢
- Nome do arquivo e conteúdo vêm de `nomeArquivoColeta`/`conteudoArquivoCol`. 🟢

## Requisitos Funcionais

| ID | Requisito | Prioridade | Critério de Aceite |
|----|-----------|-----------|-------------------|
| RF-01 | Compartilhar coletas com anexo | Must | Share com arquivo quando suportado |
| RF-02 | Fallback download + `wa.me` | Must | Arquivo baixa e WhatsApp abre |
| RF-03 | Enviar nota (texto) | Must | Share de texto ou `wa.me` |
| RF-04 | Copiar texto | Should | Texto na área de transferência |
| RF-05 | Registrar resultado do envio | Must | `resultadoEnvio` preenchido |
| RF-06 | Normalizar número de WhatsApp | Must | Apenas dígitos no link |

## Requisitos Não Funcionais

| Tipo | Requisito inferido | Evidência no código | Confiança |
|------|--------------------|---------------------|-----------|
| Disponibilidade | Fallback encadeado share→download→wa.me | `HTML/index.html:2108-2130` | 🟢 |
| Compatibilidade | `URL.revokeObjectURL` após 1.5s evita vazamento | `HTML/index.html:2104` | 🟢 |
| Segurança | Sem anexos de dados sensíveis além do registro operacional | `HTML/index.html:2108` | 🟢 |

## Critérios de Aceitação

```gherkin
Dado que o dispositivo suporta share com arquivos
Quando envio uma coleta
Então o menu de compartilhamento abre com o texto e o .txt anexados

Dado que o share com anexo não é suportado
Quando envio uma coleta
Então o .txt é baixado e o WhatsApp abre com a mensagem

Dado que o usuário cancela o compartilhamento
Quando o share é abortado
Então nada é salvo no histórico e resultadoEnvio indica cancelado

Dado um WhatsApp cadastrado
Quando envio
Então o link wa.me usa apenas os dígitos do número
```

## Prioridade (MoSCoW)

| Requisito | MoSCoW | Justificativa |
|-----------|--------|---------------|
| Share com anexo | Must | Canal principal |
| Fallback download+wa.me | Must | Garante entrega |
| Enviar nota | Must | Fluxo de nota depende |
| Copiar texto | Should | Alternativa manual |
| Registrar resultado | Must | Feedback e histórico |

## Rastreabilidade de Código

| Arquivo | Função / Classe | Cobertura |
|---------|-----------------|-----------|
| `HTML/index.html` | `linkWhatsApp` (2092), `baixarArquivo` (2097), `compartilharComAnexo` (2108), `planoB` (2125) | 🟢 |
| `HTML/index.html` | `enviarNota` (2131), `copiarTexto` (3906), `copiarFallback` (3912) | 🟢 |
| `HTML/index.html` | `msgNota` (2059), `msgDevolucao` (2011), `msgValidade` (2038) | 🟢 |
