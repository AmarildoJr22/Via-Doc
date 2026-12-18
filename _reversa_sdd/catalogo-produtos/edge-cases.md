# Catálogo de Produtos — Casos Extremos

| # | Cenário | Comportamento esperado | Evidência | Confiança |
|---|---------|------------------------|-----------|-----------|
| EC-01 | Arquivo com linhas em branco | Ignoradas sem erro | `HTML/index.html:4069` | 🟢 |
| EC-02 | Linha com menos de 13 caracteres numéricos | Contada como inválida (`ignoradas++`) | `HTML/index.html:4071` | 🟢 |
| EC-03 | Linha com 13 dígitos e descrição vazia | Contada como inválida | `HTML/index.html:4073` | 🟢 |
| EC-04 | Arquivo com acentuação | Lido em ISO-8859-1 para preservar caracteres | `HTML/index.html:4093` | 🟢 |
| EC-05 | Nenhum produto válido no arquivo | Toast de aviso, catálogo inalterado | `HTML/index.html:4076` | 🟢 |
| EC-06 | Importar duas vezes o mesmo código | Merge mantém um registro (último vence) | `HTML/index.html:4082-4085` | 🟢 |
| EC-07 | Catálogo vazio ao iniciar | `seedExemplo` repõe exemplo preservando cadastro | `HTML/index.html:4134-4143` | 🟢 |
| EC-08 | Busca sem resultados | Lista vazia com mensagem | `HTML/index.html:3312-3320` | 🟢 |
| EC-09 | Remover catálogo e desfazer | `ultimaAcao` restaura lista e flag | `HTML/index.html:3438-3442` | 🟢 |
