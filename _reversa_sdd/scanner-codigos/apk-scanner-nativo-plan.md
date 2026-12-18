# Scanner nativo no APK — Camera2 + ZXing (fase B, rota 2)

> **For agentic workers:** execução **inline** pelo próprio agente (`executing-plans`). Subagentes são
> proibidos neste ambiente; o trabalho é sequencial.

**Goal:** no APK, o botão ESCANEAR passa a usar a câmera nativa (Camera2, frames YUV 1920×1080) e o
ZXing nativo com `TRY_HARDER`, entregando o resultado ao HTML pela ponte que ele já chama. Alvo
principal: ler o **boleto 1D**, que falha hoje no caminho WebView.

**Architecture:** `MainActivity` expõe `AndroidScanner` ao JS via `addJavascriptInterface`; `openScanner`
abre `ScannerActivity` (Camera2 + ZXing) e devolve os resultados por `ResultReceiver` →
`evaluateJavascript("window.ViaNativeScanner.onScan/onClosed/onError(...)")`.

**Spec:** `_reversa_sdd/scanner-codigos/apk-scanner-nativo-design.md`

## Global Constraints

- `HTML/index.html` e as cópias: **intocados**. Só `HTML/apk-wrapper/` muda.
- **Uma** dependência: `com.google.zxing:core:3.5.3` (Maven Central). Sem ML Kit, sem Gradle, sem AndroidX.
- `minSdk 24`, `targetSdk 35`, `--min-api 24` no d8.
- Build: `powershell -NoProfile -ExecutionPolicy Bypass -File HTML\apk-wrapper\build.ps1`.
- Assinatura só debug (v2+v3). Nada publicado.
- Verificação: CDP (WebView) + `adb`/`logcat` + auto-checagem JVM. Não há harness de testes no projeto.
- **Escolha do usuário:** verificação no emulador é **3b** — encanamento apenas (câmera abre, frames
  chegam); o decode ponta-a-ponta é o teste do usuário no Redmi 12C.

## Review Focus

1. Não quebrar a fase A (FOTO) — `onShowFileChooser`/`onActivityResult` continuam iguais.
2. `addJavascriptInterface` **antes** de `loadUrl`, senão `window.AndroidScanner` não existe quando o
   `index.html` o procura.
3. Resultados nativos sempre em main thread (`ResultReceiver` com `Handler(mainLooper)`).
4. Sem permissão de câmera → `onError` (nunca crash).
5. Recurso de câmera liberado em `onPause`/`onDestroy` (sem vazar `CameraDevice`/`ImageReader`).
6. YUV com `rowStride > width` não pode embaralhar a imagem (copiar linha a linha).

---

### Task 1: Dependência

**Files:** Create `HTML/apk-wrapper/libs/zxing-core-3.5.3.jar`

- [x] **Step 1** Baixar de `https://repo1.maven.org/maven2/com/google/zxing/core/3.5.3/core-3.5.3.jar`
      para `HTML/apk-wrapper/libs/`. Conferir tamanho (607 650 bytes) e o SHA-1 publicado
      (`.../core-3.5.3.jar.sha1`). Registrar o SHA-256 em `libs/zxing-core-3.5.3.jar.sha256`.
- [x] **Step 2** Conferir que o jar tem `com/google/zxing/MultiFormatReader.class` e `PlanarYUVLuminanceSource.class`.

### Task 2: `ScannerActivity` (Camera2 + ZXing)

**Files:** Create `HTML/apk-wrapper/java/br/com/viadocumentos/teste/ScannerActivity.java`

**Interfaces (produzidas):**
- Extras: `title`, `description`, `formats` (`String[]`), `allowMultiple` (`boolean`), `receiver`
  (`ResultReceiver`).
- Códigos do receiver: `R_SCAN=1` (`value`,`format`,`multiple`), `R_CLOSED=2`, `R_ERROR=3` (`message`).

