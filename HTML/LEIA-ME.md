# Versão HTML / PWA

O `index.html` continua sendo a aplicação Via Documentos em HTML. Para que o scanner do navegador tenha acesso à câmera, hospede a pasta inteira em HTTPS e abra no Chrome Android atualizado.

## Instalação como PWA

1. Hospede `index.html`, `manifest.webmanifest`, `sw.js` e os dois ícones PNG no mesmo diretório HTTPS.
2. Abra o endereço no Chrome Android.
3. Conceda permissão de câmera quando solicitada.
4. No menu do navegador, selecione **Instalar app** ou **Adicionar à tela inicial**.
5. Na primeira abertura, mantenha internet ativa para o service worker armazenar o app shell. Depois, a interface pode ser iniciada offline.

## Limitação da leitura no HTML

O HTML usa `navigator.mediaDevices.getUserMedia` para abrir a câmera e `BarcodeDetector` para decodificar os códigos. A primeira interface exige contexto seguro (HTTPS ou origem local autorizada); `content://` e `file://` não são uma forma confiável de abrir a câmera. `BarcodeDetector` também não existe em todos os navegadores. Em aparelho/navegador sem suporte, use o APK incluso no projeto-fonte Android.

A versão APK não usa o `BarcodeDetector`: o scanner nativo é acionado pela ponte `AndroidScanner` e retorna os textos lidos ao mesmo JavaScript da aplicação.
