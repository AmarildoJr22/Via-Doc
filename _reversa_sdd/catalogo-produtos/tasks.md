# Catálogo de Produtos — Tarefas de Implementação

## Pré-requisitos
- [ ] Persistência (`salvarImediato`) disponível
- [ ] `padEAN13` e `soDigitos` disponíveis

## Tarefas

- [ ] T-01, Implementar `catalogoExemplo` e `seedExemplo`
  - Origem no legado: `HTML/index.html:1887-1987`
  - Critério de pronto: catálogo inicial populado no primeiro uso
  - Confiança: 🟢

- [ ] T-02, Implementar `importarCatalogo` (parser posicional)
  - Origem no legado: `HTML/index.html:4059-4095`
  - Critério de pronto: linhas válidas importadas; inválidas contadas
  - Confiança: 🟢

- [ ] T-03, Implementar substituição vs merge por código
  - Origem no legado: `HTML/index.html:4077-4086`
  - Critério de pronto: 1ª importação substitui exemplo; demais mesclam
  - Confiança: 🟢

- [ ] T-04, Implementar `renderCatalogo` com busca e limite
  - Origem no legado: `HTML/index.html:3288-3325`
  - Critério de pronto: 120 itens por render; busca filtra
  - Confiança: 🟢

- [ ] T-05, Implementar detalhe do produto e adicionar à coleta
  - Origem no legado: `HTML/index.html:3854-3881, 3761-3791`
  - Critério de pronto: produto entra na coleta ativa
  - Confiança: 🟢

- [ ] T-06, Implementar remover/restaurar com undo
  - Origem no legado: `HTML/index.html:3840-3852, 3438-3442`
  - Critério de pronto: ações reversíveis por 1 nível
  - Confiança: 🟢

## Tarefas de Teste

- [ ] TT-01, Importar arquivo válido substitui exemplo
- [ ] TT-02, Importar segundo arquivo faz merge sem duplicar
- [ ] TT-03, Linhas inválidas são ignoradas e contadas
- [ ] TT-04, Busca filtra por código e descrição
- [ ] TT-05, Adicionar produto à coleta ativa

## Tarefas de Migração de Dados (se aplicável)

- [ ] TM-01, Garantir `catalogo`/`catalogoEhExemplo` na migração v10/v11→v12
  - Origem no legado: `HTML/index.html:1590-1602`

## Ordem Sugerida
1. T-01 (seed)
2. T-02..T-03 (importação)
3. T-04..T-06 (UI e ações)

## Lacunas Pendentes (🔴)
- Suportar CSV/outros separadores?
- Validar DV do EAN-13?
