# Cópias de teste — leitor offline

Duas cópias de `index.html` só para comparar motores de leitura. O `index.html` original **não foi alterado**.

| Arquivo | Motor nos frames da câmera | Libs locais | Serve para |
|---|---|---|---|
| `teste-A-zxing-offline.html` | ZXing (1D + QR) | `vendor/zxing/` | testar se dá para ler boleto, DANFE e GTIN **sem** `BarcodeDetector` |
| `teste-B-jsqr-boletodesc-offline.html` | jsQR (só QR) + `boletos-desc-br` na validação | `vendor/jsqr/`, `vendor/boletos-desc-br/`, `vendor/zxing/` | testar a proposta "jsQR + Boletos-desc-br" |

Ambas têm uma etiqueta no rodapé (`TESTE A` / `TESTE B`) e o drawer do scanner mostra o motor em uso
(`Scanner ativo · ZXing local` / `Scanner ativo · jsQR (só QR)`).

## Como abrir no celular

Rode o servidor **na pasta `HTML/`** do PC (o `.wasm` só carrega por `http://` ou `https://`,
nunca por `file://`):

```
cd HTML
python -m http.server 8080
```

No celular, na mesma Wi-Fi: `http://IP-DO-PC:8080/teste-A-zxing-offline.html`

Para liberar câmera e PWA sem HTTPS, no Chrome Android:
`chrome://flags/#unsafely-treat-insecure-origin-as-secure` → adicione `http://IP-DO-PC:8080` → Relaunch.

Abrir direto por `file://` (copiar a pasta para o celular) **não serve para o Teste A**: o
`zxing_reader.wasm` é bloqueado e o app avisa "ZXing local não carregou o wasm". O Teste B
carrega por `file://`, mas jsQR só lê QR.

## Resultado esperado (medido no desktop, Chromium sem `BarcodeDetector`)

| Alvo | Teste A | Teste B |
|---|---|---|
| Boleto Code128/ITF (44 díg.) | lê | não lê (jsQR não decodifica 1D) |
| DANFE chave NF-e (Code128 44) | lê e preenche a chave | não lê |
| Produto EAN-13 | lê e preenche o código | não lê |
| QR com número de boleto | lê | lê; `boletos-desc-br` preenche linha/valor/vencimento |

Em aparelho **com** `BarcodeDetector` (Chrome/WebView Android), o detector nativo existe e suporta
`code_128`, `ean_13`, `itf`, `qr_code`, `codabar`, `pdf417` etc. Mas o scanner da chave NF-e pede os
formatos com nome do ZXing (`'Code128'`, `'ITF'`, `'QRCode'`), que não batem com a lista devolvida por
`getSupportedFormats()` (minúsculo, com `_`). Resultado: `formatosScannerDisponiveis()` não cria detector
nenhum e o motor local assume — medido no emulador Android 37, onde as duas cópias mostraram
`Scanner ativo · ZXing local` e `Scanner ativo · jsQR (só QR)`. É defeito do app original, não corrigido aqui.

## Testar num APK (sem Wi-Fi, sem rede)

`../Via-Doc-Teste.apk` — WebView com um servidor HTTP mínimo em `127.0.0.1` servindo as duas cópias e as
libs de dentro do próprio APK.

- Instalar: copiar o APK para o celular (o cabo em modo MTP já serve) e abrir o arquivo → permitir
  "instalar apps de fontes desconhecidas".
- `127.0.0.1` é contexto seguro: a câmera funciona **sem** flag do Chrome, sem HTTPS e sem estar na
  mesma rede do PC.
- Medido no emulador (Android 37, WebView Chromium): Teste A → `Scanner ativo · ZXing local`, Code128
  de 44 dígitos → chave NF-e `35241112345678000199550010000001231123456781`, EAN-13 → `7891000315507`;
  Teste B → `Scanner ativo · jsQR (só QR)`, jsQR decodifica o QR. Zero erros de console.
- Assinado com a keystore de debug (`apksigner`, esquemas v2 e v3). Não é build de release.
- **[FOTO]**: abre o **app de câmera** (é o que o `capture="environment"` faz no Chrome) e grava a foto na
  pasta privada do app, `cache/fotos/` — **não** vai para a galeria. Medido no APK: A e B leem um Code128
  de 44 dígitos a partir da imagem → `✓ Lido: 44 dígitos` com a chave preenchida (foto de 1440x1920;
  também lê com a imagem girada 90°).
