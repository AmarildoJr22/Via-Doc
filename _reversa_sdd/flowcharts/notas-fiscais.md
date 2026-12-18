# Fluxograma — Módulo `notas-fiscais`

> Wizard de 3 passos controlado por `state.notaStep`. Confiança: 🟢 CONFIRMADO.

```mermaid
flowchart TD
    A[Usuário acessa tela Notas] --> B[Passo 1: Entrada da Chave NFe]
    B --> C{validarChaveNFe 44 dígitos + DV módulo 11}
    C -- inválida --> D[Botão continuar desabilitado + hint de erro]
    C -- válida --> E[extrairChaveNFe: UF, AAMM, CNPJ, Nº, Série]
    E --> F[Passo 2: Dados e Boletos]
    F --> G[Preencher fornecedor e valorTotal]
    G --> H{Adicionar boletos?}
    H -- sim --> I[Entrada linha digitável]
    I --> J{validarCodigoBarrasBoleto módulo 10/11 FEBRABAN}
    J -- inválida --> K[Toast de erro + correção manual]
    J -- válida --> L[fatorParaData extrai vencimento da linha]
    L --> H
    H -- não --> M{podeIrRevisarNota?}
    M -- sim --> N[Passo 3: Revisão]
    N --> O[renderCheck por item: chave, fornecedor, valor, boletos]
    O --> P{Ação de envio}
    P -- Compartilhar/WhatsApp --> Q[enviarNota: navigator.share ou wa.me deep link]
    P -- Salvar --> R[push em notasSalvas + salvarImediato]
    Q --> S[resultadoEnvio salvo + tela de confirmado]
    R --> S
    S --> T[Reset notaAtual = null, notaStep = 1]
```

**Regras embutidas:**
- A chave NFe aceita colagem com pontuação (`soDigitos` remove não-dígitos).
- `podeIrRevisarNota` exige chave válida, fornecedor e valor preenchidos.
- Envio por share anexa arquivo `.txt` gerado por `conteudoArquivoCol`/texto da nota; fallback abre `wa.me` com texto.
