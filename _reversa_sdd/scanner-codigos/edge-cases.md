# Scanner de Códigos — Casos Extremos

| # | Cenário | Comportamento esperado | Evidência | Confiança |
|---|---------|------------------------|-----------|-----------|
| EC-01 | Mesmo código no enquadramento por vários frames | Ignorado até 4 frames sem leitura (`noReadFrames>=4`) | `HTML/index.html:2444-2449` | 🟢 |
| EC-02 | Vídeo sem dimensões prontas | Reagenda frame sem tentar detectar | `HTML/index.html:2435-2437` | 🟢 |
| EC-03 | Erro na detecção de um frame | `busy=false` e reagenda; loop continua | `HTML/index.html:2468-2471` | 🟢 |
| EC-04 | Sem `BarcodeDetector` | `formatosScannerDisponiveis` retorna null → foto/manual | `HTML/index.html:2320` | 🟢 |
| EC-05 | Primeira CDN indisponível | Tenta a segunda (unpkg); se falhar, rejeita | `HTML/index.html:2183-2194` | 🟢 |
| EC-06 | CDN lenta (>10s) | Remove script e tenta a próxima | `HTML/index.html:2196-2201` | 🟢 |
| EC-07 | `getUserMedia` indisponível/negado | Erro tratado; fallback manual | `HTML/index.html:2358-2361` | 🟢 |
| EC-08 | Câmera sem `torch` | Toast "câmera não oferece flash" | `HTML/index.html:2478` | 🟢 |
| EC-09 | App dentro do APK | Service worker não registra; scanner nativo assume | `HTML/index.html:4169` | 🟢 |
| EC-10 | Foto decodificada com caracteres não numéricos | `soDigitos` limpa antes de aplicar | `HTML/index.html:2252` | 🟢 |
| EC-11 | Multi com contagem | Painel muda para "N produtos" | `HTML/index.html:2457` | 🟢 |
