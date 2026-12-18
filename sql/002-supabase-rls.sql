-- Via Documentos · base Supabase (projeto online)
-- RASCUNHO: ajustar quando as tabelas do Sistema Linear chegarem (o Sistema Linear entra com prefixo sl_).
-- Regras seguidas: RLS em tudo, auth.uid() em subselect (cached), indice nas colunas das politicas,
-- funcao de apoio em schema privado, ninguem usa service_role no app.
-- Idempotente: pode rodar mais de uma vez.

BEGIN;

-- ---------------------------------------------------------------
-- 1. Perfis de usuario (1:1 com auth.users) e tenancy por empresa
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.perfis (
  id          uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  nome        text,
  empresa_id  uuid REFERENCES public.empresas(id),
  papel       text NOT NULL DEFAULT 'operador' CHECK (papel IN ('admin','gestor','operador')),
  created_at  timestamptz NOT NULL DEFAULT now()
);

-- Cria o perfil quando um usuario novo entra (Supabase Auth).
CREATE OR REPLACE FUNCTION public.criar_perfil()
RETURNS trigger LANGUAGE plpgsql SECURITY DEFINER SET search_path = ''
AS $$
BEGIN
  INSERT INTO public.perfis (id, nome)
  VALUES (NEW.id, coalesce(NEW.raw_user_meta_data->>'nome', ''))
  ON CONFLICT (id) DO NOTHING;
  RETURN NEW;
END $$;

DROP TRIGGER IF EXISTS ao_criar_usuario ON auth.users;
CREATE TRIGGER ao_criar_usuario AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE FUNCTION public.criar_perfil();

-- ---------------------------------------------------------------
-- 2. Funcao de apoio: empresa do usuario logado
-- ---------------------------------------------------------------
CREATE SCHEMA IF NOT EXISTS private;

CREATE OR REPLACE FUNCTION private.minha_empresa()
RETURNS uuid LANGUAGE sql STABLE SECURITY DEFINER SET search_path = ''
AS $$ SELECT empresa_id FROM public.perfis WHERE id = (SELECT auth.uid()) $$;

REVOKE EXECUTE ON FUNCTION private.minha_empresa() FROM PUBLIC, anon;
GRANT  EXECUTE ON FUNCTION private.minha_empresa() TO authenticated;

-- ---------------------------------------------------------------
-- 3. Coluna de empresa nas tabelas raiz
-- ---------------------------------------------------------------
ALTER TABLE public.fornecedores      ADD COLUMN IF NOT EXISTS empresa_id uuid REFERENCES public.empresas(id);
ALTER TABLE public.departamentos     ADD COLUMN IF NOT EXISTS empresa_id uuid REFERENCES public.empresas(id);
ALTER TABLE public.produtos          ADD COLUMN IF NOT EXISTS empresa_id uuid REFERENCES public.empresas(id);
ALTER TABLE public.notas            ADD COLUMN IF NOT EXISTS empresa_id uuid REFERENCES public.empresas(id);
ALTER TABLE public.coletas          ADD COLUMN IF NOT EXISTS empresa_id uuid REFERENCES public.empresas(id);
ALTER TABLE public.controle_validade ADD COLUMN IF NOT EXISTS empresa_id uuid REFERENCES public.empresas(id);
ALTER TABLE public.licencas         ADD COLUMN IF NOT EXISTS empresa_id uuid REFERENCES public.empresas(id);

CREATE INDEX IF NOT EXISTS fornecedores_empresa      ON public.fornecedores(empresa_id);
CREATE INDEX IF NOT EXISTS departamentos_empresa     ON public.departamentos(empresa_id);
CREATE INDEX IF NOT EXISTS produtos_empresa          ON public.produtos(empresa_id);
CREATE INDEX IF NOT EXISTS notas_empresa             ON public.notas(empresa_id);
CREATE INDEX IF NOT EXISTS coletas_empresa           ON public.coletas(empresa_id);
CREATE INDEX IF NOT EXISTS controle_validade_empresa ON public.controle_validade(empresa_id);
CREATE INDEX IF NOT EXISTS perfis_empresa            ON public.perfis(empresa_id);
CREATE INDEX IF NOT EXISTS boletos_nota              ON public.boletos(nota_id);
CREATE INDEX IF NOT EXISTS coleta_lancamentos_item   ON public.coleta_lancamentos(item_id);
CREATE INDEX IF NOT EXISTS coleta_entradas_item      ON public.coleta_entradas(item_id);

-- ---------------------------------------------------------------
-- 4. RLS nas tabelas raiz: cada empresa ve apenas os proprios dados
-- ---------------------------------------------------------------
DO $$
DECLARE t text;
BEGIN
  FOREACH t IN ARRAY ARRAY['fornecedores','departamentos','produtos','notas','coletas','controle_validade']
  LOOP
    EXECUTE format('ALTER TABLE public.%I ENABLE ROW LEVEL SECURITY', t);
    EXECUTE format('DROP POLICY IF EXISTS %I ON public.%I', t || '_da_empresa', t);
    EXECUTE format(
      'CREATE POLICY %I ON public.%I FOR ALL TO authenticated '
      'USING (empresa_id = (SELECT private.minha_empresa())) '
      'WITH CHECK (empresa_id = (SELECT private.minha_empresa()))',
      t || '_da_empresa', t);
  END LOOP;
