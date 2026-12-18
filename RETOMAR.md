# RETOMAR AMANHÃ — teste de leitor (Via Documentos)

Estado salvo em 29/11/2026, antes de encerrar a sessão. Projeto **não é repo git**: nada foi commitado.

## O que estamos fazendo

Comparar, no celular real, dois motores de leitura de código de barras **offline**, em duas cópias do app:

| Cópia | Arquivo | Motor |
|---|---|---|
| A | `HTML/teste-A-zxing-offline.html` | ZXing local (js + wasm vendorizados) |
| B | `HTML/teste-B-jsqr-boletodesc-offline.html` | jsQR na câmera + `boletos-desc-br` na validação |
| C | `HTML/teste-C-zxing-boletodesc-offline.html` | A + `boletos-desc-br` + os 5 ajustes de coleta (versão em teste) |

`HTML/index.html` (app original) **não pode ser alterado** — segue intacto.

## Onde paramos

- **Rodada atual (08/12/2026)**: **unidade solta** evidenciada na conferência, no relatório e no WhatsApp (`Recebido 456 · Coletado 473 · Avarias 12 · Soltas 5`), campo de edição de soltas e **calculadora** reposicionada/oculta sobre cortinas e modais. Artefato `Via-Doc-Teste-E-r7-Soltas.apk`, SHA-256 `58E3D935…`. Detalhes em `_reversa_sdd/teste-e/plano-controle-validade.md`.
- **Rodada anterior (07/12/2026)**: tela inicial (abertura) na cópia **E**, com a pergunta sobre login/licença documentada. Artefato `Via-Doc-Teste-E-r4-Abertura.apk`, SHA-256 `B959CF89…`.
- **Rodada anterior (07/12/2026)**: correções da auditoria aplicadas na cópia **E** e no invólucro;
  artefato `Via-Doc-Teste-E-r2-Correcoes.apk`, SHA-256 `DD6095B6…`. Relatório e status em
  `_reversa_sdd/auditoria/relatorio-qualidade.md`. Testes dos validadores em `tests/validadores.test.js`.
- **Rodada anterior (06/12/2026)**: cópia **E** (`HTML/teste-E-controle-validade.html`) com o novo
  **Controle de Validade** (alteração 6): incluir com scanner/foto/catálogo, preço, lote, departamento,
  filtros por situação, aviso de vencimento e exportação CSV. Artefato
  `Via-Doc-Teste-E-Controle-Validade.apk`, SHA-256 `80AC8D06…`.
- **Rodada anterior (06/12/2026)**: cópia **D** com as alterações 1–6 e os ajustes de
  recebimento/boletos/inventário. **Aprovada pelo usuário no celular**: `Via-Doc-Teste-D-r3.apk`,
  SHA-256 `6F41A811…`. Detalhes em `_reversa_sdd/teste-d/plano-alteracoes-1-5.md`.
- **Rodada anterior (29–30/11/2026)**: a cópia **C** nasceu com os 5 ajustes pedidos e a ponte de arquivo.
  Artefato `Via-Doc-Teste-C-Ajustes.apk` (raiz) — detalhes, evidências e prints na seção
  "Ajustes da cópia C" abaixo.
- **Fase A concluída**: FOTO abre a câmera e grava em `cache/fotos/` (privado, fora da galeria), com
  limpeza automática.
- **Fase B concluída**: o **ESCANEAR** do APK agora é **nativo** (Camera2 + ZXing). O HTML não mudou —
  ele já chamava `window.AndroidScanner.openScanner(json)` e recebe em `window.ViaNativeScanner.onScan`.
  Sem ML Kit e sem Gradle: uma única dependência vendorizada (`libs/zxing-core-3.5.3.jar`, 607 KB).
