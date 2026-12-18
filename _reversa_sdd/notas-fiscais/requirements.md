# Notas Fiscais

## Visão Geral

Wizard de 3 passos para registrar uma nota fiscal eletrônica (NF-e) recebida de fornecedor: valida a chave de acesso de 44 dígitos, coleta dados e boletos, e envia o resumo por WhatsApp/Web Share ou salva no histórico local. 🟢

## Responsabilidades

- Validar a chave NFe (44 dígitos + DV módulo 11) e extrair seus metadados. 🟢
- Capturar fornecedor, valor total e múltiplos boletos (linha digitável, valor, vencimento). 🟢
- Validar linhas digitáveis de boleto (47 bancário / 48 concessionária) e derivar valor/vencimento. 🟢
- Revisar e enviar a nota (Web Share com texto, fallback `wa.me`). 🟢
- Salvar a nota no histórico local. 🟢

## Regras de Negócio

- Chave NFe deve ter exatamente 44 dígitos; DV por módulo 11, pesos 2→9 da direita, `dv ≥ 10 → 0`. 🟢
- Chave codifica: UF(2), AAMM(4), CNPJ(14), modelo(2), série(3), número(9), tpEmis(1), cNF(8), DV(1). 🟢
- Só avança para revisão com chave válida + fornecedor + valor > 0 (aceita vírgula decimal). 🟢
- Boletos são opcionais e múltiplos. 🟢
- Vencimento do boleto = `2022-05-29` + fator (fator ausente/<1000 → sem vencimento). 🟢
- Mensagem inclui filial, gerente, fornecedor, número/série, valor, chave, CNPJ emitente e boletos. 🟢
- Não há persistência de rascunho de nota entre sessões além de `notaAtual` no `state`. 🟡
- Valores exibidos **sem arredondamento**: total e boletos mostram o valor real informado/derivado. 🟢 *(revisão Q1)*
- CNPJ do emitente é apenas **exibido** (sem validação de dígito verificador). 🟢 *(revisão Q2)*
- A nota só é salva no histórico quando o envio retorna OK; cancelamento/falha **não** salva. 🟢 *(revisão Q3)*
- Rascunho de nota persiste **até a conclusão do envio**. 🟢 *(revisão Q4)*

## Requisitos Funcionais

| ID | Requisito | Prioridade | Critério de Aceite |
|----|-----------|-----------|-------------------|
| RF-01 | Validar chave NFe de 44 dígitos com DV módulo 11 | Must | Chave válida habilita "Continuar"; inválida mantém desabilitado |
| RF-02 | Extrair metadados da chave (UF, AAMM, CNPJ, nº, série) | Must | Revisão mostra nº/série e CNPJ formatado |
| RF-03 | Capturar fornecedor e valor total | Must | Campos preenchidos habilitam revisão |
| RF-04 | Adicionar/remover múltiplos boletos | Must | Lista de boletos reflete adições/remoções |
| RF-05 | Validar linha digitável de boleto (47/48/44) | Should | Linha inválida gera aviso; válida permite usar valor/vencimento |
| RF-06 | Preencher valor/vencimento do boleto a partir da linha | Should | Botão preenche campos derivados |
| RF-07 | Revisar com checks por item | Must | Tela de revisão exibe status de cada campo |
| RF-08 | Enviar por Web Share / WhatsApp | Must | Compartilha texto; fallback abre `wa.me` |
| RF-09 | Salvar nota no histórico | Should | Nota aparece em `notasSalvas` |

## Requisitos Não Funcionais

| Tipo | Requisito inferido | Evidência no código | Confiança |
|------|--------------------|---------------------|-----------|
| Performance | Validação síncrona O(44) sem I/O | `HTML/index.html:1759` | 🟢 |
| Disponibilidade | Fallback de envio quando `navigator.share` indisponível | `HTML/index.html:2131` | 🟢 |
| Segurança | Nenhuma autenticação; dados locais em texto plano | `HTML/index.html:1545` | 🟢 |

## Critérios de Aceitação

```gherkin
Dado que estou no passo 1 da nota
Quando colo uma chave NFe válida de 44 dígitos
Então o botão Continuar é habilitado e os metadados são extraídos

Dado que estou no passo 2
Quando preencho fornecedor e valor total maior que zero
Então o botão Revisar é habilitado

Dado que adicionei um boleto com linha digitável válida de 47 dígitos
Quando clico em usar valor/vencimento
Então valor e vencimento são preenchidos a partir da linha

Dado que a chave NFe tem DV inválido
Quando tento continuar
Então o avanço permanece bloqueado

Dado que estou na revisão com dados completos
Quando envio
Então o app compartilha o texto e, se cancelado, não altera o histórico
```

## Prioridade (MoSCoW)

| Requisito | MoSCoW | Justificativa |
|-----------|--------|---------------|
| Validação da chave NFe | Must | Porta de entrada do fluxo |
| Dados + valor | Must | Sem eles não há nota |
| Boletos | Must | Parte central do caso de uso |
| Envio/salvar | Must | Objetivo final do fluxo |
| Preenchimento automático de boleto | Should | Conveniência com alternativa manual |
| Scanner de chave/foto | Could | Atalho de entrada |

## Rastreabilidade de Código

| Arquivo | Função / Classe | Cobertura |
|---------|-----------------|-----------|
| `HTML/index.html` | `validarChaveNFe` (1759), `extrairChaveNFe` (1766) | 🟢 |
| `HTML/index.html` | `validarCodigoBarrasBoleto` (1786), `validarLinha47` (1799), `validarLinha48` (1812), `fatorParaData` (1822) | 🟢 |
| `HTML/index.html` | `renderNotaChave` (2777), `renderNotaDados` (2812), `renderBoletoCard` (2845), `renderNotaRevisar` (2881), `renderNotaEnviado` (2956) | 🟢 |
| `HTML/index.html` | `podeIrRevisarNota` (2874), `msgNota` (2059), `enviarNota` (2131) | 🟢 |
| `HTML/index.html` | `ACOES['abrir-notas']` (3456) … `ACOES['nova-nota']` (3607) | 🟢 |
