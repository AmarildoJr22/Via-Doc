# Scanner nativo no APK — Camera2 + ZXing (fase B, rota 2)

- **Status:** aprovado (2026-11-29); verificação no emulador = 3b (encanamento apenas · decode real no Redmi)
- **Data:** 2026-11-29
- **Escopo:** invólucro do APK (`HTML/apk-wrapper/`). **Não altera** `HTML/index.html` nem as cópias.
- **Rota escolhida:** 2 (nativa, sem ML Kit, sem Gradle) — aprovada pelo usuário.
- **Dependência nova:** exatamente **um** jar, `com.google.zxing:core:3.5.3` (607 650 bytes), baixado de
  `https://repo1.maven.org/maven2/com/google/zxing/core/3.5.3/core-3.5.3.jar`. Fonte é o Maven Central
  (repositório oficial do grupo ZXing). SHA-256 conferido e registrado no build.

## Problema que esta fase ataca

O `ESCANEAR` (câmera ao vivo) hoje roda no WebView: `getUserMedia` + ZXing-WASM/jsQR. Ele lê DANFE e
GTIN, mas **não lê o boleto 1D**. A hipótese principal é **resolução**: o frame que chega ao
`<video>`/canvas é limitado (~640×480 na prática), insuficiente para um ITF/Code128 de boleto, que é
longo e denso. A leitura por FOTO já prova que o ZXing acerta o código quando recebe a imagem em
resolução cheia.

## Solução

Mover a leitura ao vivo para o nativo, com a **mesma biblioteca** (ZXing) mas recebendo frames em
**resolução alta (1920×1080 YUV)** direto do sensor, e com `TRY_HARDER` + autofoco contínuo. Nada de
ML Kit (as ~30 dependências transitivas e o build Gradle ficaram fora). O HTML não muda: ele já chama a
ponte nativa quando ela existe.

## Contrato da ponte (já implementado no `index.html`; não muda)

| Direção | Símbolo | Forma |
|---|---|---|
| JS → nativo | `window.AndroidScanner.openScanner(json)` | `{title, description, formats:string[], allowMultiple:boolean}` |
| nativo → JS | `window.ViaNativeScanner.onScan(value, format, multiple)` | string, string, boolean |
| nativo → JS | `window.ViaNativeScanner.onClosed()` | — |
| nativo → JS | `window.ViaNativeScanner.onError(message)` | string |

`index.html` só usa a ponte se `window.AndroidScanner.openScanner` existir (linha 2336). Hoje não
existe → cai no caminho WebView. Ao registrar a ponte, o caminho nativo passa a ser o único no APK.

## Formatos: aceitar as duas convenções

Os chamadores do app passam nomes em duas convenções (medido no `index.html`):

- `code_128`, `code_93`, `code_39`, `itf`, `qr_code`, `data_matrix`, `ean_13`, `ean_8`, `upc_a`, `upc_e`
  (linhas 3476, 3501, 3923 — estilo `BarcodeDetector`);
- `Code128`, `ITF`, `QRCode`, `DataMatrix` (linhas 3490, 3541, 3938 — estilo ZXing).

O parser normaliza (minúsculas, remove `_`/`-`) e mapeia 1:1 para `BarcodeFormat`. Lista vazia ou só
nomes desconhecidos → **todos os formatos** (comportamento do `MultiFormatReader` sem `POSSIBLE_FORMATS`).
Isto de quebra resolve, do lado nativo, o defeito de nomes que faz o `BarcodeDetector` nunca ser usado.

## Arquivos

**Novos**

- `java/.../ScannerActivity.java` — UI programática (sem XML de layout): `FrameLayout` com
  `TextureView` (preview), botão Fechar e texto de dica. Pipeline Camera2 + decodificação ZXing.
- `libs/zxing-core-3.5.3.jar` — a dependência.

**Modificados**

- `java/.../MainActivity.java`
  - `web.addJavascriptInterface(new ScannerBridge(), "AndroidScanner")` **antes** de `loadUrl`.
  - `ScannerBridge.openScanner(json)` (`@JavascriptInterface`) → valida permissão de câmera, monta o
    `Intent` de `ScannerActivity` com título/descrição/formatos/múltiplo + um `ResultReceiver`, e
    `startActivityForResult`.
  - `ResultReceiver` (no `Handler` do main looper) → `web.evaluateJavascript(...)` com
    `window.ViaNativeScanner.onScan/onClosed/onError`. Strings escapadas por `JSONObject.quote`.
  - Câmera negada / sem app → `onError`, sem exceção.
- `AndroidManifest.xml` — `<activity android:name=".ScannerActivity" android:exported="false"
  android:screenOrientation="portrait" android:theme="@android:style/Theme.Material.NoActionBar.Fullscreen" />`.