- **Testado e aprovado pelo usuário no celular (Redmi 12C)**: [FOTO] e [ESCANEAR] dos módulos **Notas**,
  **Boletos** e **Coletas**. O artefato aprovado é o `Via-Doc-Teste.apk` com SHA-256
  `75DD34A55EF74107AC331A239A1969601F9FF16E75C34CDF2E84384350FB895F` — não rebuildar sem necessidade;
  qualquer mudança futura invalida este aceite.

## Artefato entregue

`Via-Doc-Teste.apk` (raiz do pacote) — 861756 bytes
SHA256 `75DD34A55EF74107AC331A239A1969601F9FF16E75C34CDF2E84384350FB895F`
Assinado com a keystore de **debug** (v2+v3), `zipalign` verificado. Não é build de release.
O APK é `android:debuggable="true"` de propósito: é artefato de teste e permite `adb run-as` para
inspecionar `cache/fotos`.

## Ajustes da cópia C (29/11/2026) — entregues para teste no celular

`HTML/teste-C-zxing-boletodesc-offline.html` = cópia A (ZXing local, 1D + QR) + bloco `boletos-desc-br`
da cópia B + os 5 ajustes pedidos. `index.html`, `teste-A` e `teste-B` **não foram tocados**.

| # | Ajuste | O que foi feito |
|---|---|---|
| 1 | Código pequeno na lista | `.ir-cod` 12px → **15px/700**; **modo compacto** vira uma linha só (`cod qtd`), descrição oculta e o código passa a abrir o item. No módulo validade o compacto mostra também `venc dd/mm/aaaa` (senão as duas linhas do mesmo código ficam idênticas). |
| 2 | Relatório ilegível | `.rec-tabela td.cod` 10px/opacity .85 → **12,5px/600** e sem quebrar o número no meio; coluna CÓDIGO 28% → **34%**. Descrição e QTD intactas. |
| 3 | Validade obrigatória | Rótulo `Data de validade *`; Enter na quantidade → foco na validade; botão "Adicionar" (mesmo texto) nasce **bloqueado** e libera ao escolher a data; `add-item` recusa sem data. Todos os exemplos saíram (catálogo, coletas/notas demo, botões) e o que já estava salvo no aparelho é limpo por protocolo (`VD-K3J2-A1B2`, `VD-K8M4-C3D4`, `VD-K1P9-E5F6`, `VD-NF-A1B2-C3D4`) sem tocar em coleta real. |
| 4 | Mesmo produto, datas diferentes | Identidade da entrada no validade é `codigo|validade`; o mesmo código aparece 2×, cada linha com sua data e suas quantidades. "Salvar data" no drawer junta as contagens se a data nova já existir. |
| 5 | "Nenhuma coleta iniciada." | Causa raiz: `coleta-salvar-final` zerava `state.coletas[tipo]` antes do render. Agora guarda o snapshot em `resultadoEnvio.coleta` e a tela mostra **"Coleta salva com sucesso"** + protocolo + arquivo, com **Abrir .txt / Ver conteúdo / Compartilhar**. |

### Arquivo em Download (ponte nativa)

`window.ViaArquivo.salvar(nome, texto)` → `Download/Via Documentos/<nome>.txt` via MediaStore (API 29+);
API 24–28 grava direto na pasta pública (`WRITE_EXTERNAL_STORAGE maxSdkVersion=28`). `abrir(uri)` e
`compartilhar(uri)` usam o `content://` devolvido. No navegador comum o HTML cai no download antigo.
O histórico guarda `arquivoUri` + `conteudo`, então "Abrir .txt" e "Ver conteúdo" funcionam depois de reiniciar.

### Defeito achado no caminho: o histórico sumia ao reabrir o app

`AssetServer` abria `ServerSocket(0)` → **porta aleatória** a cada abertura; o `localStorage` é por origem
(host+porta), então tudo que estava salvo ficava em outra origem. Passou a usar a porta fixa **8787**
(com fallback para a aleatória se estiver ocupada). `carregarEstado` também não restaurava campos cujo
default é `null` (`coletaTipoAtivo`, `resultadoEnvio`) — corrigido.

