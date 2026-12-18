# Notas Fiscais — Design Técnico

## Interface

| Símbolo | Assinatura | Retorno | Observação |
|---------|-----------|---------|------------|
| `validarChaveNFe` | `(chave: string)` | `boolean` | Normaliza com `soDigitos`; exige 44 dígitos |
| `extrairChaveNFe` | `(chave: string)` | `{uf,aamm,cnpj,modelo,serie,numero,tpEmis,cNF,dv}\|null` | `null` se ≠44 |
| `validarCodigoBarrasBoleto` | `(cb: string)` | `boolean` | Código de barras 44 |
| `validarLinha47` | `(linha: string)` | `{ok,ok1,ok2,ok3,okGeral,barcode,fator,valor,vencimento}` | Bancário |
| `validarLinha48` | `(linha: string)` | `{ok,valor,resultados,vencimento}` | Concessionária |
| `fatorParaData` | `(fator: number\|string)` | `string\|null` | Base 2022-05-29; `<1000` → null |
| `notaVazia` | `()` | `{chave,fornecedor,valorTotal,boletos,observacao}` | Default do rascunho |
| `garantirNotaAtual` | `()` | `NotaFiscal` | Cria se `state.notaAtual` nulo |
| `podeIrRevisarNota` | `()` | `boolean` | Chave + fornecedor + valor>0 |
| `msgNota` | `(dados)` | `string` | Texto formatado para envio |
| `enviarNota` | `(texto, onDone)` | `void` | Share → fallback `wa.me` |

## Fluxo Principal

1. `ACOES['abrir-notas']` define `state.tela='notas'`, `notaStep=1` (3456).
2. `renderNotaChave` (2777) desenha entrada da chave; `input-chave` grava dígitos e revalida (3973).
3. `ACOES['nota-continuar']` valida e avança para `notaStep=2` (3465).
4. `renderNotaDados` (2812) + `renderBoletoCard` (2845) capturam fornecedor, valor e boletos (`input-nota`, `input-boleto`).
5. `ACOES['usar-valor-venc']` (3561) usa `validarLinha47/48` para preencher valor/vencimento.
6. `ACOES['nota-revisar']` (3576) checa `podeIrRevisarNota` e vai para `notaStep=3`.
7. `renderNotaRevisar` (2881) + `renderCheck` (2951) exibem checks.
8. `ACOES['nota-enviar']` (3580) monta `msgNota`, chama `enviarNota`, registra `resultadoEnvio` e `notasSalvas`.

## Fluxos Alternativos

- **Chave inválida:** botão Continuar permanece `disabled`; hint atualiza em `atualizarHintChave` (3374).
- **Sem `navigator.share`:** `enviarNota` abre `wa.me?text=...` (2131).
- **Share cancelado (`AbortError`):** `onDone({cancelado:true})`; nada é salvo.
- **Boleto inválido:** `validarLinha47/48` retorna `ok:false`; UI avisa e mantém entrada manual.
- **Scanner de chave/boleto:** `chave-scanner` (3475), `chave-foto` (3485), `boleto-scanner` (3499), `boleto-foto` (3535).

## Dependências

- **Envio** (`compartilharComAnexo`, `enviarNota`) — entrega a mensagem.
- **Scanner** (`abrirScannerGenerico`, `abrirFotoGenerica`) — atalhos de captura.
- **Persistência** (`salvarEstado`, `notasSalvas`) — histórico local.
- **Domínio** (`fatorParaData`, `fmtCNPJ`, `fmtMoeda`) — formatação.

## Decisões de Design Identificadas

| Decisão | Evidência no código | Confiança |
|---------|---------------------|-----------|
| Validação de DV implementada manualmente (sem lib) | `HTML/index.html:1759-1821` | 🟢 |
| Vencimento usa base FEBRABAN pós-reset 2022-05-29 | `HTML/index.html:1825` | 🟢 |
| Boletos embutidos na nota (composição 1:N) | `notaVazia` 2775 | 🟢 |
| Envio sem anexo para nota (só texto) | `enviarNota` 2131 | 🟢 |

## Estado Interno

`state.notaAtual` (rascunho), `state.notaStep` (1–3), `state.notasSalvas` (histórico), `state.resultadoEnvio` (feedback). Persistidos em `localStorage` via `salvarEstado`.

## Observabilidade

- `toast()` para erros/sucesso; `console.error` em ações (`handleClick` 3960).
- Sem métricas/logs remotos.

## Riscos e Lacunas

- 🟡 Sem testes automatizados das validações de DV (risco de regressão) — suíte a criar.
- ✅ **Sem arredondamento**: valores reais exibidos (confirmado na revisão Q1).
- ✅ CNPJ do emitente apenas **exibido**, sem validação de DV (confirmado na revisão Q2).
