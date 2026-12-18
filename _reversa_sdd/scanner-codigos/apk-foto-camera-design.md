# FOTO no APK — abrir a câmera e tirar a foto (fase A)

- **Status:** aguardando aprovação
- **Data:** 2026-11-29
- **Escopo:** invólucro do APK (`HTML/apk-wrapper/`). Não altera HTML, não altera motor de leitura.

## Intenção

No navegador, `<input type="file" accept="image/*" capture="environment">` abre a **câmera** e devolve a
foto (é assim no `Coleta_Produtos_Offline_Superlog.html`). Dentro do WebView o atributo `capture` é
**ignorado**: quem decide o que abrir é o `onShowFileChooser` do app nativo. O invólucro atual abre
sempre a galeria, então o [FOTO] não cumpre o que promete.

Objetivo: tocar em FOTO → abrir o app de câmera → foto em resolução cheia → WebView recebe o arquivo →
o ZXing empacotado no APK decodifica. Sem rede, sem dependência nova.

**Privacidade:** são fotos de documentos. Elas **não vão para a galeria**: ficam na pasta de cache
privada do app (`/data/data/br.com.viadocumentos.teste/cache/fotos/`), fora do alcance de outros apps
e do indexador de mídia, e são apagadas sozinhas.

## O que muda (3 arquivos)

`java/br/com/viadocumentos/teste/FotoProvider.java` (novo, ~40 linhas)

ContentProvider mínimo, read/write, que serve arquivos de `cache/fotos/` por
`content://br.com.viadocumentos.teste.fotos/<nome>`. Substitui o `FileProvider` do AndroidX, que não
temos (build manual, sem Gradle) — evita adicionar dependência.

`java/br/com/viadocumentos/teste/MainActivity.java`

1. `onShowFileChooser`: se `params.isCaptureEnabled()` → tentar a câmera; senão (ou se a câmera não
   abrir) → galeria, como hoje.
2. Câmera: `ACTION_IMAGE_CAPTURE` com `EXTRA_OUTPUT` = URI do `FotoProvider` em
   `cache/fotos/foto-<timestamp>.jpg`. **Sem `EXTRA_OUTPUT` o Android devolve uma miniatura** — pequena
   demais para ler código. O URI vai com `FLAG_GRANT_READ_URI_PERMISSION` e
   `FLAG_GRANT_WRITE_URI_PERMISSION` para o app de câmera poder gravar.
3. `onActivityResult`: devolve o URI (câmera ou galeria); o WebView lê pelo próprio ContentResolver.
4. Limpeza: ao abrir cada nova captura, apaga as fotos anteriores da pasta; ao iniciar o app, esvazia a
   pasta. Nada fica guardado entre usos.
5. Qualquer falha (sem app de câmera, câmera indisponível) cai na galeria; se nada abrir, devolve `null`
   e o HTML já mostra "Não foi possível ler. Digite abaixo."

`AndroidManifest.xml`

- `<queries>` com `android.media.action.IMAGE_CAPTURE` (exigência do Android 11+ para resolver a câmera).
- `<provider android:name=".FotoProvider" android:authorities="br.com.viadocumentos.teste.fotos"
  android:exported="false" android:grantUriPermissions="true" />`

Sem permissão nova: o app escreve só no próprio cache.

A câmera **ao vivo** (ESCANEAR) continua como está nesta fase: `getUserMedia` + ZXing/jsQR no WebView.

## Não-objetivos (fase A)

- Não corrige a leitura ao vivo do boleto 1D (isso é a fase B).
- Não mexe em `HTML/index.html` nem nas cópias de teste.
- Não mexe no bug do detector nativo (nomes de formato ZXing × `code_128`).

## Verificação

Emulador (o que é possível provar lá):
- FOTO abre o **app de câmera** (não o seletor de fotos) — log `ViaTeste: camera aberta`.
- A foto salva tem dimensão real de sensor, não miniatura; o WebView recebe o URI e mostra o preview.
- **Privacidade**: a foto existe em
  `adb shell run-as br.com.viadocumentos.teste ls cache/fotos` e **não** aparece em
  `content query --uri content://media/external/images/media` (galeria/indexador).
- Nova captura → pasta volta a ter 1 arquivo; reabrir o app → pasta vazia.
- No emulador a cena virtual não tem código, então o status será "Não foi possível ler" — a
  decodificação do arquivo já foi provada antes com imagem real (`code128_44.png` → 44 dígitos).

Celular (você): tirar foto de uma nota/boleto/GTIN e ver se preenche.
Rebuild: `HTML\apk-wrapper\build.ps1` → `adb install -r` → `adb logcat | Select-String ViaTeste`.

## Riscos

- App de câmera que ignora `EXTRA_OUTPUT` (raro) devolveria imagem pequena → cai como "não foi possível ler".
- Alguns apps de câmera só funcionam com URI de `MediaStore`; nosso provider é compatível com o contrato
  padrão (URI gravável + grant), mas se algum aparelho recusar, cai na galeria.
- Limpeza é por evento (nova captura / abertura do app), não imediata após a leitura: a foto mais recente
  fica no cache até o próximo uso. Fica em pasta privada e o Android também pode limpar `cache/` sob pressão.
- Foto girada: o decoder do Chromium respeita EXIF; se algum aparelho não respeitar, a foto é lida na
  orientação errada e falha.
- O seletor de galeria é mantido como fallback — em aparelho sem app de câmera, FOTO abre a galeria.

---

# Fase B — leitor nativo

Detalhada em `apk-scanner-nativo-design.md`. Rota 2 aprovada pelo usuário: Camera2 + ZXing nativo, uma
única dependência (`com.google.zxing:core:3.5.3`, 607 KB), sem ML Kit e sem Gradle. Reaproveita a ponte
que o `index.html` já chama (`window.AndroidScanner.openScanner` / `window.ViaNativeScanner.onScan`),
então não muda o HTML.