### Evidência (emulador Android 37, WebView Chromium, `emulator-5554`)

Prints em `_reversa_sdd/teste-c/evidencias/` (01 menu, 02 lista compacta validade, 03 revisar,
04 coleta salva, 05 histórico, 06 inventário compacto). Medido no DOM via CDP:

- botão Adicionar: `disabled=true` sem data, `false` depois; Enter na quantidade → `activeElement=c-validade`.
- lista compacta: `grid-template-areas="cod qtd"`, descrição com `offsetParent=null`, `.ir-cod` 15px/700.
- relatório: `td.cod` 12,5px/600/`white-space:nowrap`; 2 linhas do mesmo código com VENC 31/12/2026 e
  30/06/2027, QTD 7 e 3.
- salvar: tela "Coleta salva com sucesso", `content://media/external/downloads/65`;
  `ls /sdcard/Download/Via Documentos/` mostra o .txt com `codigo;qtd` (ex.: `7898411670157;7`).
- reabrir o app: histórico e `arquivoUri` continuam lá.
- "Abrir .txt" entrega o intent (no emulador cai no `ResolverActivity` porque não há app de texto instalado;
  no celular abre o visualizador).

### Artefato desta rodada

`Via-Doc-Teste-C-Ajustes.apk` (raiz) — 906877 bytes
SHA256 `4B8D00A359DBF5DBA78CD31F9D1B7793C74019EC9DBDC2E04CDBCD660103D12D`
Assinado com a keystore de **debug**. `HTML/apk-wrapper/menu.html` ganhou o card TESTE C e o `build.ps1`
copia `teste-C` para `assets/teste-c.html`.

## Causa raiz do defeito do [FOTO] (já corrigido)

Duas camadas, ambas no invólucro do APK (o HTML estava certo — funciona no Chrome):

1. O `WebView` não implementava `onShowFileChooser`, então todo `<input type="file">` era ignorado em
   silêncio — tocar em FOTO não abria nada.
2. Depois disso, FOTO abria a **galeria** em vez da câmera: o `capture="environment"` do HTML só é
   honrado se o app nativo olhar `FileChooserParams.isCaptureEnabled()`.

Estado atual: FOTO abre o app de câmera e grava em pasta privada (`cache/fotos/`), com `FotoProvider`
(ContentProvider próprio, ~40 linhas) no lugar do `FileProvider` do AndroidX. Fotos de documento não
passam pela galeria e são apagadas a cada nova captura / abertura do app.

## Defeito do WhatsApp (envio de relatório) — corrigido no invólucro

Sintoma no celular: `Não foi possível carregar a página da Web no endereço
whatsapp://send/?phone=...&text=... porque: net::ERR_UNKNOWN_URL_SCHEME`. No HTML (Chrome) funciona.

Causa raiz (medida, não suposta): o HTML das cópias A/B envia por `window.location.href = 'https://wa.me/<num>?text=...'`.
Medido com `curl -A <UA Android>`: `wa.me` responde **302** para
`https://api.whatsapp.com/send/?phone=...&type=phone_number&app_absent=0`, e essa página (título
"Share on WhatsApp") é quem dispara a navegação para `whatsapp://send/?...`. O `WebView` do invólucro não
tinha `shouldOverrideUrlLoading`, então tentava carregar `whatsapp://` dentro dele mesmo → `ERR_UNKNOWN_URL_SCHEME`.

Correção (só `HTML/apk-wrapper/java/.../MainActivity.java`, ~18 linhas): `shouldOverrideUrlLoading(WebResourceRequest)`
→ `tratarUrl()`: `http/https/blob/data/file/about/javascript` seguem no WebView; qualquer outro esquema vira
`Intent.ACTION_VIEW`. Sem app que atenda, loga `nenhum app atende <url>` (nada quebra).

