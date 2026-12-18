# Teste C — ajustes de melhoria (plano)

**Gate:** G2 aprovado pelo usuário em 29/11/2026 — **implementado e validado no emulador**; falta o teste no celular.
**Data:** 2026-11-29 (plano) / 2026-11-30 (fechamento do estado)
**Objetivo:** criar a cópia `HTML/teste-C-*.html` já com os 5 ajustes pedidos, sem tocar em
`HTML/index.html`, `HTML/teste-A-*.html` e `HTML/teste-B-*.html`.

## Estado da execução

| Item | Situação |
|---|---|
| Arquivo `HTML/teste-C-zxing-boletodesc-offline.html` | criado (= A + `boletos-desc-br` + 5 ajustes), 181109 bytes |
| `index.html` / `teste-A` / `teste-B` | intocados (hash `1AEA36D5…` do index confere) |
| Ponte `window.ViaArquivo` (`ArquivoBridge.java`) | criada e registrada em `MainActivity` |
| `menu.html` + `build.ps1` | card TESTE C e cópia para `assets/teste-c.html` |
| Validação no emulador (DOM/CDP + prints) | feita — ver `RETOMAR.md` e `evidencias/` |
| Teste no celular (Redmi 12C) | **pendente** |

Artefato: `Via-Doc-Teste-C-Ajustes.apk` — 906877 bytes, SHA-256
`4B8D00A359DBF5DBA78CD31F9D1B7793C74019EC9DBDC2E04CDBCD660103D12D`.

Achados fora do plano, corrigidos junto (necessários para o ajuste 5):
porta fixa do `AssetServer` (o histórico sumia ao reabrir o app, porque o `localStorage` é por origem)
e restauração de campos com default `null` no `carregarEstado`.

## Decisões fechadas com o usuário

1. **Base do teste-C** = cópia A (ZXing local) **+** o bloco `boletos-desc-br` da cópia B.
   A e B diferem em 56 linhas; C ganha leitura EAN-13/Code128/ITF/QR offline **e** descrição de boleto.
2. **Várias validades do mesmo código** → uma entrada por validade (o mesmo código aparece 2× na lista,
   cada linha com sua data e suas quantidades).
3. **`.txt` sempre `codigo;qtd`** (2 campos), inclusive no módulo validade. As datas aparecem só no
   relatório e na mensagem. Consequência assumida: o arquivo do validade perde o 3º campo.
4. **Botão "Adicionar"** mantém o mesmo texto; no módulo validade fica **bloqueado** até a data ser escolhida.
5. **Histórico**: "Abrir .txt" (app do sistema) **e** "Ver conteúdo" (dentro do app).

## Arquivos

| Arquivo | Ação |
|---|---|
| `HTML/teste-C-zxing-boletodesc-offline.html` | **novo** (A + boletos-desc + os 5 ajustes) |
| `HTML/apk-wrapper/menu.html` | + card do TESTE C |
| `HTML/apk-wrapper/build.ps1` | copia `teste-C` → `assets/teste-c.html` |
| `HTML/apk-wrapper/java/br/com/viadocumentos/teste/ArquivoBridge.java` | **novo** (salvar/abrir/compartilhar) |
| `HTML/apk-wrapper/java/br/com/viadocumentos/teste/MainActivity.java` | registra `window.ViaArquivo` |
| `HTML/apk-wrapper/AndroidManifest.xml` | `WRITE_EXTERNAL_STORAGE` com `maxSdkVersion="28"` (API 24–28) |
| `HTML/index.html`, `teste-A`, `teste-B` | **intocados** |

## Ajuste 1 — lista de itens (`.item-row`)

- `.ir-cod`: 12px → **15px**, peso 700, mono, cor de destaque.
- **Modo compacto**: uma linha só (`grid-template-areas: "cod qtd"`), `.ir-desc` oculta.
  Como a descrição é o alvo do toque para abrir o item, no compacto o **código** passa a abrir o drawer.
- **Exceção necessária**: no módulo validade o compacto continua mostrando a **data** como etiqueta
  pequena ao lado do código — sem ela as duas linhas do mesmo código ficam idênticas e indistinguíveis.
- `@media (max-width:480px)`: compacto também em uma linha (hoje a descrição cai para a 2ª linha).

