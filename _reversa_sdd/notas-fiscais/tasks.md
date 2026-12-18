# Notas Fiscais — Tarefas de Implementação

## Pré-requisitos
- [ ] Persistência (`localStorage`) disponível (ver unit `historico`)
- [ ] Serviço de envio (`enviarNota`/`compartilharComAnexo`) disponível (ver unit `compartilhamento-whatsapp`)
- [ ] Formatadores (`fmtMoeda`, `fmtCNPJ`, `fmtData`, `soDigitos`) disponíveis

## Tarefas

- [ ] T-01, Implementar `soDigitos` e normalização de entrada
  - Origem no legado: `HTML/index.html:1715`
  - Critério de pronto: string sem não-dígitos
  - Confiança: 🟢

- [ ] T-02, Implementar `validarChaveNFe` (módulo 11, pesos 2→9)
  - Origem no legado: `HTML/index.html:1759-1765`
  - Critério de pronto: chave válida → true; DV errado → false
  - Confiança: 🟢

- [ ] T-03, Implementar `extrairChaveNFe`
  - Origem no legado: `HTML/index.html:1766-1769`
  - Critério de pronto: campos UF/AAMM/CNPJ/modelo/série/número/tpEmis/cNF/DV corretos
  - Confiança: 🟢

- [ ] T-04, Implementar módulos 10/11 e `validarCodigoBarrasBoleto`, `validarLinha47`, `validarLinha48`
  - Origem no legado: `HTML/index.html:1771-1821`
  - Critério de pronto: linhas válidas aceitas, inválidas rejeitadas
  - Confiança: 🟢

- [ ] T-05, Implementar `fatorParaData` (base 2022-05-29)
  - Origem no legado: `HTML/index.html:1822-1829`
  - Critério de pronto: fator 1000+ → data ISO; <1000 → null
  - Confiança: 🟢

- [ ] T-06, Modelo de nota + `notaVazia`/`garantirNotaAtual`
  - Origem no legado: `HTML/index.html:2775-2776`
  - Critério de pronto: rascunho criado/recuperado corretamente
  - Confiança: 🟢

- [ ] T-07, Telas do wizard (chave, dados/boletos, revisão, enviado)
  - Origem no legado: `HTML/index.html:2777-2987`
  - Critério de pronto: navegação 1→2→3 e voltar funcionam
  - Confiança: 🟢

- [ ] T-08, Validação de avanço (`podeIrRevisarNota`) e habilitação de botões
  - Origem no legado: `HTML/index.html:2874-2880`
  - Critério de pronto: botão Revisar só habilita com dados válidos
  - Confiança: 🟢

- [ ] T-09, Preenchimento automático de boleto (`usar-valor-venc`)
  - Origem no legado: `HTML/index.html:3561-3570`
  - Critério de pronto: valor e vencimento preenchidos da linha válida
  - Confiança: 🟢

- [ ] T-10, Mensagem `msgNota` e envio `enviarNota`
  - Origem no legado: `HTML/index.html:2059-2090, 2131-2146`
  - Critério de pronto: texto completo; share e fallback funcionam
  - Confiança: 🟢

- [ ] T-11, Salvar em `notasSalvas` e reset (`nova-nota`)
  - Origem no legado: `HTML/index.html:3580-3611`
  - Critério de pronto: nota no histórico; wizard reiniciado
  - Confiança: 🟢

## Tarefas de Teste

- [ ] TT-01, Happy path: chave válida → dados → revisão → envio
- [ ] TT-02, Chave com DV inválido bloqueia avanço
- [ ] TT-03, Valor zero/negativo bloqueia revisão
- [ ] TT-04, Linha 47 válida preenche valor/vencimento; inválida não preenche
- [ ] TT-05, Share cancelado não salva no histórico

## Tarefas de Migração de Dados (se aplicável)

- [ ] TM-01, Garantir `notasSalvas` e `notaAtual` na migração de estado (v10/v11→v12)
  - Origem no legado: `HTML/index.html:1590-1602`

## Ordem Sugerida
1. T-01..T-05 (domínio puro, testável isoladamente)
2. T-06..T-08 (modelo + telas)
3. T-09..T-11 (automação e envio)

## Lacunas Pendentes (🔴)
- Regra de arredondamento monetário não explícita.
- Validação de CNPJ do emitente limitada ao formato.
- Sem suíte de testes legada para replicar.