Evidência no emulador (`HTML/apk-wrapper/passos-whatsapp.json` via CDP + logcat), com o APK novo instalado:
- `location.href='whatsapp://send/?phone=...'` → `location.href` continua `http://127.0.0.1:<porta>/teste-a.html`
  e loga `nenhum app atende whatsapp://...` (o emulador não tem WhatsApp) — ou seja, a navegação foi interceptada.
- **Cadeia real**: `location.href='https://wa.me/5511999999999?text=teste'` → o WebView chega em
  `https://api.whatsapp.com/send/?...` e o log mostra exatamente a URL do defeito
  (`whatsapp://send/?phone=5511999999999&text=teste&type=phone_number&app_absent=0`) caindo no `tratarUrl`.
- Controle positivo: `tel:5511999999999` → `esquema externo -> tel:...` e `topResumedActivity=com.google.android.dialer`.
  Prova que o `ACTION_VIEW` realmente entrega para o app do sistema.
- Aceito no celular (Redmi 12C, com WhatsApp): o envio do relatório abre o WhatsApp com o texto.

## Evidências medidas (emulador Android 37, WebView Chromium)

- Teste A: `Scanner ativo · ZXing local`; Code128 44 díg → `35241112345678000199550010000001231123456781`; EAN-13 → `7891000315507`.
- Teste B: `Scanner ativo · jsQR (só QR)`; jsQR decodifica QR.
- [FOTO] no APK final (toque real no seletor do sistema, nas duas cópias): `✓ Lido: 44 dígitos` com a chave preenchida.
- [FOTO] pela câmera (APK atual, emulador): câmera abre (`camera aberta; destino=content://br.com.viadocumentos.teste.fotos/...`),
  foto de **1440x1920 / 62 KB** em `cache/fotos/`, **zero** entrada nova em `content://media/...`,
  preview no WebView e decodificação executada. Duas capturas → 1 arquivo; reabrir o app → pasta vazia;
  cancelar → arquivo apagado. Sem app de câmera → cai no seletor de fotos e lê.
  Imagem girada 90° também decodifica (não há problema de orientação).
- Log do WebView: `seletor de arquivo pedido; capture=true` → `seletor devolveu: content://...` → `200 vendor/zxing/zxing_reader.wasm`.
- Zero erros de console.

### Fase B — ESCANEAR nativo (Camera2 + ZXing), medido no emulador Android 37

Encanamento provado de ponta a ponta (o decode em si só se prova no celular):

- Ponte: `window.AndroidScanner.openScanner(json)` existe no WebView → `ScannerActivity` abre
  (`topResumedActivity=.../.ScannerActivity`) e loga `scanner nativo aberto; formato=... multiplo=...`.
- Câmera: `scanner nativo ativo; frame 1280x720` (YUV do sensor chega ao decodificador).
- Retorno: BACK → log `scanner encerrado` e `window.ViaNativeScanner.onClosed()` executado no JS.
- Erro: sem permissão de câmera o scanner **não abre** e o JS recebe exatamente um
  `ViaNativeScanner.onError("Permita o acesso à câmera para escanear.")`.
- Modo múltiplo (`allowMultiple:true`): abre com `multiplo=sim` e continua aberto até o BACK.
- FOTO da fase A revalidada depois da mudança: `seletor de arquivo pedido; capture=true` →
  `camera aberta; destino=content://br.com.viadocumentos.teste.fotos/...`; cancelar → pasta `cache/fotos` vazia.
- Decodificador (JVM, mesmo jar e mesmas opções): `code128_44.png` → CODE_128 44 dígitos, `ean13b.png` →
  EAN_13 7891000315507, `qr.png`/`qr_boleto.png`/`qr_gtin.png` → QR_CODE, `code128.png` → CODE_128 123456789012.
  `ean13.png` falha: barras de ~1 px (fixture ruim, não é regressão) — a fixture boa é `ean13b.png`.

### GTIN: o que falhou no celular e o que foi corrigido (segunda rodada)

