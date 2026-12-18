# Histórico

## Visão Geral

Tela somente-leitura que lista as coletas salvas e as notas enviadas, em duas abas, com contadores e ações de cópia. É a memória operacional local do aparelho. 🟢

## Responsabilidades

- Listar coletas salvas (tipo, fornecedor, data, produtos, unidades, linhas, arquivo). 🟢
- Listar notas enviadas (NF-e, fornecedor, data, valor, parcelas, chave) e copiar a chave. 🟢
- Alternar entre abas Coletas/Notas com contadores. 🟢
- Exibir os 30 registros mais recentes por aba. 🟢

## Regras de Negócio

- O histórico é **editável** pelo usuário: registros podem ser **excluídos**. 🟢 *(revisão Q9 — antes era somente-leitura)*
- Deve haver **exportação/backup** do histórico completo. 🟢 *(revisão Q10)*
- Exibe no máximo 30 registros por aba, do mais recente para o mais antigo (`reverse().slice(0,30)`). 🟢
- Coleta salva: `{protocolo, data, tipo, fornecedor, arquivoNome, linhas, produtos, unidades, itens[]}`. 🟢
- Nota salva: `{numero, serie, fornecedor, valor, parcelas, chave, data}`. 🟢
- A aba ativa persiste em `state.historicoAba`. 🟢
- **Escopo de sincronização (revisão Q16):** inicialmente **sem** sincronização entre aparelhos/filiais; o foco atual é um app 100% funcional e, se possível, offline. Sincronização com dashboard administrativo/gerencial é evolução futura. 🟢
- Deve haver **busca/filtro** (data, tipo, fornecedor) e **trilha de auditoria com o autor** (operador) de cada registro. 🟢 *(revisão Q11)*
- **Restrição (Q11):** busca/filtro e auditoria só entram se **não aumentarem significativamente o tamanho do app nem o consumo de memória** — implementação leve, sobre os dados já carregados. 🟢

## Requisitos Funcionais

| ID | Requisito | Prioridade | Critério de Aceite |
|----|-----------|-----------|-------------------|
| RF-01 | Abrir histórico | Must | Tela com abas Coletas/Notas |
| RF-02 | Listar coletas salvas | Must | Cards com resumo e contadores |
| RF-03 | Listar notas salvas | Must | Cards com NF-e, fornecedor, valor |
| RF-04 | Copiar chave da nota | Should | Chave na área de transferência |
| RF-05 | Alternar abas | Should | Aba ativa persiste |
| RF-06 | Estado vazio | Should | Mensagem quando não há registros |
| RF-07 | Excluir registro do histórico | Should | Registro removido após confirmação *(Q9)* |
| RF-08 | Exportar/backup do histórico completo | Must | Gerar arquivo com todos os registros *(Q10)* |
| RF-09 | Busca/filtro (data, tipo, fornecedor) | Should | Lista filtra em tempo real *(Q11)* |
| RF-10 | Trilha de auditoria (autor do registro) | Should | Cada registro guarda o operador que o criou *(Q11)* |

## Requisitos Não Funcionais

| Tipo | Requisito inferido | Evidência no código | Confiança |
|------|--------------------|---------------------|-----------|
| Performance | Exibe no máximo 30 por aba | `HTML/index.html:3336,3344` | 🟢 |
| Performance | Busca/filtro e auditoria **sem** aumento relevante de tamanho/memória (restrição Q11) | `HTML/index.html:3326-3353` | 🟢 |
| Integridade | Histórico passa a ser editável (exclusão permitida — Q9) | `HTML/index.html:3326-3353` | 🟢 |
| Segurança | Dados locais em texto plano | `HTML/index.html:1545` | 🟢 |

## Critérios de Aceitação

```gherkin
Dado que salvei coletas
Quando abro o histórico na aba Coletas
Então vejo as coletas com tipo, data e totais

Dado que enviei notas
Quando abro a aba Notas
Então vejo NF-e, fornecedor, valor e chave

Dado uma nota exibida
Quando clico em copiar chave
Então a chave vai para a área de transferência

Dado que não há registros
Quando abro o histórico
Então vejo a mensagem de vazio
```

## Prioridade (MoSCoW)

| Requisito | MoSCoW | Justificativa |
|-----------|--------|---------------|
| Listar coletas/notas | Must | Consulta operacional |
| Contadores | Should | Contexto rápido |
| Copiar chave | Should | Reuso do dado |
| Cópia/edição/exclusão | Won't | Não implementado no legado |

## Rastreabilidade de Código

| Arquivo | Função / Classe | Cobertura |
|---------|-----------------|-----------|
| `HTML/index.html` | `renderHistorico` (3326), `tipoInfo` (1882) | 🟢 |
| `HTML/index.html` | `ACOES['abrir-historico']` (3882), `ACOES['tab-historico']` (3883), `ACOES['copiar-chave-hist']` (3884) | 🟢 |
| `HTML/index.html` | `fmtDataHora` (1681), `fmtMoeda` (1710) | 🟢 |
