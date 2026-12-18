-- Via Documentos · esquema inicial (PostgreSQL 14+)
-- Espelha o estado atual do app local (localStorage) para a fase online.
-- Idempotente: pode rodar mais de uma vez.

BEGIN;

CREATE EXTENSION IF NOT EXISTS pgcrypto; -- gen_random_uuid()

-- ---------------------------------------------------------------
-- Cadastros
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS empresas (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  nome        text NOT NULL,
  created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS filiais (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  empresa_id  uuid REFERENCES empresas(id),
  nome        text NOT NULL,
  cidade      text,
  uf          char(2),
  cnpj        text,
  created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS fornecedores (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  nome        text NOT NULL,
  cnpj        text,
  created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS departamentos (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  nome        text NOT NULL,
  created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS funcionarios (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  nome        text NOT NULL,
  filial_id   uuid REFERENCES filiais(id),
  created_at  timestamptz NOT NULL DEFAULT now()
);

-- Catálogo: a chave natural é o GTIN (13 ou 14 dígitos, guardado como texto).
CREATE TABLE IF NOT EXISTS produtos (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  gtin            text NOT NULL UNIQUE,
  descricao       text NOT NULL DEFAULT '',
  departamento_id uuid REFERENCES departamentos(id),
  preco           numeric(12,2),
  estoque         numeric(12,3),
  created_at      timestamptz NOT NULL DEFAULT now(),
  updated_at      timestamptz NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------
-- Notas fiscais e boletos
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notas (
  id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  filial_id     uuid REFERENCES filiais(id),
  chave         char(44) UNIQUE,
  fornecedor    text,
  valor_total   numeric(12,2),
  observacao    text,
  enviada_em    timestamptz,
  created_at    timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS boletos (
  id            uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  nota_id       uuid NOT NULL REFERENCES notas(id) ON DELETE CASCADE,
  parcela       int NOT NULL DEFAULT 1,
  linha         text,
  valor         numeric(12,2),
  vencimento    date,
  observacao    text
);

-- ---------------------------------------------------------------
-- Coletas (inventário, devolução, validade, recebimento)
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS coletas (
  id             uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  filial_id      uuid REFERENCES filiais(id),
  tipo           text NOT NULL CHECK (tipo IN ('inventario','devolucao','validade','recebimento')),
  fornecedor     text,
  departamento_id uuid REFERENCES departamentos(id),
  observacao     text,
  status         text NOT NULL DEFAULT 'aberta' CHECK (status IN ('aberta','salva','enviada')),
  protocolo      text,
  arquivo_nome   text,
  iniciada_em    timestamptz NOT NULL DEFAULT now(),
  finalizada_em  timestamptz
);

CREATE TABLE IF NOT EXISTS coleta_itens (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  coleta_id   uuid NOT NULL REFERENCES coletas(id) ON DELETE CASCADE,
  produto_id  uuid REFERENCES produtos(id),
  codigo      text NOT NULL,
  descricao   text,
  validade    date
);
CREATE INDEX IF NOT EXISTS coleta_itens_coleta ON coleta_itens(coleta_id);

-- Inventário/validade: lançamentos simples. Recebimento: entradas (caixa, fator, avarias, soltas, peso).
CREATE TABLE IF NOT EXISTS coleta_lancamentos (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  item_id     uuid NOT NULL REFERENCES coleta_itens(id) ON DELETE CASCADE,
  qtd         numeric(12,3) NOT NULL,
  created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS coleta_entradas (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  item_id     uuid NOT NULL REFERENCES coleta_itens(id) ON DELETE CASCADE,
  qtd         numeric(12,3) NOT NULL,        -- volumes (laço × camada + caixas soltas)
  unidade     text NOT NULL DEFAULT 'CX',    -- CX, FD, UN
  fator       int NOT NULL DEFAULT 1,        -- unidades por embalagem
  avariados   numeric(12,3) NOT NULL DEFAULT 0,
  soltas      numeric(12,3) NOT NULL DEFAULT 0,
  peso        numeric(12,3) NOT NULL DEFAULT 0,
  created_at  timestamptz NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------
-- Controle de Validade
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS controle_validade (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  filial_id       uuid REFERENCES filiais(id),
  produto_id      uuid REFERENCES produtos(id),
  codigo          text NOT NULL,
  descricao       text,
  validade        date NOT NULL,
  preco           numeric(12,2),
  quantidade      numeric(12,3),
  estoque         numeric(12,3),
  departamento_id uuid REFERENCES departamentos(id),
  lote            text,
  fornecedor      text,
  observacao      text,
  status          text NOT NULL DEFAULT 'ativo' CHECK (status IN ('ativo','conferido','marcado','rebaixa','excluido')),
  created_at      timestamptz NOT NULL DEFAULT now(),
  updated_at      timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS controle_validade_validade ON controle_validade(validade);

-- ---------------------------------------------------------------
-- Licenças (a chave assinada é verificada no app; aqui só o registro)
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS licencas (
  id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  empresa     text NOT NULL,
  serial      text,
  validade    date,
  chave       text,
  created_at  timestamptz NOT NULL DEFAULT now()
);

COMMIT;