Relato do usuário no Redmi 12C: notas e boletos (1D, offline) **ótimos**; GTIN **não leu**, nem em barras
1D nem em QR (a câmera abriu).

Medição local (`testes-jvm/EscalaCheck.java`: código composto dentro de um frame 1920x1080, mesmo jar e
mesmos hints):

| código | 120 px | 200 px | 300 px | 300 px + desfoque |
|---|---|---|---|---|
| EAN-13 | falha | lê | lê | **falha** |
| QR | lê | lê | lê | lê |
| Code128 44 díg | falha | falha | falha | — |

Duas causas independentes, ambas no invólucro (o HTML não mudou):

1. **QR nunca era tentado**: a tela de produto pede `['ean_13','ean_8','upc_a','upc_e','code_128','code_39','itf']`
   e o leitor nativo respeita a lista, então `qr_code` ficava de fora. Agora o leitor completa a lista com
   `QR_CODE` quando ela não está vazia (as outras telas já pedem QR, sem mudança de comportamento).
   jsQR **não** é a saída: ele só lê QR (não lê EAN-13) e a tela de produto nem pede QR, então o jsQR nunca
   seria chamado.
2. **EAN-13 pequeno/desfocado**: ~3 px por módulo é o limite. Adicionado **zoom central de 1,5x** via
   `SCALER_CROP_REGION` (2/3 do sensor) — o sensor entrega recortado, sem custo de CPU. Medido no emulador:
   `scanner nativo ativo; frame 1280x720 recorte=853x640`, frames continuam chegando.

Verificado no emulador após a mudança: `formatos=[EAN_13, EAN_8, UPC_A, UPC_E, CODE_128, CODE_39, ITF, QR_CODE]`
e a Activity abre normalmente. O decode real continua pendente de teste no celular.

### Terceira rodada — giro/zoom rejeitados; roteamento por tela (decisão final)

Diagnóstico (mantido como registro): a prévia nativa chegava deitada 90° (o `TextureView` estica o frame sem
girar), e o leitor 1D do ZXing só varre linhas horizontais. `testes-jvm/RotacaoCheck.java` prova que o frame
deitado não decodifica e que girar 90° recupera o EAN-13.

Essa correção **foi revertida**: com a prévia girada e o zoom de 1,5x, DANFE/boleto (que são lidos com o
celular **na horizontal**, pela extensão do código) deixaram de funcionar — os módulos ficaram "desconfigurados".

Decisão do usuário (esta versão):

- **Notas e boletos** (formatos 1D, `allowMultiple=false`) → **leitor nativo**, exatamente como na penúltima
  versão (QR incluído na lista + zoom central de 1,5x, sem giro de prévia).
- **GTIN / produto** (`allowMultiple=true`, única tela com esse campo) → **leitor do próprio HTML** (câmera do
  WebView), como na versão de 587 KB onde o GTIN já funcionava. O `openScanner` do nativo, nesse caso, esconde
  a ponte (`window.AndroidScanner = null`), repete o clique do botão `[data-act="abrir-scanner"]` e restaura a
  ponte — o HTML então abre o drawer com a câmera do WebView e decodifica com o ZXing local. O HTML não mudou.

Medido no emulador com esta versão:

- Produto: `topResumedActivity=.../.MainActivity`, drawer aberto, vídeo `720x1280 ready=4`,
  `Scanner ativo · ZXing local`, log `produto: leitor do HTML (camera do WebView)`.
- DANFE: `topResumedActivity=.../.ScannerActivity`, `formatos=[CODE_128, ITF, QR_CODE]`, `recorte=853x640`.

Observação de teste: escolher no seletor a **foto errada** (ex.: um print da tela) resulta em
"Não foi possível ler" — comportamento correto, não é defeito.

Limite não exercitado: o caso "nenhum app atende" (sem câmera **e** sem galeria) não foi reproduzido —
o emulador sempre acha um picker alternativo (`com.android.providers.media.module`).

## Invólucro do APK (fonte versionada no projeto)

