# Notas Fiscais — Casos Extremos

> Nível detalhado: ≥2 casos extremos por unit. Confiança: 🟢 salvo indicação.

| # | Cenário | Comportamento esperado | Evidência | Confiança |
|---|---------|------------------------|-----------|-----------|
| EC-01 | Chave colada com máscara/pontuação (`1234...`) | `soDigitos` remove tudo; valida só os dígitos | `HTML/index.html:1715,1760` | 🟢 |
| EC-02 | Chave com 44 dígitos e DV `10` calculado | DV normalizado para `0` antes de comparar | `HTML/index.html:1763` | 🟢 |
| EC-03 | Valor total digitado com vírgula (`1.234,56` ou `1234,56`) | `parseFloat(replace(',','.'))`; vírgula vira ponto | `HTML/index.html:2878` | 🟢 |
| EC-04 | Boleto com fator de vencimento < 1000 | `fatorParaData` retorna `null` → sem vencimento | `HTML/index.html:1823` | 🟢 |
| EC-05 | Linha digitável de concessionária (48 dígitos, começa com 8/9) | Usa módulo 10 no segmento; senão módulo 11 concessionária | `HTML/index.html:1817` | 🟢 |
| EC-06 | Linha digitável com 47 dígitos e um campo inválido | `ok=false`, `resultados` indicam o segmento inválido | `HTML/index.html:1799-1811` | 🟢 |
| EC-07 | Usuário cancela o share | `AbortError` → `resultadoEnvio={cancelado:true}`, nada salvo | `HTML/index.html:2119` | 🟢 |
| EC-08 | Sem suporte a `navigator.share` | Abre `wa.me?text=` com o texto | `HTML/index.html:2131-2146` | 🟢 |
| EC-09 | WhatsApp não cadastrado | `wa.me/?text=` sem número (usuário escolhe contato) | `HTML/index.html:2093` | 🟢 |
| EC-10 | Nota enviada e usuário clica "nova nota" | `notaAtual=null`, `notaStep=1`, `envioAtual=null` | `HTML/index.html:3607-3611` | 🟢 |
