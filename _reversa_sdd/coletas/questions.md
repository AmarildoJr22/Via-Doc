# Coletas — Perguntas em Aberto

| # | Pergunta | Impacto | Origem |
|---|----------|---------|--------|
| Q-01 | O limite de 30 coletas salvas é regra de negócio ou proteção técnica? Deve exportar antes de descartar? | Perda silenciosa de registros | `HTML/index.html:3698` |
| Q-02 | Quantidades aceitam decimais (peso) ou apenas inteiros? Hoje o modal usa `type=number` sem restrição forte. | Correção de contagem | `HTML/index.html:2148-2173` |
| Q-03 | A devolução deve exigir fornecedor obrigatoriamente na revisão? Hoje só é sugerido, não bloqueia. | Registro incompleto | `HTML/index.html:3673-3691` |
| Q-04 | O arquivo `.txt` deve seguir algum layout específico de sistema de retaguarda (posições fixas)? Hoje é `EAN;qtd`. | Integração com ERP | `HTML/index.html:1999-2010` |
| Q-05 | Coletas em andamento devem ter prazo de expiração? | Dados obsoletos | `HTML/index.html:1572-1573` |