`HTML/apk-wrapper/`:

| Arquivo | Para quê |
|---|---|
| `build.ps1` | gera o APK sem Gradle (aapt2 + javac + d8 + zipalign + apksigner) e monta `assets/` a partir de `HTML/` |
| `AndroidManifest.xml` | INTERNET, CAMERA, activity retrato |
| `java/.../MainActivity.java` | WebView, permissão de câmera, **`onShowFileChooser`** (câmera ↔ galeria) |
| `java/.../FotoProvider.java` | ContentProvider que serve `cache/fotos/` ao app de câmera |
| `java/.../ScannerActivity.java` | leitor nativo Camera2 + ZXing (frames YUV 1920x1080, `TRY_HARDER`) |
| `libs/zxing-core-3.5.3.jar` | única dependência da fase B (607 KB, vendorizada; SHA-256 em `.jar.sha256`) |
| `testes-jvm/DecodificadorCheck.java` | auto-checagem do decodificador: mesmo jar, mesmas opções, sobre as fixtures |
| `testes-jvm/EscalaCheck.java` | mede o tamanho mínimo/desfoque em que o código ainda decodifica num frame 1920x1080 |
| `testes-jvm/RotacaoCheck.java` | prova que o frame "deitado" não decodifica e o giro de 90° recupera o EAN-13 |
| `java/.../AssetServer.java` | servidor HTTP mínimo em `127.0.0.1` servindo os assets do APK |
| `menu.html` | tela inicial do APK (escolhe Teste A / Teste B) — entra como `assets/index.html` |
| `res/` | ícone e `app_name` |
| `cdp.js` + `passos-*.json` | depuração do WebView via DevTools (avaliar JS, ler console) |
| `imagens-teste/` | `code128_44.png` (chave NF-e), `ean13b.png`, `qr_*.png` — fixtures de regressão |

Rebuild (a partir desta pasta):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File HTML\apk-wrapper\build.ps1
# saída: HTML\apk-wrapper\build\via-doc-teste.apk
```

Requisitos do ambiente (todos já instalados, nada novo precisa ser baixado):
- SDK: `%LOCALAPPDATA%\Android\Sdk` — build-tools `36.0.0`, platforms `android-37.0`
- JDK: `JAVA_HOME` = `C:\Program Files\Android\Android Studio\jbr`
- debug keystore: `%USERPROFILE%\.android\debug.keystore` (senha `android`, alias `androiddebugkey`)
- `adb`: `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`
- AVD: `Medium_Phone_API_37.0`
- Python só é necessário se quiser servir o HTML por HTTP no PC (`python -m http.server 8080`) — **não** é preciso para o APK.

## Comandos úteis (retomada)

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

# emulador
& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Medium_Phone_API_37.0

# instalar / reabrir
& $adb install -r Via-Doc-Teste.apk
& $adb shell am start -n br.com.viadocumentos.teste/.MainActivity

# logs do invólucro e do console JS
& $adb logcat -c; & $adb logcat -v brief | Select-String "ViaTeste|ViaWeb"

# DevTools do WebView (a porta alvo muda a cada reinstalação)
$p = (& $adb shell pidof br.com.viadocumentos.teste) -replace "\s",""
& $adb forward tcp:9222 "localabstract:webview_devtools_remote_$p"
(Invoke-WebRequest http://127.0.0.1:9222/json/list -UseBasicParsing).Content

# captura de tela — NUNCA usar ">" no PowerShell (corrompe o PNG)
& $adb shell screencap -p /sdcard/x.png; & $adb pull /sdcard/x.png .

# inspecionar a UI do seletor de fotos
& $adb shell uiautomator dump /sdcard/ui.xml; & $adb pull /sdcard/ui.xml .
```