- `build.ps1` — o jar entra em `javac -classpath` e como segunda entrada do `d8`
  (`d8 ... classes.jar libs\zxing-core-3.5.3.jar`). Nenhum outro passo muda.

## Pipeline Camera2 (o núcleo)

1. `CameraManager.openCamera(traseira)`; escolhe tamanho de `ImageReader` **YUV_420_888** com preferência
   1920×1080 → 1280×720.
2. Sessão com 2 alvos: `SurfaceTexture` do preview + `ImageReader`.
3. `CaptureRequest` TEMPLATE_PREVIEW, `CONTROL_AF_MODE_CONTINUOUS_PICTURE`; `AF_TRIGGER` a cada ~1,5 s
   para re-focar documentos de perto.
4. `OnImageAvailable` → `acquireLatestImage()` → plano Y → rotaciona pelo `sensorOrientation` →
   `PlanarYUVLuminanceSource` → `HybridBinarizer` → `BinaryBitmap` → `MultiFormatReader` com
   `TRY_HARDER` e `POSSIBLE_FORMATS` (se houver lista). Decodifica numa thread de fundo; descarta frames
   enquanto ocupada.
5. Sucesso: bipe + callback. **Único:** fecha a Activity. **Múltiplo:** mantém aberta, deduplica por
   valor (cooldown ~1,2 s) e reporta cada leitura nova.
6. Fechar/voltar sem leitura → `onClosed`. Falha ao abrir a câmera → `onError`.

## Não-objetivos

- Não altera `HTML/index.html` nem as cópias de teste.
- Não troca o ZXing-WASM usado pela FOTO (fase A está testada e funciona).
- Não corrige o defeito de nomes do `BarcodeDetector` no app original além do que a normalização
  nativa já cobre.
- Sem ML Kit, sem Gradle, sem demais dependências.

## Verificação

**1. Ponte + ciclo de vida (emulador).** Com CDP: chamar `abrirScannerGenerico` (ou `AndroidScanner.
openScanner` direto) → `ScannerActivity` abre (preview); fechar → JS recebe `onClosed`. Logcat
`ViaTeste: scanner nativo aberto; formatos=...`.

**2. Decodificador (JVM, determinístico).** Auto-checagem executada com o **mesmo jar e as mesmas
configurações** do Android, lendo os fixtures reais por `RGBLuminanceSource` (core, sem AWT):
`code128_44.png` → 44 dígitos `35241112345678000199550010000001231123456781`; `ean13b.png` → EAN-13;
`qr_*.png` → valor. Prova que o jar e os `hints` escolhidos decodificam de verdade.

**3. Leitura ao vivo no emulador — limitação honesta.** A cena virtual do emulador não contém código de
barras, então **não** é possível provar o decode ponta-a-ponta lá sem trocar a imagem da cena. Proponho
(as duas opções dependem do seu OK):
- **(3a) ponta-a-ponta no emulador** trocando `emulator/resources/poster.png` por um fixture de código
  (com backup e restauração no fim) — é mexer em arquivo do SDK, por isso peço autorização;
- **(3b) aceitar** que a prova do decode é a (2) + o seu teste no celular, e no emulador validar só o
  encanamento (câmera abre, frames chegam: log `frame 1920x1080`).

**4. Seu teste (Redmi 12C)** é a prova final, sobretudo do boleto 1D e do modo múltiplo (produtos).

## Riscos

- **Camera2 fraco em aparelho barato:** o Redmi 12C pode expor nível LEGACY/LIMITED. O pipeline usa só
  API básica (preview + YUV + AF contínuo), então deve funcionar; se o `openCamera` falhar, cai em
  `onError` (toast) e **não** há fallback automático para o caminho WebView — porque voltar para o JS
  exigiria mexer no `index.html`, que é proibido. Risco aceito e registrado; se acontecer, a correção é
  outro caminho (remover a ponte de novo).
- **Desempenho:** decodificar 1080p a cada frame satura CPU. Mitigado com `acquireLatestImage`, thread
  única e descarte de frames enquanto ocupada; se ficar lento, reduzir para 1280×720.
- **Rotação/stride do YUV:** o Y plane tem `rowStride` que pode diferir da largura; é trattado
  explicitamente (copiar linha a linha). Erro aqui só apareceria no aparelho — por isso a auto-checagem
  da imagem não substitui o teste real.
- **`addJavascriptInterface`** expõe uma única função ao JS da página local (não a arquivos arbitrários).
  A página roda de `127.0.0.1` a partir dos assets; risco baixo, mas registrado.
- **Boleto ainda pode não ler** se o problema não for resolução (ex.: detecção de região). Aí a Rota 1
  (ML Kit/Barhopper) passa a ser a resposta, agora com motivo medido.
