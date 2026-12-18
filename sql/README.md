# SQL — fase online

Esta pasta guarda o esquema do banco para quando o app deixar de ser só local.
O app offline continua funcionando sem nada disso.

**Decisão (18/12/2026):** banco **Supabase** (PostgreSQL) e hospedagem da interface **Cloudflare**
(Pages, arquivos estáticos). O APK continua funcionando offline; a versão online fala com o Supabase.

## O que já existe

- `001-esquema-inicial.sql` — tabelas espelhando o estado atual do app (cadastros, catálogo,
  notas, boletos, coletas, entradas do recebimento, controle de validade e licenças).
- `002-supabase-rls.sql` — **rascunho** da base Supabase: perfis ligados ao `auth.users`, empresa do
  usuário, `empresa_id` nas tabelas raiz e RLS (cada empresa vê só os próprios dados). Ajustar quando
  as tabelas do Sistema Linear chegarem.

## Regras do Supabase que o projeto segue

1. O app usa só a **anon key** + RLS; `service_role` nunca vai para o app nem para o repositório.
2. Chaves e segredos ficam em variáveis de ambiente (Cloudflare Pages → Settings → Environment
   variables), nunca no código. Veja `.env.example`.
3. `auth.uid()` sempre dentro de subselect nas políticas (`(select auth.uid())`) e índice em toda
   coluna usada por política.
4. Funções de apoio em schema privado (`private.`), com `security definer` e `search_path = ''`.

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
