# User Story — Fluxo de Coleta

> Fluxo de ponta a ponta de uma coleta de produtos (inventário, devolução ou validade).
> Units envolvidas: `catalogo-produtos`, `scanner-codigos`, `coletas`, `compartilhamento-whatsapp`, `historico`, `pwa-offline`, `configuracao-empresa`.

## Persona

**Operador de loja**: percorre a área com o celular, lê códigos de barras dos produtos e gera a relação para o responsável/retaguarda.

## Objetivo

Contar/recolher produtos rapidamente por leitura de código de barras e entregar a relação (arquivo `.txt` + resumo no WhatsApp) sem digitar item a item.

## Jornada

```mermaid
journey
    title Operador executa uma coleta de inventário
    section Preparo
      Abre o app (offline ok): 5: Operador
      Escolhe o tipo de coleta: 5: Operador
    section Coleta
      Escaneia produtos: 5: Operador
      Ajusta quantidades/lançamentos: 3: Operador
      Filtra e confere contagens: 4: Operador
    section Entrega
      Revisa produtos/unidades: 4: Operador
      Salva o arquivo .txt: 5: Operador
      Envia ao responsável: 5: Operador
      Consulta no histórico: 4: Operador
```

## Cenários (Gherkin)

### US-CO-1 — Coleta completa (Must)

```gherkin
Dado que estou no menu de coletas
Quando escolho um tipo (Inventário, Devolução ou Validade)
Então uma coleta vazia é criada

Dado que estou coletando
Quando leio um código de barras de um produto
Então o item é adicionado (ou incrementado, se já existir)
E a descrição vem do catálogo

Dado que a coleta tem itens
Quando reviso
Então vejo o total de produtos e unidades

Dado que confirmo a coleta
Quando salvo
Então um arquivo .txt é baixado e a coleta entra no histórico com protocolo
```

### US-CO-2 — Produto não catalogado (Should)

```gherkin
Dado que leio um código que não está no catálogo
Quando o item é adicionado
Então ele aparece com descrição vazia e pode ser editado
```

### US-CO-3 — Coleta retomável (Must)

```gherkin
Dado que estou no meio de uma coleta
Quando saio do app ou recarrego a página
Então a coleta em andamento é retomada
```

### US-CO-4 — Tipos com dados próprios (Should)

```gherkin
Dado que escolho o tipo Validade
Quando registro um item
Então posso informar a data de validade, que sai no arquivo

Dado que escolho o tipo Devolução
Quando reviso
Então o fornecedor é considerado (sugerido do histórico)
```

### US-CO-5 — Envio com arquivo (Must)

```gherkin
Dado que a coleta está revisada
Quando envio
Então o arquivo .txt é compartilhado (ou baixado) e o WhatsApp abre com o resumo
```

## Pós-condições

- Coleta consta em `coletasSalvas` (máx. 30) e é exibida no histórico (aba Coletas).
- Arquivo `.txt` no formato `EAN13;qtd[;validade]`.

## Regras de negócio acionadas

CO-1..CO-14, CA-1..CA-6, EN-1..EN-5 (`_reversa_sdd/domain.md`).

## Lacunas (🔴)

- Limite de 30 coletas sem exportação prévia (ver `coletas/questions.md`).
- Validação de quantidade (inteiro/decimal) não definida.
