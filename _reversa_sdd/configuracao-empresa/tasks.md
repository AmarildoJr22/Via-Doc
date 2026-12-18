# Configuração / Empresa — Tarefas de Implementação

## Pré-requisitos
- [ ] Persistência (`salvarEstado`) disponível
- [ ] Topbar/UI disponíveis

## Tarefas

- [ ] T-01, Definir `EMPRESAS` e campos de cadastro no estado
  - Origem no legado: `HTML/index.html:1488-1492, 1545-1570`
  - Critério de pronto: 3 empresas; campos filial/gerente/empresa/whatsapp
  - Confiança: 🟢

- [ ] T-02, Implementar `renderCadastro`
  - Origem no legado: `HTML/index.html:2711-2750`
  - Critério de pronto: formulário com todos os campos
  - Confiança: 🟢

- [ ] T-03, Implementar `renderTopbar` (chip pendente/ativo)
  - Origem no legado: `HTML/index.html:2574-2596`
  - Critério de pronto: chip reflete filial/gerente
  - Confiança: 🟢

- [ ] T-04, Implementar salvamento e limpeza do cadastro
  - Origem no legado: `HTML/index.html:3403-3423`
  - Critério de pronto: persiste; limpar gera snapshot
  - Confiança: 🟢

- [ ] T-05, Implementar tema e som
  - Origem no legado: `HTML/index.html:2569-2573, 3390-3402`
  - Critério de pronto: tema/som aplicam e persistem
  - Confiança: 🟢

- [ ] T-06, Integrar undo de cadastro
  - Origem no legado: `HTML/index.html:3424-3432`
  - Critério de pronto: restaura snapshot de cadastro
  - Confiança: 🟢

- [ ] T-07, Cadastro configurável de empresas/filiais (fora do código)
  - Origem no legado: hoje `EMPRESAS` hardcoded (`HTML/index.html:1488-1492`)
  - Critério de pronto: usuário cria/edita empresas e filiais; substitui a lista fixa
  - Confiança: 🟢 *(revisão Q14)*

- [ ] T-08, Suporte a múltiplos perfis/operadores
  - Origem no legado: n/a (nova função — revisão Q15)
  - Critério de pronto: troca de perfil isola os dados por operador
  - Confiança: 🟢 *(revisão Q15)*

## Tarefas de Teste

- [ ] TT-01, Preencher cadastro atualiza chip
- [ ] TT-02, WhatsApp é normalizado para dígitos
- [ ] TT-03, Tema persiste após reload
- [ ] TT-04, Limpar + desfazer restaura valores

## Tarefas de Migração de Dados (se aplicável)

- [ ] TM-01, Garantir campos de cadastro na migração v10/v11→v12
  - Origem no legado: `HTML/index.html:1590-1602`

## Ordem Sugerida
1. T-01..T-02 (modelo + tela)
2. T-03..T-04 (topbar e salvamento)
3. T-05..T-06 (preferências e undo)

## Lacunas Pendentes (🔴)
- Empresas/filiais devem ser configuráveis (fora do código)?
- Múltiplos perfis no mesmo aparelho?
