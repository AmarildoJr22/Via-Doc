# FOTO no APK — câmera + pasta temporária privada (fase A)

> **For agentic workers:** REQUIRED SUB-SKILL: use `executing-plans` (implementação inline). Subagentes
> são proibidos neste ambiente; o trabalho é sequencial e feito pelo próprio agente.

**Goal:** tocar em FOTO dentro do APK abre o app de câmera, grava a foto numa pasta temporária privada do
app (fora da galeria) em resolução cheia, e o WebView decodifica essa foto com o ZXing empacotado.

**Architecture:** o HTML já pede a câmera (`<input type="file" accept="image/*" capture="environment">`),
mas o WebView ignora `capture` e delega a escolha ao `onShowFileChooser` do app. O invólucro passa a
respeitar `isCaptureEnabled()`, grava em `cache/fotos/` via um `ContentProvider` próprio (substituto do
`FileProvider` do AndroidX, que não temos sem Gradle) e devolve o URI ao WebView.

**Tech Stack:** Java 17, WebView, `ACTION_IMAGE_CAPTURE` + `EXTRA_OUTPUT`, ContentProvider mínimo,
build manual por `aapt2`/`javac`/`d8`/`zipalign`/`apksigner` (sem Gradle).

**Spec:** `_reversa_sdd/scanner-codigos/apk-foto-camera-design.md`

> **Status: executado em 2026-11-29.** Tarefas 1, 2 e 4 concluídas e verificadas no emulador; Task 3
> verificada nos passos 1 e 3 (passo 2 — "nada disponível" — não reproduzível: o emulador sempre acha um
> picker alternativo). Desvios: `android:debuggable="true"` no manifesto do APK de teste (necessário para
> `run-as` inspecionar `cache/fotos`). Evidências em `../../RETOMAR.md`.

## Global Constraints

- `HTML/index.html` e as cópias de teste: **intocados**. Só `HTML/apk-wrapper/` muda.
- Sem dependências novas (sem Gradle, sem AndroidX, sem ML Kit nesta fase).
- `minSdkVersion 24`, `targetSdkVersion 35`, `--min-api 24` no `d8`.
- Nenhuma foto em `MediaStore`/galeria no caminho normal.
- Build: `powershell -NoProfile -ExecutionPolicy Bypass -File HTML\apk-wrapper\build.ps1`.
- Assinatura: apenas `debug.keystore` (`apksigner`, v2+v3). Nada publicado.
- Verificação é por comando (emulador + `adb` + `logcat`): o projeto não tem harness de testes.

## Review Focus

1. Duas capturas seguidas: a limpeza não pode apagar o arquivo que a página ainda está lendo.
2. App de câmera que ignora `EXTRA_OUTPUT` devolve miniatura → o HTML precisa mostrar "Não foi possível ler" (nunca travar).
3. Cancelar a câmera não pode deixar arquivo órfão no cache.
4. Aparelho sem app de câmera: FOTO cai na galeria e continua funcionando.
5. Foto com rotação EXIF: a leitura não pode falhar por orientação.

---

### Task 1: Captura pela câmera em `cache/fotos/`

**Files:**
- Create: `HTML/apk-wrapper/java/br/com/viadocumentos/teste/FotoProvider.java`
- Modify: `HTML/apk-wrapper/java/br/com/viadocumentos/teste/MainActivity.java` (`onShowFileChooser`, novo `intentCamera()`, `onActivityResult`)
- Modify: `HTML/apk-wrapper/AndroidManifest.xml`

**Interfaces:**
- Produces: autoridade `br.com.viadocumentos.teste.fotos`; arquivos em `cache/fotos/foto-<epochMs>.jpg`;
  `FotoProvider` responde `openFile(uri, "r"|"w"|"rw")` para esse diretório e `getType` → `image/jpeg`.
- Consumes: `AssetServer`/`MainActivity` existentes (nada muda neles).

- [ ] **Step 1: Criar `FotoProvider`**

```java
public class FotoProvider extends ContentProvider {
    public static final String AUTHORITY = "br.com.viadocumentos.teste.fotos";
    static Uri uriPara(String nome) { return Uri.parse("content://" + AUTHORITY + "/" + nome); }
    // openFile: pasta = new File(getContext().getCacheDir(), "fotos") (mkdirs),
    //           arquivo = new File(pasta, uri.getLastPathSegment()),
    //           aceita "r", "w", "w r" -> ParcelFileDescriptor.open(arquivo, modo)
    // getType -> "image/jpeg"; onCreate -> true; os demais métodos lançam UnsupportedOperationException.
}
```

- [ ] **Step 2: Registrar no manifesto**

```xml
<queries>
    <intent><action android:name="android.media.action.IMAGE_CAPTURE" /></intent>
</queries>
...
<provider
    android:name=".FotoProvider"
    android:authorities="br.com.viadocumentos.teste.fotos"
    android:exported="false"
    android:grantUriPermissions="true" />
```

- [ ] **Step 3: Ligar a câmera em `onShowFileChooser`**

`if (params.isCaptureEnabled()) intent = intentCamera(); if (intent == null) intent = intentArquivo(params);`
`intentCamera()`: cria `cache/fotos/foto-<System.currentTimeMillis()>.jpg`, monta
`ACTION_IMAGE_CAPTURE` com `EXTRA_OUTPUT = FotoProvider.uriPara(nome)` e os flags
`FLAG_GRANT_READ_URI_PERMISSION | FLAG_GRANT_WRITE_URI_PERMISSION`; `startActivityForResult` dentro de
`try/catch (ActivityNotFoundException|SecurityException)` → log `ViaTeste: camera indisponivel` e retorna
`null` para cair na galeria. Guarda o URI no campo `cameraUri`.