- [x] **Step 1** UI programática: `FrameLayout` → `TextureView` (match_parent) + `TextView` de dica +
      `Button` "Fechar" (canto superior). `finish()` no botão/voltar.
- [x] **Step 2** Camera2: `openCamera` na traseira; escolher 1920×1080 (fallback 1280×720) em
      `YUV_420_888`; sessão com preview (`SurfaceTexture`) + `ImageReader`. `AF_MODE_CONTINUOUS_PICTURE`
      e `AF_TRIGGER` a cada ~1,5 s.
- [x] **Step 3** Decodificação: em `OnImageAvailable`, `acquireLatestImage`; copiar o plano Y respeitando
      `rowStride`; `PlanarYUVLuminanceSource` → `HybridBinarizer` → `BinaryBitmap` →
      `MultiFormatReader` com `TRY_HARDER` (+ `POSSIBLE_FORMATS` se a lista não for vazia). Descartar
      frame se já estiver ocupado; decodificar em background. **Não** rotacionar manualmente (ZXing trata
      1D girado com `tryHarder` e 2D por orientação própria).
- [x] **Step 4** Mapa de formatos: normaliza (minúsculas, remove `_`/`-`) aceitando as duas convenções
      (`code_128`↔`Code128`, `qr_code`↔`QRCode`, `ean_13`/`ean_8`/`upc_a`/`upc_e`/`code_93`/`code_39`/
      `itf`/`data_matrix`/`pdf417`/`aztec`/`codabar`). Vazio → todos.
- [x] **Step 5** Entrega: `R_SCAN` por leitura (single: envia e fecha; multi: envia e continua,
      deduplicando por valor com cooldown ~1,2 s). Fechar sem leitura → `R_CLOSED`; falha de câmera →
      `R_ERROR`. Guarda `emitted` para não mandar `R_CLOSED` depois de `R_SCAN`/`R_ERROR`.
- [x] **Step 6** Ciclo de vida: abrir câmera em `onResume`/surface pronta, fechar em `onPause`
      (`closeCamera`: sessão, device, reader) e reabrir em `onResume`. Log `ViaTeste` no 1º frame
      (`frame <w>x<h>`) — só uma vez, para não poluir.

### Task 3: Ponte na `MainActivity`

**Files:** Modify `HTML/apk-wrapper/java/br/com/viadocumentos/teste/MainActivity.java`

- [x] **Step 1** `web.addJavascriptInterface(bridge, "AndroidScanner")` **antes** de `loadUrl`.
- [x] **Step 2** `ScannerBridge.openScanner(String json)` (`@JavascriptInterface`) → `runOnUiThread` →
      parse (`title`,`description`,`formats`,`allowMultiple`); sem permissão de câmera → `onError`.
- [x] **Step 3** `Intent` para `ScannerActivity` + `ResultReceiver` (Handler do main looper) →
      `startActivityForResult(REQ_SCAN)`. `onReceiveResult` chama `evaluateJavascript` com
      `window.ViaNativeScanner.onScan/onClosed/onError`, strings por `JSONObject.quote`.
- [x] **Step 4** `onActivityResult` de `REQ_SCAN`: apenas log (a entrega é pelo receiver) — não mexe em
      `REQ_FILE` (fase A).

### Task 4: Manifesto + build

**Files:** Modify `HTML/apk-wrapper/AndroidManifest.xml`, `HTML/apk-wrapper/build.ps1`

- [x] **Step 1** `<activity android:name=".ScannerActivity" android:exported="false"
      android:screenOrientation="portrait"
      android:theme="@android:style/Theme.Material.NoActionBar.Fullscreen" />`.
- [x] **Step 2** `build.ps1`: `$libs = "$root\libs\zxing-core-3.5.3.jar"`; `javac -classpath "$jar;$libs"`;
      `d8 ... "$out\classes.jar" $libs`.

### Task 5: Verificação