END $$;

-- Filiais e funcionarios herdam da empresa da filial.
ALTER TABLE public.filiais ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS filiais_da_empresa ON public.filiais;
CREATE POLICY filiais_da_empresa ON public.filiais FOR ALL TO authenticated
  USING (empresa_id = (SELECT private.minha_empresa()))
  WITH CHECK (empresa_id = (SELECT private.minha_empresa()));

ALTER TABLE public.funcionarios ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS funcionarios_da_empresa ON public.funcionarios;
CREATE POLICY funcionarios_da_empresa ON public.funcionarios FOR ALL TO authenticated
  USING (EXISTS (SELECT 1 FROM public.filiais f WHERE f.id = filial_id AND f.empresa_id = (SELECT private.minha_empresa())))
  WITH CHECK (EXISTS (SELECT 1 FROM public.filiais f WHERE f.id = filial_id AND f.empresa_id = (SELECT private.minha_empresa())));

-- Filhos: acesso pelo pai (boletos -> notas, itens/lancamentos/entradas -> coletas).
ALTER TABLE public.boletos ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS boletos_da_empresa ON public.boletos;
CREATE POLICY boletos_da_empresa ON public.boletos FOR ALL TO authenticated
  USING (EXISTS (SELECT 1 FROM public.notas n WHERE n.id = nota_id AND n.empresa_id = (SELECT private.minha_empresa())))
  WITH CHECK (EXISTS (SELECT 1 FROM public.notas n WHERE n.id = nota_id AND n.empresa_id = (SELECT private.minha_empresa())));

ALTER TABLE public.coleta_itens ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS coleta_itens_da_empresa ON public.coleta_itens;
CREATE POLICY coleta_itens_da_empresa ON public.coleta_itens FOR ALL TO authenticated
  USING (EXISTS (SELECT 1 FROM public.coletas c WHERE c.id = coleta_id AND c.empresa_id = (SELECT private.minha_empresa())))
  WITH CHECK (EXISTS (SELECT 1 FROM public.coletas c WHERE c.id = coleta_id AND c.empresa_id = (SELECT private.minha_empresa())));

ALTER TABLE public.coleta_lancamentos ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS coleta_lancamentos_da_empresa ON public.coleta_lancamentos;
CREATE POLICY coleta_lancamentos_da_empresa ON public.coleta_lancamentos FOR ALL TO authenticated
  USING (EXISTS (SELECT 1 FROM public.coleta_itens ci JOIN public.coletas c ON c.id = ci.coleta_id WHERE ci.id = item_id AND c.empresa_id = (SELECT private.minha_empresa())))
  WITH CHECK (EXISTS (SELECT 1 FROM public.coleta_itens ci JOIN public.coletas c ON c.id = ci.coleta_id WHERE ci.id = item_id AND c.empresa_id = (SELECT private.minha_empresa())));

ALTER TABLE public.coleta_entradas ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS coleta_entradas_da_empresa ON public.coleta_entradas;
CREATE POLICY coleta_entradas_da_empresa ON public.coleta_entradas FOR ALL TO authenticated
  USING (EXISTS (SELECT 1 FROM public.coleta_itens ci JOIN public.coletas c ON c.id = ci.coleta_id WHERE ci.id = item_id AND c.empresa_id = (SELECT private.minha_empresa())))
  WITH CHECK (EXISTS (SELECT 1 FROM public.coleta_itens ci JOIN public.coletas c ON c.id = ci.coleta_id WHERE ci.id = item_id AND c.empresa_id = (SELECT private.minha_empresa())));

-- Licencas: so admin da empresa le/escreve.
ALTER TABLE public.licencas ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS licencas_do_admin ON public.licencas;
CREATE POLICY licencas_do_admin ON public.licencas FOR ALL TO authenticated
  USING (empresa_id = (SELECT private.minha_empresa())
         AND EXISTS (SELECT 1 FROM public.perfis p WHERE p.id = (SELECT auth.uid()) AND p.papel = 'admin'))
  WITH CHECK (empresa_id = (SELECT private.minha_empresa())
         AND EXISTS (SELECT 1 FROM public.perfis p WHERE p.id = (SELECT auth.uid()) AND p.papel = 'admin'));

-- Empresas: o usuario so ve a propria.
ALTER TABLE public.empresas ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS empresas_do_usuario ON public.empresas;
CREATE POLICY empresas_do_usuario ON public.empresas FOR SELECT TO authenticated
  USING (id = (SELECT private.minha_empresa()));

-- Perfis: cada um ve o proprio; admin ve os da empresa.
ALTER TABLE public.perfis ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS perfis_proprios ON public.perfis;
CREATE POLICY perfis_proprios ON public.perfis FOR ALL TO authenticated
  USING (id = (SELECT auth.uid()) OR (empresa_id = (SELECT private.minha_empresa())
         AND EXISTS (SELECT 1 FROM public.perfis p WHERE p.id = (SELECT auth.uid()) AND p.papel = 'admin')))
  WITH CHECK (id = (SELECT auth.uid()));

COMMIT;
