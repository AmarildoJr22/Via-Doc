# ADR 003 — Estratégia tripla de leitura de códigos

- **Status:** Aceito (retroativo)
- **Data:** 2026-11-28 (reconstruído)
- **Confiança:** 🟢 CONFIRMADO · 🟡 INFERIDO (motivação)

## Contexto

A leitura de códigos de barras precisa funcionar em cenários heterogêneos: navegadores modernos com `BarcodeDetector`, navegadores sem ele, e o app dentro do WebView/APK Android com scanner nativo. A câmera exige HTTPS; parte dos aparelhos pode não cooperar.

## Decisão

Implementar três caminhos com fallback em cascata:

1. **BarcodeDetector + getUserMedia** — leitura contínua em tempo real (preferencial no navegador).
2. **ZXing-WASM (CDN, sob demanda)** — decodificação de **foto** quando não há detector nativo ou a câmera contínua falha.
3. **Ponte nativa (`window.ViaNativeScanner` / `AndroidScanner`)** — scanner de hardware quando embutido no APK.

Em todos os casos, o usuário pode digitar o código manualmente.

## Alternativas consideradas

| Alternativa | Prós | Contras |
|-------------|------|---------|
| Só `BarcodeDetector` | Nativo, rápido, sem dependência | Indisponível em Safari/Firefox e aparelhos antigos |
| Só ZXing-WASM | Portável | Download grande; precisa de rede; mais lento por frame |
| Só scanner nativo (APK) | Melhor experiência | Não atende a versão web/PWA |
| Tripla com fallback (escolhido) | Cobertura máxima de dispositivos | Código mais complexo; comportamentos divergentes por rota |

## Consequências

**Positivas:** funciona em praticamente qualquer aparelho; degradação graciosa até digitação manual; aproveita hardware nativo no APK.
**Negativas:** três caminhos para manter; ZXing depende de CDN (falha offline); formatos suportados variam por dispositivo; sem testes automatizados dos caminhos.
**Dívida:** empacotar o ZXing-WASM localmente no cache do SW para uso offline; unificar a interface dos três caminhos.
