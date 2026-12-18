# Histórico — Tarefas de Implementação

## Pré-requisitos
- [ ] `coletasSalvas`/`notasSalvas` populados pelos fluxos de coleta/nota
- [ ] Formatadores e `copiarTexto` disponíveis

## Tarefas

- [ ] T-01, Modelar registros salvos (coleta e nota)
  - Origem no legado: `HTML/index.html:3697, 3580-3606`
  - Critério de pronto: campos `protocolo/data/tipo/...` e `numero/serie/valor/chave/...`
  - Confiança: 🟢

- [ ] T-02, Implementar `renderHistorico` com abas
  - Origem no legado: `HTML/index.html:3326-3353`
  - Critério de pronto: abas com contadores; lista reversa limitada a 30
  - Confiança: 🟢

- [ ] T-03, Implementar cards de coleta e nota
  - Origem no legado: `HTML/index.html:3336-3349`
  - Critério de pronto: campos exibidos corretamente
  - Confiança: 🟢

- [ ] T-04, Implementar troca de aba e cópia de chave
  - Origem no legado: `HTML/index.html:3883-3884`
  - Critério de pronto: aba persiste; chave copiada
  - Confiança: 🟢

- [ ] T-05, Implementar estados vazios
  - Origem no legado: `HTML/index.html:3335, 3343`
  - Critério de pronto: mensagens exibidas quando não há registros
  - Confiança: 🟢

- [ ] T-06, Implementar exclusão de registro (com confirmação)
  - Origem no legado: n/a (nova função — revisão Q9)
  - Critério de pronto: registro removido de `coletasSalvas`/`notasSalvas` após confirmação
  - Confiança: 🟢

- [ ] T-07, Implementar exportação/backup do histórico completo
  - Origem no legado: n/a (nova função — revisão Q10); reusar `baixarArquivo`
  - Critério de pronto: arquivo com todos os registros é gerado
  - Confiança: 🟢

- [ ] T-08, Implementar busca/filtro (data, tipo, fornecedor)
  - Origem no legado: n/a (nova função — revisão Q11); reusar o padrão de busca do catálogo
  - Critério de pronto: filtra em memória sem novos assets; sem impacto relevante de tamanho/memória
  - Confiança: 🟢

- [ ] T-09, Guardar autor (operador) em cada registro salvo
  - Origem no legado: n/a (nova função — revisão Q11); campo `autor` no objeto salvo
  - Critério de pronto: registro exibe o autor; custo de armazenamento desprezível
  - Confiança: 🟢

## Tarefas de Teste

- [ ] TT-01, Salvar coleta e vê-la no histórico
- [ ] TT-02, Enviar nota e vê-la na aba Notas
- [ ] TT-03, Contadores corretos
- [ ] TT-04, Copiar chave funciona
- [ ] TT-05, Estado vazio exibe mensagem

## Tarefas de Migração de Dados (se aplicável)

- [ ] TM-01, Garantir `coletasSalvas`/`notasSalvas` na migração v10/v11→v12
  - Origem no legado: `HTML/index.html:1590-1602`

## Ordem Sugerida
1. T-01 (modelo)
2. T-02..T-03 (render)
3. T-04..T-05 (interações e vazio)

## Lacunas Pendentes (🔴)
- Deve permitir exclusão, exportação ou busca no histórico?
- Política de retenção além de 30?
