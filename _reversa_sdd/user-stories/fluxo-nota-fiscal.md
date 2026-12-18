# User Story — Fluxo de Nota Fiscal

> Fluxo de ponta a ponta do registro e envio de uma NF-e.
> Units envolvidas: `configuracao-empresa`, `notas-fiscais`, `scanner-codigos`, `compartilhamento-whatsapp`, `historico`, `pwa-offline`, `catalogo-produtos` (indireto).

## Persona

**Operador de loja** (gerente/filial): recebe fornecedores, registra notas fiscais e as repassa ao responsável pelo WhatsApp.

## Objetivo

Registrar uma nota fiscal recebida (chave NF-e + valor + boletos) e enviá-la rapidamente, sem digitar tudo manualmente e mesmo com rede instável.

## Jornada

```mermaid
journey
    title Operador registra uma nota fiscal
    section Preparo
      Abre o app instalado: 5: Operador
      Confere filial/gerente no chip: 4: Operador
    section Registro
      Abre "Nota Fiscal": 5: Operador
      Lê/cola a chave NF-e: 3: Operador
      Confere metadados da chave: 4: Operador
      Informa fornecedor e valor: 3: Operador
      Adiciona boletos (opcional): 3: Operador
    section Revisão e envio
      Revisa os checks: 4: Operador
      Envia pelo WhatsApp: 5: Operador
      Nota aparece no histórico: 5: Operador
```

## Cenários (Gherkin)

### US-NF-1 — Registrar nota completa (Must)

```gherkin
Dado que estou na tela de Nota Fiscal no passo da chave
Quando colo/escaneio uma chave NF-e válida de 44 dígitos
Então o app extrai UF, número, série e CNPJ do emitente
E habilita o avanço para o passo de dados

Dado que estou no passo de dados
Quando informo fornecedor e valor total maior que zero
Então posso adicionar boletos e revisar

Dado que adicionei um boleto com linha digitável válida
Quando uso "valor/vencimento da linha"
Então os campos são preenchidos automaticamente

Dado que estou na revisão com dados completos
Quando envio pelo WhatsApp
Então o app compartilha o texto e a nota entra no histórico
```

### US-NF-2 — Chave inválida não avança (Must)

```gherkin
Dado que estou no passo da chave
Quando a chave tem menos de 44 dígitos ou DV inválido
Então o botão Continuar permanece desabilitado
E uma dica explica o que falta
```

### US-NF-3 — Envio com fallback (Must)

```gherkin
Dado que o navegador não suporta Web Share
Quando envio a nota
Então o app abre o WhatsApp (wa.me) com a mensagem pronta

Dado que o usuário cancela o compartilhamento
Quando o share é abortado
Então nada é salvo no histórico
```

### US-NF-4 — Registrar sem rede (Should)

```gherkin
Dado que o app já foi aberto antes em HTTPS
Quando perco a conexão
Então o app abre offline e o registro de nota funciona
```

## Pós-condições

- A nota consta em `notasSalvas` e é exibida no histórico (aba Notas).
- A chave pode ser copiada a partir do histórico.

## Regras de negócio acionadas

NF-1..NF-7 (`_reversa_sdd/domain.md`); vencimento por fator base `2022-05-29`.

## Lacunas (🔴)

- Sem confirmação real de entrega pelo WhatsApp (ver `compartilhamento-whatsapp/design.md`).
- Arredondamento monetário não explicitado (ver `notas-fiscais/questions.md`).