- [ ] **Step 4: Devolver o URI em `onActivityResult`**

`RESULT_OK` → `out = { cameraUri != null ? cameraUri : data.getData() }`; senão `out = null` (limpeza fica
na Task 2). Log `ViaTeste: captura -> <uri>`.

- [ ] **Step 5: Build + instalar + verificar**

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File HTML\apk-wrapper\build.ps1
& $adb install -r HTML\apk-wrapper\build\via-doc-teste.apk
```
Esperado: `APK: ...\build\via-doc-teste.apk` e `Success`.

- [ ] **Step 6: Verificar no emulador que FOTO abre a câmera e grava em cache privado**

Abrir Teste A → Notas e Boletos → FOTO → tocar no input. Esperado no logcat:
`ViaTeste: camera aberta` (não `seletor de arquivo pedido` com picker de fotos).
Depois de tirar a foto:

```powershell
& $adb shell run-as br.com.viadocumentos.teste ls -l cache/fotos
& $adb shell content query --uri content://media/external/images/media --projection _display_name
```
Esperado: 1 arquivo `foto-*.jpg` com dezenas de KB ou mais; **nenhuma** linha nova de mídia.
No WebView: preview da foto aparece e o status é `✓ Lido` ou "Não foi possível ler" (cena virtual do
emulador não tem código — não travar é o critério aqui).

- [ ] **Step 7: Commit** — não há git neste projeto; registrar no `RETOMAR.md` o que mudou (Task 4).

---

### Task 2: Limpeza automática

**Files:**
- Modify: `HTML/apk-wrapper/java/br/com/viadocumentos/teste/MainActivity.java`

**Interfaces:**
- Produces: `void limparFotos()` — apaga todos os arquivos de `cache/fotos/`; chamado em `onCreate` e no
  início de `intentCamera()`; e `cameraUri` apagado quando a captura é cancelada.

- [ ] **Step 1: Implementar limpeza**

`limparFotos()`: itera `new File(getCacheDir(), "fotos").listFiles()` e apaga cada arquivo (ignora
falhas). Chamar em `onCreate` depois de criar a WebView e no começo de `intentCamera()` **após** guardar o
nome do arquivo novo.

- [ ] **Step 2: Cancelamento não deixa órfão**

Em `onActivityResult`, se `RESULT_OK` não veio: apaga `cameraUri` (via `ContentResolver.delete` ou
`File.delete` pelo provider) e zera o campo.

- [ ] **Step 3: Verificar**

Duas capturas seguidas → `ls cache/fotos` mostra **1** arquivo. `am force-stop` + reabrir o app →
`ls cache/fotos` vazio. Cancelar a câmera (botão voltar) → pasta vazia e o WebView sem preview.

---

### Task 3: Fallbacks que não quebram o fluxo

**Files:**
- Modify: `HTML/apk-wrapper/java/br/com/viadocumentos/teste/MainActivity.java`

- [ ] **Step 1: Câmera indisponível → galeria**

Desinstalar/desabilitar o app de câmera (`adb shell pm disable-user com.android.camera2`) e tocar em FOTO.
Esperado: `ViaTeste: camera indisponivel` e o seletor de arquivos abre; escolher uma imagem da galeria
continua preenchendo os dígitos (fluxo já validado antes).

- [ ] **Step 2: Nada disponível → `null`**

Sem câmera e sem galeria, `onReceiveValue(null)` e o HTML mostra "Não foi possível ler. Digite abaixo."
sem exceção no console.

- [ ] **Step 3: Rotação**

Foto tirada em retrato no emulador: conferir que o preview aparece na orientação correta (o decoder do
Chromium respeita EXIF). Se aparecer girada, registrar a limitação no `RETOMAR.md` e seguir — corrigir
exigiria pós-processamento no app.

---

### Task 4: APK de entrega + documentação

**Files:**
- Modify: `Via-Doc-Teste.apk` (raiz), `HTML/LEIA-ME-TESTES.md`, `RETOMAR.md`

- [ ] **Step 1: Gerar o APK final**

`powershell -NoProfile -ExecutionPolicy Bypass -File HTML\apk-wrapper\build.ps1` → copiar
`HTML\apk-wrapper\build\via-doc-teste.apk` para `Via-Doc-Teste.apk`.

- [ ] **Step 2: Revalidar o caminho de leitura com imagem real**

Injetar `HTML\apk-wrapper\imagens-teste\code128_44.png` no input via CDP (`cdp.js` +
`passos-abrir-foto.json`) → esperado `✓ Lido: 44 dígitos` com
`35241112345678000199550010000001231123456781`. Garante que a decodificação não regrediu.

- [ ] **Step 3: Conferir artefato**

```powershell
(Get-FileHash Via-Doc-Teste.apk -Algorithm SHA256).Hash
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\zipalign.exe" -c 4 Via-Doc-Teste.apk
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\apksigner.bat" verify --print-certs Via-Doc-Teste.apk
```
Esperado: `Verification successful`, assinatura debug, e assets do APK byte-idênticos às cópias.

- [ ] **Step 4: Atualizar documentos**

`HTML/LEIA-ME-TESTES.md`: FOTO abre a câmera; fotos ficam em `cache/fotos` (privado) e são apagadas.
`RETOMAR.md`: novo hash, o que mudou, e a fase B (ML Kit) como próxima pendência.