## Ajuste 2 — relatório (Revisar Envio)

- `.rec-tabela td.cod`: 10px/opacity .85 → **12,5px**, opacity 1, `white-space: nowrap`
  (hoje o número quebra no meio: `78964475004` / `62`).
- Coluna CÓDIGO 28% → **34%**; DESCRIÇÃO recebe o restante; QTD e descrição intactas.
- `.rec-tabela .aux` (contagens): 9px → 10px.

## Ajuste 3 — módulo validade

- Rótulo "Data de validade ~~(opcional)~~ **\***".
- `Enter` no campo quantidade → **foco na validade** (só no tipo `validade`); `Enter`/`change` na
  validade → adiciona.
- `add-item` recusa sem data (`toast` + foco); botão `disabled` enquanto a data estiver vazia.
- Dica do formulário no validade: "Bipe → quantidade → validade → Adicionar."
- **Exemplos removidos do app**: `catalogoExemplo()`, `seedExemplo()`, coletas/notas de demonstração,
  botões "Exemplos"/"Restaurar exemplo"/"Remover exemplo".
  Limpeza **pontual** do estado já salvo no celular: remove só os registros de demonstração
  (`VD-K3J2-A1B2`, `VD-K8M4-C3D4`, `VD-K1P9-E5F6`, `VD-NF-A1B2-C3D4`) e o catálogo marcado
  `catalogoEhExemplo` — coletas reais do usuário não são apagadas.

## Ajuste 4 — datas diferentes no mesmo código

- No tipo `validade`, a identidade da entrada passa a ser **`codigo|validade`**; nos demais módulos
  segue `codigo`.
- `add-item` procura pela chave; drawer, "Salvar data", "+ Contagem", editar e remover usam a chave
  (`data-cod` → `data-key`).
- Relatório: uma linha por entrada (mesmo código 2×, datas distintas).
- `.txt`: uma linha por contagem, `codigo;qtd`.

## Ajuste 5 — salvar e abrir

- **Causa raiz do "Nenhuma coleta iniciada."**: `ACOES['coleta-salvar-final']` faz
  `state.coletas[tipo] = null` antes do `render()`; `colecaoAtiva()` volta `null` e
  `renderColetaWork()` mostra o aviso vazio (linha 3068).
- Correção: guardar snapshot da coleta, **não** zerar antes de renderizar, e mostrar a tela de sucesso
  (`renderColetaEnviado`) com "Coleta salva com sucesso", protocolo, nome do arquivo e botões
  **Nova coleta / Coletas / Abrir .txt**.
- **Download**: ponte nova `window.ViaArquivo.salvar(nome, texto)` → grava em
  `Download/Via Documentos/<nome>.txt` (MediaStore em API 29+; API 24–28 pelo caminho legado) e devolve
  `content://...`. Sem a ponte (Chrome), o HTML cai no `baixarArquivo` atual.
- `window.ViaArquivo.abrir(uri)` (ACTION_VIEW) e `compartilhar(uri)` (send).
- Histórico: cada registro guarda `arquivoUri` + `conteudo`; botões **Abrir .txt**, **Ver conteúdo**,
  **Compartilhar**. Arquivo apagado pelo usuário → aviso, sem quebrar a tela.

## Aceite (evidência exigida)

- Emulador: os 3 módulos, arquivo em `adb shell ls /sdcard/Download/Via*`, abrir o .txt, histórico,
  compacto, relatório e as 2 datas do mesmo código. Screenshots antes do APK.
- Celular (Redmi 12C): os 5 ajustes + leitura de código pela câmera na cópia C.
- Registro em `RETOMAR.md` (artefato, hashes, o que foi medido).

## Riscos

- `.txt` do validade passa a ter 2 campos (decisão confirmada). Se algum importador exigia o 3º campo,
  a importação quebra — reverter é uma linha.
- Compacto no validade mostra a data (exceção ao "só código e quantidade"), senão as linhas ficam idênticas.
- API 24–28 exige permissão de armazenamento para gravar em Download; o aparelho de teste (Android 13/14)
  usa MediaStore e não pede nada.
- A cópia C herda o limite conhecido do HTML: `baixarArquivo` via blob não funciona dentro do WebView —
  por isso a ponte `ViaArquivo` é obrigatória para o requisito de Download.