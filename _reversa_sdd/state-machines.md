# Máquinas de Estado — Via Documentos Metro Edition

> Gerado pelo **Detective** em 2026-11-28. Nível: **detalhado**. Confiança: 🟢 CONFIRMADO.

O sistema tem três máquinas de estado relevantes: **navegação/telas**, **ciclo de vida da coleta** e **ciclo de vida da nota fiscal**. Todas são persistidas em `state` (`localStorage`).

## 1. Navegação / telas (`state.tela`)

Valores possíveis: `home`, `cadastro`, `notas`, `coleta`, `coleta-work`, `catalogo`, `historico`.

```mermaid
stateDiagram-v2
    [*] --> home
    home --> cadastro
    home --> notas
    home --> coleta
    home --> catalogo
    home --> historico
    cadastro --> home
    catalogo --> home
    historico --> home
    coleta --> coleta_work: selecionar tipo (coletaTipoAtivo)
    coleta_work --> coleta: voltar no passo 1
    coleta --> home
    notas --> home: voltar no passo 1
```

**Gatilhos:** ações `ir-home`, `ir-cadastro`, `abrir-notas`, `abrir-coleta`, `abrir-coleta-tipo`, `abrir-catalogo`, `abrir-historico`, `voltar` (usa `getAnterior()`).
**Regra:** `voltar()` desce um nível do wizard; na raiz de cada tela volta para `home`.

## 2. Ciclo de vida da Coleta

```mermaid
stateDiagram-v2
    [*] --> Inexistente
    Inexistente --> EmAndamento: novaColeta(tipo)
    EmAndamento --> EmAndamento: add item / lançamento / editar
    EmAndamento --> Pausada: pausar-coleta (salva estado)
    Pausada --> EmAndamento: reabrir tipo na próxima sessão
    EmAndamento --> Salva: salvar-coleta / coleta-salvar-final
    EmAndamento --> Enviada: coleta-enviar (share ok)
    EmAndamento --> EmAndamento: share cancelado (AbortError)
    Salva --> [*]: coletasSalvas (máx 30)
    Enviada --> [*]: coletasSalvas (máx 30)
```

**Passos internos (`coletaStep`):** 1 = itens; 2 = revisão; 3 = enviado.
**Regras:**
- Só existe **uma coleta em andamento por tipo** (`state.coletas[tipo]`).
- Salvar/enviar **limpa** `state.coletas[tipo]` e grava em `coletasSalvas` (limite 30).
- `beforeunload` persiste coletas com itens, então "pausada" é implícito (sem flag dedicada).

## 3. Ciclo de vida da Nota Fiscal

```mermaid
stateDiagram-v2
    [*] --> Rascunho: abrir-notas / nova-nota
    Rascunho --> ChaveOk: validarChaveNFe(chave) == true
    ChaveOk --> Rascunho: chave editada/inválida
    ChaveOk --> DadosProntos: fornecedor + valor > 0
    DadosProntos --> Revisao: nota-revisar
    Revisao --> DadosProntos: voltar
    Revisao --> Enviada: nota-enviar (share ok)
    Revisao --> Revisao: share cancelado
    Enviada --> [*]: notasSalvas
```

**Passos internos (`notaStep`):** 1 = chave; 2 = dados/boletos; 3 = revisão.
**Regras:**
- `podeIrRevisarNota()` exige chave válida + fornecedor + valor > 0.
- Após envio, `nova-nota` zera `notaAtual` e `notaStep`.

## 4. Resultado de envio (`state.resultadoEnvio`)

```mermaid
stateDiagram-v2
    [*] --> Nulo
    Nulo --> Sucesso: share/anexo ok
    Nulo --> Fallback: share indisponível → download + wa.me
    Nulo --> Cancelado: AbortError
    Sucesso --> Nulo: nova coleta / voltar revisão
    Fallback --> Nulo: nova coleta
    Cancelado --> Nulo: nova coleta
```

**Campos:** `{ok, via, protocolo, baixou}` ou `{cancelado:true}`.

## 5. Scanner (`_scanner` — estado transitório, não persistido)

```mermaid
stateDiagram-v2
    [*] --> Inativo
    Inativo --> Ativo: iniciarScanner (stream ok)
    Inativo --> Erro: getUserMedia falha / sem BarcodeDetector
    Ativo --> Ativo: frame lido (multi) / frame sem leitura
    Ativo --> Inativo: pararScanner / primeiro código (single)
    Ativo --> Erro: exceção no detect
    Erro --> Inativo: fallback foto/manual
```

**Regras:** debounce de re-leitura (`noReadFrames >= 4` libera o mesmo código); `busy` serializa detecções; modo `multi` acumula até `scan-finalizar`.
