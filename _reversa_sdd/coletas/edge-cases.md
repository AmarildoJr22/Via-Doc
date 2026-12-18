# Coletas — Casos Extremos

| # | Cenário | Comportamento esperado | Evidência | Confiança |
|---|---------|------------------------|-----------|-----------|
| EC-01 | Código lido com menos de 13 dígitos | Preenche com zeros à esquerda até 13 | `HTML/index.html:2518` | 🟢 |
| EC-02 | Código lido com mais de 13 dígitos | Mantém apenas os 13 últimos | `HTML/index.html:2519` | 🟢 |
| EC-03 | Mesmo produto lido duas vezes | Segundo lançamento `1` no mesmo item (não duplica item) | `HTML/index.html:2520-2521` | 🟢 |
| EC-04 | Produto inexistente no catálogo | Item criado com `descricao:''` | `HTML/index.html:2523-2524` | 🟢 |
| EC-05 | Coleta vazia ao salvar | `toast('Nada para salvar')`, nada baixado | `HTML/index.html:3693` | 🟢 |
| EC-06 | Muitas coletas salvas | A base cresce sem limite (remoção do limite de 30 — Q5) | `HTML/index.html:3698` | 🟢 |
| EC-07 | Share cancelado | `resultadoEnvio={cancelado:true}`; coleta permanece ativa | `HTML/index.html:3722` | 🟢 |
| EC-08 | Envio sem `envioAtual` preparado | `toast('Erro: envio não preparado')` | `HTML/index.html:3718` | 🟢 |
| EC-09 | Lançamento de validade sem data | Arquivo sai com campo vazio após o segundo `;` | `HTML/index.html:2004` | 🟢 |
| EC-10 | Fechar/atualizar com coleta em andamento | `beforeunload` chama `salvarImediato` | `HTML/index.html:4154-4158` | 🟢 |
| EC-11 | Filtro sem resultados | Mensagem "Nenhum item com esse filtro" | `HTML/index.html:4047` | 🟢 |
| EC-12 | Sem coleta ativa e ação disparada | `colecaoAtiva()` null → ação retorna | `HTML/index.html:1575-1578` | 🟢 |