- Fotos de documento não se acumulam: cada nova captura apaga as anteriores, abrir o app esvazia a pasta e
  cancelar a câmera apaga o arquivo. Sem permissão extra no manifesto.
- Sem app de câmera no aparelho, FOTO cai no seletor de fotos (fallback) e continua lendo.
- Fonte do invólucro do APK: `apk-wrapper/` (`build.ps1` regenera o APK sem Gradle). Estado completo do
  trabalho em `../RETOMAR.md`.
- Causa da versão anterior em que [FOTO] "não fazia nada": o WebView do APK não tinha
  `onShowFileChooser` implementado, então todo `<input type="file">` era ignorado. O HTML estava certo
  (funciona no Chrome); o defeito era só no invólucro do APK. Corrigido no `MainActivity`.

## ESCANEAR dentro do APK: leitor nativo (Camera2 + ZXing)

O HTML não mudou. Ele já chamava `window.AndroidScanner.openScanner(json)` quando a ponte existe e recebe
o resultado em `window.ViaNativeScanner.onScan(value, format, multiple)` — o APK agora atende essa chamada
com uma `ScannerActivity` própria: frames YUV 1920x1080 direto do sensor, ZXing com `TRY_HARDER`.

- Sem ML Kit e sem Gradle: a única dependência é `libs/zxing-core-3.5.3.jar` (607 KB, vendorizado).
- Formatos: aceita as duas convenções do HTML (`code_128`/`itf`/`qr_code` e `Code128`/`ITF`/`QRCode`);
  lista vazia = todos os formatos que o ZXing lê.
- Sem permissão de câmera: o scanner não abre e a tela mostra o toast de erro (`onError`) — não há
  fallback automático para a câmera do próprio WebView.
- **GTIN / produto usa a câmera do HTML** (a mesma do teste de 587 KB): a ponte nativa devolve o controle e o
  app abre o leitor do próprio WebView (`Scanner ativo · ZXing local`). Enquadre o código na moldura, vertical
  ou horizontal. Notas e boletos continuam no leitor nativo.
- **Orientação**: notas e boletos são lidos com o celular na **horizontal** (o código é longo) — leitor nativo,
  como na penúltima versão. Não há mais giro de prévia.
- **Use o APK**, não o HTML aberto no Chrome: fora do APK não há ponte nativa, e no Teste B a tela de produto
  cai no `jsQR`, que só lê QR.
- jsQR não serve para GTIN: ele só decodifica QR (não lê EAN-13). O caminho do produto no APK é o do Teste A
  (`ZXing local`), que lê EAN-13.
- Medido no emulador: a `ScannerActivity` abre, recebe frames, devolve `onClosed` no BACK e `onError` sem
  permissão. O emulador não tem código de barras na cena virtual, então o **decode real** (sobretudo o
  boleto 1D e o GTIN) precisa ser testado no celular.

## Resultado no celular

**Testado e aprovado pelo usuário (Redmi 12C)**: [FOTO] e [ESCANEAR] dos módulos **Notas**, **Boletos** e
**Coletas**. O artefato aprovado é o APK com SHA-256
`75DD34A55EF74107AC331A239A1969601F9FF16E75C34CDF2E84384350FB895F`.

- Notas e boletos: leitor **nativo** (Camera2 + ZXing), celular na horizontal.
- Produto/GTIN (Coletas): leitor do **próprio HTML** (`ZXing local`), câmera do WebView.
- [FOTO]: câmera do aparelho gravando em `cache/fotos/` (pasta privada).

## Limites conhecidos

- `boletos-desc-br@3.0.0` lança exceção em códigos de arrecadação malformados (48 dígitos com
  indicador inválido). A cópia B captura e mostra um toast em vez de quebrar a tela.
- A leitura **por foto** continua dependendo do ZXing e do wasm local; em `file://` ela não funciona.

Licenças: jsQR (Apache-2.0), boletos-desc-br (MIT), zxing-wasm (MIT).