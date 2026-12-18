# ERD — Modelo de Dados Completo

> Gerado pelo **Architect** em 2026-11-28. Não há banco relacional; o modelo é o objeto `state` serializado em `localStorage`. Confiança: 🟢 CONFIRMADO.

```mermaid
erDiagram
    STATE ||--o{ PRODUTO : "catalogo[]"
    STATE ||--o{ COLETA : "coletasSalvas[]"
    STATE ||--o{ NOTA_FISCAL : "notasSalvas[]"
    STATE ||--o| NOTA_FISCAL : "notaAtual"
    STATE ||--o{ COLETA : "coletas{inventario|devolucao|validade}"
    STATE }o--|| EMPRESA : "empresa (id)"

    COLETA ||--o{ ITEM_COLETA : "itens[]"
    NOTA_FISCAL ||--o{ BOLETO : "boletos[]"
    ITEM_COLETA }o--|| PRODUTO : "codigo (EAN-13)"
    PRODUTO }o--|| COLETA : "referenciado por"

    STATE {
        number versao
        string tema
        string filial
        string gerente
        string empresa FK
        string whatsapp
        boolean somAtivo
        string tela
        number notaStep
        number coletaStep
        string coletaTipoAtivo
        boolean catalogoEhExemplo
        string coletaFiltro
        string coletaOrdem
        string coletaBusca
        boolean coletaSoma
        boolean coletaCompacto
        string catalogoBusca
        number catalogoLimite
        string historicoAba
    }

    EMPRESA {
        string id PK
        string nome
    }

    PRODUTO {
        string codigo PK "EAN-13"
        string descricao
    }

    NOTA_FISCAL {
        string chave "44 dígitos + DV"
        string fornecedor
        string valorTotal
        string observacao
    }

    BOLETO {
        string linha "44/47/48 dígitos"
        string valor
        string vencimento "ISO date"
    }

    COLETA {
        string tipo "inventario|devolucao|validade"
        string fornecedor
        string observacao
        string iniciadaEm "ISO datetime"
        string protocolo "só em coletasSalvas"
        string data "só em coletasSalvas"
        string arquivoNome "só em coletasSalvas"
        number linhas "só em coletasSalvas"
        number produtos "só em coletasSalvas"
        number unidades "só em coletasSalvas"
    }

    ITEM_COLETA {
        string codigo FK "EAN-13"
        string descricao
        string tipo
        string validade "ISO date (validade)"
        array lancamentos "número|data"
    }
```

## Cardinalidades e observações

| Relação | Cardinalidade | Chave | Nota |
|---------|---------------|-------|------|
| `STATE` → `PRODUTO` | 1:N | `codigo` (EAN-13) | Catálogo local |
| `STATE` → `COLETA` (salvas) | 1:N | índice (máx 30) | Histórico |
| `STATE` → `NOTA_FISCAL` (salvas) | 1:N | índice | Histórico |
| `STATE` → `NOTA_FISCAL` (atual) | 1:0..1 | — | Rascunho do wizard |
| `STATE` → `COLETA` (em andamento) | 1:0..3 | `tipo` | Uma por tipo |
| `COLETA` → `ITEM_COLETA` | 1:N | `codigo` dentro da coleta | Sem duplicidade por coleta |
| `NOTA_FISCAL` → `BOLETO` | 1:N | índice | Embutido |
| `ITEM_COLETA` → `PRODUTO` | N:1 | `codigo` | Referência por chave natural |
| `STATE` → `EMPRESA` | N:1 | `id` | Lista fixa (3) |

**Nota:** não há chaves estrangeiras impostas — a integridade é garantida por código (ex.: `adicionarProdutoPeloScanner` busca `descricao` no catálogo; itens órfãos ficam com `descricao: ''`).