Para testar [FOTO] no emulador: enviar a imagem para a galeria antes
(`adb push HTML\apk-wrapper\imagens-teste\code128_44.png /sdcard/Pictures/chave.png` +
`content call --uri content://media/external --method scan_file --arg /sdcard/Pictures/chave.png`) e lembrar
que o seletor mostra a **foto mais recente primeiro** — prints recentes aparecem na frente.

## Pendências e riscos

- **Licença**: a chave privada em `licenca/chave-privada.pem` precisa de backup seguro e nunca deve ser compartilhada (sem ela não se emite licença nova). A licença é o portão de entrada do app desde 08/12/2026.

- [x] **Aceito no celular**: `Via-Doc-Teste-WhatsApp.apk` (raiz) — 861756 bytes,
      SHA256 `65328F9B2A92849211478FA28D1549129627B97D71681BC0DC3A42C7F270A0FB`, `zipalign`/`apksigner` exit 0.
      Corrige o `ERR_UNKNOWN_URL_SCHEME`: o envio de relatório abre o WhatsApp com o texto.
      `Via-Doc-Teste.apk` (`75DD34A5...`) fica como artefato anterior, não usar mais para teste.
- [ ] Informar ao agente **quais novos módulos/funcionalidades** devem entrar (lista: o que faz, de onde vêm os
      dados, para onde vão) — vão para a cópia `HTML/teste-C-*.html`, que já está criada (G1 pendente).
- [ ] **Testar no celular** `Via-Doc-Teste-C-Ajustes.apk` (raiz): os 5 ajustes + leitura real de código na
      cópia C. O aceite anterior (`Via-Doc-Teste-WhatsApp.apk`) não cobre esta rodada.
- [x] **Fase B encerrada**: leitor nativo (notas/boletos) + leitor do HTML (produto/GTIN), aprovados no
      celular. Artefato aceito: SHA-256 `75DD34A55EF74107AC331A239A1969601F9FF16E75C34CDF2E84384350FB895F`.
- [ ] Só se o usuário pedir: avaliar ML Kit bundled (com Gradle) — hoje **não é necessário**, o nativo + ZXing
      atende notas/boletos e o HTML atende o GTIN.
- [ ] Coletar o resultado da comparação A × B (Teste A × Teste B) se ainda interessar ao usuário.
- [ ] Se ele pedir, avaliar o defeito do detector nativo (o app pede formatos com nome ZXing —
      `'Code128'`, `'ITF'`, `'QR'` — e `getSupportedFormats()` devolve `code_128`/`itf`/`qr_code`, então
      o `BarcodeDetector` nativo nunca é usado). **Não** corrigido aqui: é defeito do app original, fora do escopo do teste.
- [ ] `boletos-desc-br@3.0.0` lança exceção em arrecadação malformada — a cópia B já captura e mostra toast.
- Risco (aceito): a tela de produto depende do `ZXing local` do HTML; na cópia **B** o motor é jsQR (só QR),
  então EAN-13 só lê na cópia **A**. No app real (`index.html`), a mesma lógica vale.
- Risco (aceito): o roteamento produto→HTML remete o clique por `[data-act="abrir-scanner"]`; se o botão não
  estiver na tela, o app usa o leitor nativo (com a limitação de orientação original).
- Risco: o APK depende de existir um app de galeria/fotos no aparelho para o seletor; sem ele o
  `onShowFileChooser` falha com log `nenhum app atende o seletor`.
- A pasta `%TEMP%\opencode\apk-teste` pode ser limpa pelo Windows — nada essencial está lá: o invólucro
  está em `HTML/apk-wrapper/` e o APK final na raiz do pacote.

## Restrições mantidas

- `HTML/index.html` intocado (SHA256 `1AEA36D5B56B5F86DCB8BA942DD03999B6A042FB13CB13702DCA6C13DF36AC30`).
- Nada hospedado, deployado, publicado ou conectado a serviço de terceiro; só keystore de debug.
- `documentation/approvals/` (quando existir) é imutável para o agente.
- Gates G1–G3 continuam valendo para qualquer implementação no app real, não nas cópias de teste.