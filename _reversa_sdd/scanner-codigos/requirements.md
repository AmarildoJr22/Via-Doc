# Scanner de Códigos

## Visão Geral

Captura códigos de barras por três rotas — câmera contínua (`BarcodeDetector` + `getUserMedia`), foto de arquivo (ZXing-WASM via CDN) e scanner nativo Android (ponte `ViaNativeScanner`) — com fallback para digitação manual. 🟢

## Responsabilidades

- Detectar suporte do dispositivo e escolher a rota de leitura. 🟢
- Abrir câmera, ler por frames, oferecer flash e modos single/multi. 🟢
- Decodificar fotos com ZXing-WASM (carregado sob demanda). 🟢
- Integrar com o scanner nativo do APK via callback. 🟢
- Fornecer entrada manual como último recurso. 🟢

## Regras de Negócio

- Se `window.AndroidScanner`/`ViaNativeScanner` existe, usar o scanner nativo (e pular o service worker). 🟢
- Sem `BarcodeDetector`, cair para foto (ZXing) ou digitação manual. 🟢
- ZXing-WASM 2.0.0 carregado de `jsdelivr` com fallback `unpkg`, timeout de 10s por URL. 🟢
- Leitura contínua: um código só é aceito como novo se diferir do último ou após 4 frames sem leitura. 🟢
- Modo `multi` acumula leituras; `single` encerra no primeiro código. 🟢
- Câmera exige contexto seguro (HTTPS); `facingMode: environment`. 🟢
- Flash só quando a track expõe `torch`. 🟢
- Para uso **offline**, a leitura por foto/câmera deve ter bibliotecas empacotadas: "Boletos-desc-br" (código de barras de boleto), JsQR (QR/GTIN) e, se necessário, uma específica para a chave DANFE da NF-e. 🟢 *(revisão Q12)*
- O botão **[ESCANEAR]** e a opção **[FOTO]** devem **ambos** existir — diferencial de cobertura entre aparelhos novos e antigos. 🟢 *(revisão Q12)*
- Fotos capturadas para leitura devem ir para uma **pasta temporária**, para não sobrecarregar a galeria do aparelho. 🟢 *(revisão Q12)*

## Requisitos Funcionais

| ID | Requisito | Prioridade | Critério de Aceite |
|----|-----------|-----------|-------------------|
| RF-01 | Detectar rota de leitura disponível | Must | Usa nativo > BarcodeDetector > foto/manual |
| RF-02 | Ler por câmera contínua | Must | Código detectado é entregue ao callback |
| RF-03 | Modo single e multi | Should | Single encerra; multi acumula |
| RF-04 | Alternar flash | Could | Botão altera o torch da track |
| RF-05 | Decodificar foto (ZXing) | Should | Foto válida retorna dígitos |
| RF-06 | Entrada manual | Must | Usuário digita/cola e aplica |
| RF-07 | Integração nativa (APK) | Should | `onScan` entrega valor ao app |
| RF-08 | Leitura offline (libs empacotadas: Boletos-desc-br, JsQR, DANFE) | Must | Leitura por foto/câmera funciona sem rede *(Q12)* |
| RF-09 | Manter ESCANEAR + FOTO e pasta temporária de fotos | Must | Ambas as rotas presentes; fotos não vão à galeria *(Q12)* |

## Requisitos Não Funcionais

| Tipo | Requisito inferido | Evidência no código | Confiança |
|------|--------------------|---------------------|-----------|
| Performance | Detecção por `requestAnimationFrame` com flag `busy` | `HTML/index.html:2432-2472` | 🟢 |
| Disponibilidade | Fallback de CDN (jsdelivr→unpkg) + timeout 10s | `HTML/index.html:2178-2201` | 🟢 |
| Segurança | Exige contexto seguro para câmera | `HTML/index.html:2358-2361` | 🟢 |
| Resiliência | Try/catch no loop; retoma frame em erro | `HTML/index.html:2468-2471` | 🟢 |

## Critérios de Aceitação

```gherkin
Dado um dispositivo com BarcodeDetector e HTTPS
Quando abro o scanner
Então a câmera inicia e códigos são lidos em tempo real

Dado o modo multi ativo
Quando leio vários produtos
Então cada leitura é acumulada sem fechar o scanner

Dado o mesmo código repetido no enquadramento
Quando leio
Então só conta uma vez até 4 frames sem leitura

Dado um dispositivo sem BarcodeDetector
Quando abro o scanner
Então cai para foto (ZXing) ou digitação manual

Dado que uso o app dentro do APK
Quando aciono o scanner
Então o scanner nativo é usado via ViaNativeScanner
```

## Prioridade (MoSCoW)

| Requisito | MoSCoW | Justificativa |
|-----------|--------|---------------|
| Câmera contínua | Must | Rota principal |
| Fallback manual | Must | Garante funcionamento sempre |
| Nativo (APK) | Should | Melhor experiência no APK |
| Foto (ZXing) | Should | Cobre navegadores sem detector |
| Flash | Could | Conveniência |

## Rastreabilidade de Código

| Arquivo | Função / Classe | Cobertura |
|---------|-----------------|-----------|
| `HTML/index.html` | `carregarZXing` (2174), `decodificarFotoBarcode` (2207), `abrirFotoGenerica` (2223) | 🟢 |
| `HTML/index.html` | `_scanner` (2270), `ViaNativeScanner` (2279), `pararScanner` (2298) | 🟢 |
| `HTML/index.html` | `formatosScannerDisponiveis` (2319), `abrirScannerGenerico` (2331), `iniciarScanner` (2386) | 🟢 |
| `HTML/index.html` | `processarFrameScanner` (2432), `alternarFlashScanner` (2473) | 🟢 |
| `HTML/index.html` | `ACOES['abrir-scanner']` (3922) … `ACOES['scan-flash']` (3903) | 🟢 |