- [x] **Step 1 — Decodificador (JVM, determinístico).** `HTML/apk-wrapper/testes-jvm/DecodificadorCheck.java`
      com o **mesmo jar e hints**: `ImageIO.read` do fixture → `RGBLuminanceSource` → `HybridBinarizer` →
      `MultiFormatReader`. Esperado: `code128_44.png` → `35241112345678000199550010000001231123456781`,
      `ean13b.png` → EAN-13, `qr_*.png` → valor. Rodar com `java -cp "$libs;$tmp" DecodificadorCheck`.
- [x] **Step 2 — Ponte/ciclo de vida (emulador, 3b).** Instalar; via CDP chamar
      `AndroidScanner.openScanner('{"formats":["itf","code_128"],"allowMultiple":false}')`. Esperado:
      `topResumedActivity=...ScannerActivity`; log `ViaTeste: scanner nativo aberto` e `frame 1920x1080`
      (ou a resolução escolhida). `adb shell input keyevent BACK` → log `scanner encerrado`, sem crash.
- [x] **Step 3 — Erro sem permissão.** `pm revoke ... CAMERA` → abrir scanner → log
      `scanner sem permissao de camera`; JS recebe `onError` (toast). Sem crash. Re-conceder depois.
- [x] **Step 4 — Fase A não regrediu.** FOTO continua abrindo a câmera e gravando em `cache/fotos`.
- [x] **Step 5 — Modo múltiplo.** `allowMultiple:true` mantém a Activity aberta após a (possível)
      leitura; fechar entrega `onClosed`.

### Task 6: APK de entrega + documentação

**Files:** Modify `Via-Doc-Teste.apk`, `HTML/LEIA-ME-TESTES.md`, `RETOMAR.md`

- [x] **Step 1** Rebuild → copiar `build\via-doc-teste.apk` para `Via-Doc-Teste.apk`; registrar tamanho,
      SHA-256, `zipalign -c -p 4` e `apksigner verify`.
- [x] **Step 2** Conferir que assets seguem byte-idênticos e `index.html` original intacto
      (`1AEA36D5B56B5F86DCB8BA942DD03999B6A042FB13CB13702DCA6C13DF36AC30`).
- [x] **Step 3** Documentar: ESCANEAR agora é nativo; o que foi medido; o que fica para o teste no
      celular (boleto 1D, múltiplo). Registrar riscos e o caminho da Rota 1 (ML Kit) se o boleto falhar.

## Execução (29/11/2026)

| Evidência | Resultado |
|---|---|
| `DecodificadorCheck` (JVM, mesmo jar/hints) | 6/7 fixtures OK: `code128_44`→44 díg, `ean13b`→EAN_13, 3 QR, `code128`→123456789012; `ean13.png` falha (barras de ~1 px — fixture ruim) |
| Ponte `AndroidScanner` no WebView | `{"ponte":true}` e `ScannerActivity` no topo (`topResumedActivity`) |
| Câmera nativa | log `scanner nativo ativo; frame 1280x720` |
| Retorno ao JS | BACK → `scanner encerrado` + `__log=[["onClosed"]]` |
| Erro sem permissão | `ViaNativeScanner.onError("Permita o acesso à câmera…")` (1 chamada) e scanner não abre |
| Múltiplo | `multiplo=sim`, Activity permanece aberta, BACK entrega `onClosed` |
| Fase A (regressão) | FOTO abre `com.android.camera2`, `camera aberta; destino=content://...fotos/...`, pasta vazia após cancelar |
| APK | 861756 bytes, SHA-256 `50A6BB4C6FDD67A654417760A1750868FD7B5F04356A2D95353AB921E10F7C7D`, `zipalign` 0, debug v2+v3 |
| Assets | `teste-a.html`, `teste-b.html`, `index.html` byte-idênticos; original `1AEA36D5…AC30` |

Pendente: decode real no Redmi 12C (boleto 1D e múltiplo) — o emulador não tem código na cena virtual.

