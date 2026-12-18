# Notas Fiscais — Perguntas em Aberto

> Lacunas 🔴 que dependem de validação humana antes de reimplementar.

| # | Pergunta | Impacto | Origem |
|---|----------|---------|--------|
| Q-01 | Qual a regra oficial de arredondamento do valor total e dos boletos? O código usa `parseFloat` e exibe com `fmtMoeda`. | Cálculo monetário pode divergir | `HTML/index.html:2878` |
| Q-02 | O CNPJ do emitente deve ser validado (dígitos verificadores) ou apenas exibido? Hoje só é formatado. | Validação de fornecedor | `HTML/index.html:2076` |
| Q-03 | A nota deve ser salva no histórico mesmo quando o envio falha/cancela? Hoje só salva em envio OK. | Perda de registro | `HTML/index.html:3580-3606` |
| Q-04 | Deve haver rascunho persistente entre sessões para nota (hoje `notaAtual` fica no state, mas o fluxo é linear)? | UX/retomada | `HTML/index.html:2775` |
| Q-05 | Existe repositório-fonte Android (APK) com testes ou especificação original? | Fonte de verdade ausente | `HTML/LEIA-ME.md` |
