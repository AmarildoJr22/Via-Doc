# SQL — fase online

Esta pasta guarda o esquema do banco (PostgreSQL) para quando o app deixar de ser só local.
O app offline continua funcionando sem nada disso.

## O que já existe

- `001-esquema-inicial.sql` — tabelas espelhando o estado atual do app (cadastros, catálogo,
  notas, boletos, coletas, entradas do recebimento, controle de validade e licenças).

## Como importar tabelas do Sistema Linear

Quando as tabelas chegarem, coloque o arquivo original aqui com numeração nova
(`002-...`, `003-...`) e diga o formato. Os formatos aceitos, do mais simples ao mais completo:

| Formato | Exemplo de nome | O que eu faço |
|---|---|---|
| Dump SQL | `002-sistema-linear.sql` | leio o dump, separo estruturas que já existem e só adiciono as novas |
| CSV por tabela | `002-produtos.csv` | crio a tabela com tipos inferidos e um `COPY` para carregar |
| JSON | `002-produtos.json` | crio a tabela a partir dos campos e carrego com `jsonb_to_recordset` |
| API | URL + credenciais | só com autorização sua; importo por script |

Regras que sigo na importação:

1. **Nada é renomeado nem apagado**: tabelas do Sistema Linear entram com o prefixo `sl_`
   quando o nome colide (`sl_produtos`, `sl_fornecedores`...), e o vínculo com as tabelas do app
   é por chave natural (GTIN/EAN, CNPJ, id).
2. Cada importação vai em um arquivo numerado e idempotente (`CREATE TABLE IF NOT EXISTS`,
   `ON CONFLICT DO NOTHING`), então pode ser rodada duas vezes sem duplicar.
3. Um arquivo `schema.sql` final é gerado como a soma dos numerados, para subir o banco de uma vez.
4. Nenhuma migração roda no banco real sem você aprovar.

## Próximos passos sugeridos

- Chave primária `uuid` nas tabelas do app, com `created_at`/`updated_at` e `deleted_at` (exclusão lógica).
- RLS (Row Level Security) por empresa/filial para quando houver login online.
- Tabela de sincronização: `sync_outbox` (o que o aparelho gravou offline e ainda não subiu).