## Segunda rodada — GTIN (relato do teste no Redmi 12C)

Resultado do celular: notas e boletos 1D/offline ótimos; **GTIN não leu** (nem barras, nem QR).

Causas medidas (`testes-jvm/EscalaCheck.java`, frame 1920x1080):

- QR: a tela de produto não pede `qr_code` → nunca era tentado. Corrigido no nativo: a lista de formatos
  ganha `QR_CODE` (as demais telas já pediam QR).
- EAN-13: decodifica a partir de ~200 px de largura e **falha com desfoque leve**. Corrigido com zoom
  central de 1,5x (`SCALER_CROP_REGION` = 2/3 do sensor).

Verificado no emulador: `formatos=[EAN_13, EAN_8, UPC_A, UPC_E, CODE_128, CODE_39, ITF, QR_CODE]` e
`scanner nativo ativo; frame 1280x720 recorte=853x640`.
APK entregue: 861756 bytes, SHA-256 `E67E6F1DA4692F8DAA2C53ADF8EF35FFB8E7D2C268C7A51DECD9258BAFBC0058`.

## Terceira rodada — orientação do frame (causa real do EAN-13)

Com fotos do celular: notas/boletos perfeitos, GTIN não lê, e apareceu a tela `jsQR` em uma das tentativas.

- Causa: prévia/frame chegavam deitados 90° (`TextureView` sem transformação). Boleto/DANFE funcionavam
  porque o usuário posicionava o código com as barras verticais no buffer; o EAN-13 horizontal virava
  barras horizontais, orientação que o leitor 1D do ZXing não varre.
- `testes-jvm/RotacaoCheck.java`: frame deitado → `FALHOU`; após `girar90` → `OK EAN_13 7891000315507`.
- Correção: giro pela `SENSOR_ORIENTATION` no decode (com o frame cru como 2ª tentativa) e
  `TextureView.setTransform` para a prévia ficar em pé.
- Emulador: `frame 1280x720 rotacao=90 recorte=853x640`, prévia em pé, e Teste A **e** Teste B abrem a
  `ScannerActivity` (a `ponte` existe nas duas; a tela jsQR só aparece fora do APK).
- APK: 861756 bytes, SHA-256 `0DC6795C4F9D1B5B976257DA8CB617989D1313EAF1E90DD49171FE704704BE16`.

## Quarta rodada — decisão final: nativo para notas/boletos, HTML para GTIN

O giro de prévia + zoom foi **rejeitado**: DANFE/boleto são lidos com o celular na horizontal (código longo)
e a rotação desconfigurou os módulos. Revertido.

- `allowMultiple=true` (só a tela de produto/GTIN) → o nativo esconde a ponte, repete o clique de
  `[data-act="abrir-scanner"]` e restaura a ponte: o HTML abre o leitor do WebView (`ZXing local`), como na
  versão de 587 KB. Método `openScannerNativo` só como fallback se o botão não estiver na tela.
- Demais telas → leitor nativo igual à penúltima versão (QR na lista, zoom central, sem giro).
- Emulador: produto → `MainActivity` + drawer `ZXing local` (vídeo 720x1280 ready=4); DANFE →
  `ScannerActivity` + `recorte=853x640`.
- APK: 861756 bytes, SHA-256 `75DD34A55EF74107AC331A239A1969601F9FF16E75C34CDF2E84384350FB895F`.

## Encerrado — aprovado no celular (29/11/2026)

Usuário testou no Redmi 12C e aprovou **[FOTO]** e **[ESCANEAR]** de **Notas**, **Boletos** e **Coletas**.
Artefato aceito: `Via-Doc-Teste.apk`, SHA-256 `75DD34A55EF74107AC331A239A1969601F9FF16E75C34CDF2E84384350FB895F`.
Não rebuildar sem necessidade: qualquer mudança invalida este aceite.
