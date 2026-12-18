# Relatório de qualidade, riscos e design — Via Documentos

Data: 07/12/2026 · Alvo: `HTML/teste-E-controle-validade.html` (cópia mais recente; o mesmo vale para
`index.html` e as cópias A–D) + invólucro `HTML/apk-wrapper/`.
Método: leitura do código, execução no emulador Android 37 via DevTools do WebView, inspeção do APK e
pesquisa online de bibliotecas de ícones e animação.

---

## 1. O que é o app e qual carga foi assumida

Aplicativo de uso profissional (fiscal/estoque) feito em **um arquivo HTML único** rodando dentro de um
WebView num APK próprio, sem servidor e sem internet. Guarda tudo em `localStorage` do aparelho:
catálogo de produtos, coletas (inventário, devolução, validade, recebimento), notas/boletos e cadastros.

Carga assumida: **um usuário por aparelho**, catálogo na casa de **milhares de produtos** (já visto com
12.249), coletas de **dezenas a centenas de itens**, histórico de até **30 coletas salvas**. Não é um
servidor com muitos usuários; o risco está em perda de dados e lentidão no aparelho, não em concorrência.

## 2. Números

| Medida | Valor |
|---|---|
| Linhas / funções / ações | 5.226 linhas · 169 funções · 99 ações registradas |
| Tamanho | ~242 KB de HTML |
| Cópias do mesmo app no projeto | 6 (`index.html` + testes A, B, C, D, E) ≈ 27 mil linhas |
| Testes automatizados | nenhum |
| Controle de versão | não há repositório git no projeto |
| Dependências no APK | 1 (ZXing core, vendorizado) |

## 3. Pontos fortes (não perder)

- Funciona **offline de verdade** no APK: ZXing e `boletos-desc-br` vindos dos assets, sem CDN.
- `esc()` escapa `& < > " '` corretamente (linha 1737) — a maioria das saídas passa por ele.
- Nenhum `eval`, `new Function` ou `document.write` no app.
- O servidor local bloqueia `..` (path traversal) e envia `Cache-Control: no-store`.
- Gravação de arquivo pela `MediaStore` (sem permissão ampla no Android 10+) e `content://` para abrir/compartilhar.
- Fluxos pensados para operação: teclado/Enter, leitura contínua, prévia antes do envio.
- `carregarEstado()` mescla com os valores padrão: estado antigo não quebra a versão nova.

## 4. Achados

### A. Corrigir primeiro (bug, segurança, perda de dados)

**1. Falha de gravação é engolida sem aviso** (`teste-E…html:1698-1700`)
- **O que é:** `salvarImediato()` grava o estado inteiro em `localStorage` dentro de `try … catch(e){}`.
- **Problema:** quando o armazenamento enche (`QuotaExceededError`), o `catch` vazio não avisa nada. O item
  recém-bipado aparece na tela, mas some ao reabrir o app.
- **Correção:** no `catch`, mostrar um aviso persistente ("dados não foram gravados") e oferecer exportar.
- **Se não fizer:** o usuário acredita que salvou e perde a coleta.

**2. O histórico apaga a coleta mais antiga sem aviso** (`…:4297`, `4329`, `4348`)
- **O que é:** `if (state.coletasSalvas.length > 30) … slice(-30)`.
- **Problema:** na 31ª coleta, a primeira é destruída silenciosamente. Junto com o arquivo, o registro
  (`itens`, `conteudo`) some do app.
- **Correção:** avisar uma vez ("histórico cheio: a coleta X será removida") ou exportar antes de remover.
- **Se não fizer:** perda de histórico justamente depois de um mês de uso.

**3. Backup dos dados do app está habilitado** (`AndroidManifest.xml` sem `android:allowBackup`)
- **O que é:** sem a declaração, o Android assume `allowBackup="true"`.
- **Problema:** `adb backup`/backup em nuvem pode extrair o `localStorage` (preços, fornecedores, chaves de NF-e)
  de um aparelho conectado.
- **Correção:** `android:allowBackup="false"` (e `dataExtractionRules` no Android 12+).
- **Se não fizer:** dados fiscais saem do aparelho por um caminho que ninguém controla.

**4. O APK distribuído aceita depuração** (`AndroidManifest.xml:24`, `MainActivity.java:165`)
- **O que é:** `android:debuggable="true"` + `WebView.setWebContentsDebuggingEnabled(true)`.
- **Problema:** qualquer computador com ADB pode inspecionar o WebView e injetar JavaScript (ler/alterar dados).
  Para o APK de teste é intencional; para o APK de uso não.
- **Correção:** build de release com `debuggable="false"` e depuração só em `BuildConfig.DEBUG`.
- **Se não fizer:** quem tiver o aparelho por um minuto com USB pode exportar tudo.

**5. Porta ocupada faz o app "perder" todo o histórico** (`AssetServer.java:32-38`)
- **O que é:** tenta a porta fixa 8787; se falhar, abre uma porta aleatória.
- **Problema:** `localStorage` é por origem (host+porta). Na porta aleatória o app abre vazio e o usuário
  conclui que os dados sumiram (eles estão sob outra porta).
- **Correção:** tentar uma lista curta de portas fixas antes da aleatória e avisar na tela quando cair na aleatória.
- **Se não fizer:** "sumiço" intermitente difícil de diagnosticar.

### B. Corrigir em seguida (risco, lentidão, duplicação)

**6. Cada toque regrava e redesenha o app inteiro** (`…:1699`, `…:3815`)
- **O que é:** `salvarImediato()` faz `JSON.stringify(state)` (catálogo + histórico inteiro) e `render()`
  refaz `app.innerHTML` a cada ação.
- **Problema:** com catálogo de milhares e coleta de centenas de itens, cada bip custa dezenas de ms e o
  teclado/foco/rolagem se perdem. Não medido nesta rodada, mas é proporcional ao tamanho do estado.
- **Correção:** gravar só o que mudou (debounce já existe) e redesenhar só a lista afetada.
- **Se não fizer:** lag perceptível no aparelho de campo conforme a base cresce.

**7. Seis cópias divergentes do mesmo app**
- **O que é:** `index.html` e teste A–E, cada um com o app inteiro.
- **Problema:** um defeito corrigido numa cópia continua nas outras (já aconteceu nesta sessão: a C foi
  alterada por fora). Cada correção custa 6 edições e 6 testes.
- **Correção:** manter `index.html` como fonte e gerar as cópias de teste por script (com o selo de versão).
- **Se não fizer:** correções "voltam" em telas diferentes.

**8. Lógica crítica sem nenhum teste**
- **O que é:** dígito verificador da linha digitável (47/48), chave NF-e, validação EAN-13, cálculo de vencimento
  por fator, avariados fora do total.
- **Problema:** um erro de 1 dígito gera boleto/valor errado e ninguém percebe até o fiscal.
- **Correção:** um arquivo de testes simples em Node com casos reais (as linhas que você já usou).
- **Se não fizer:** a regressão aparece só no cliente.

**9. O estado só existe em um lugar** (sem exportar/importar o estado inteiro)
- **O que é:** só dá para exportar `.txt` por coleta; catálogo e cadastros não têm backup.
- **Problema:** limpar dados do app (ou trocar de aparelho) apaga tudo.
- **Correção:** um botão "Exportar backup (JSON)" em Cadastros e o importar correspondente.
- **Se não fizer:** troca de celular = perda total.

**10. Tráfego sem HTTPS liberado para qualquer destino** (`AndroidManifest.xml:25`)
- **O que é:** `usesCleartextTraffic="true"`.
- **Problema:** hoje só se usa `http://127.0.0.1`, mas a permissão vale para qualquer endereço.
- **Correção:** `networkSecurityConfig` liberando cleartext só para `127.0.0.1`.
- **Se não fizer:** um link malicioso no WebView pode falar com http:// arbitrário.

**11. Sem CSP no HTML**
- **O que é:** nenhum `<meta http-equiv="Content-Security-Policy">`.
- **Problema:** se algum dado importado escapar do `esc()`, um script injetado roda (o arquivo Coletor.txt vem de fora).
- **Correção:** CSP restritiva (`default-src 'self' 'unsafe-inline' data: blob:`) com o que o app usa.
- **Se não fizer:** defesa em profundidade ausente.

**12. Salvar é adiado em 200 ms** (`…:1689-1697`)
- **O que é:** `salvarEstado()` agenda a gravação.
- **Problema:** se o app for morto nesse intervalo, o último lançamento se perde.
- **Correção:** gravar imediatamente em ações que mudam dados (já é o caso em várias) e adiar só a busca/filtro.
- **Se não fizer:** perda de 1 item ocasional, difícil de reproduzir.

**13. GTIN de 14 dígitos é cortado para 13** (`padEAN13` `…:1903`, `slice(-13)` `…:4650`)
- **O que é:** qualquer código acima de 13 dígitos vira os últimos 13.
- **Problema:** uma caixa (GTIN-14) pode casar com o produto errado do catálogo.
- **Correção:** decidir e documentar (hoje é implícito) ou buscar as duas formas no catálogo.
- **Se não fizer:** descrição errada em produto embalado.

**14. Mensagens quase idênticas copiadas** (`msgDevolucao`, `msgValidade`, `msgRecebimento`, `msgInventario`)
- **O que é:** quatro funções repetindo o mesmo esqueleto (filial, gerente, itens, totais, rodapé).
- **Problema:** mudar o rodapé exige 4 edições; uma fica para trás.
- **Correção:** um `msgColeta(c, {titulo, linhasItem, totais})`.
- **Se não fizer:** divergência entre módulos.

### C. Bom ter

**15. 404 do `favicon.ico`** a cada abertura (`AssetServer` registra `404 favicon.ico`).
- **Correção:** incluir um favicon nos assets ou responder 204. **Impacto:** só ruído no log.

**16. Sem retorno tátil** — `navigator.vibrate(10)` no bip de sucesso melhora a operação no campo (1 linha).

**17. Acessibilidade de toque e foco** — alguns botões pequenos (`btn-sm`) ficam abaixo dos 44 px recomendados, e
não há anel de foco visível para teclado. **Correção:** `:focus-visible` e `min-height: 44px` nos alvos principais.

**18. `versao: 12` não é usado** (`…:1587`) — não há migração por versão; o campo dá falsa segurança.
**Correção:** usar na migração ou remover.

**19. Código morto do catálogo de exemplo** (`catalogoEhExemplo` no `undo`, `…:3450`) — sem produtor desde a
remoção dos exemplos. **Correção:** apagar.

**20. A ponte de notificação já existe e o Controle não a usa** (`ViaNotificacoes` em `MainActivity:141`)
- **O que é:** o app já agenda notificações nativas para produtos.
- **Problema:** o novo Controle de Validade não agenda nada (por decisão desta rodada), embora a porta esteja pronta.
- **Correção:** quando quiser, chamar `ViaNotificacoes.agendarVencimentos(...)` com os itens do controle.

---

## 5. Design: ícones, animações e propostas

### 5.1 Ícones (pesquisa online, 07/12/2026)

| Biblioteca | Licença | Tamanho/cobertura | Estilo | Observação |
|---|---|---|---|---|
| **Lucide** | ISC | ~2.098 ícones | 24 px, traço 2 px, `currentColor` | 102 releases em 12 meses; 143 mi downloads/semana no `lucide-react`; sem ícones de marca |
| **Tabler Icons** | MIT | 5.491 contorno + 1.054 preenchidos | 24 px, traço 2 px | maior conjunto MIT sem versão paga; ótimo para nicho (logística, fiscal) |
| **Phosphor** | MIT | 1.512 × 6 pesos | grade 256, formas preenchidas | sem novos ícones desde março/2024 |
| **Material Symbols** | Apache 2.0 | 3.944 | fonte variável, peso/fill/grade | ativos oficiais para Android |

**Recomendação:** manter **SVG inline** (o app é offline e já tem `iconSVG`), adotando o vocabulário do
**Lucide** como base (mesmo traço 2 px de hoje) e pegando ícones que faltarem no **Tabler**. Nada de fonte de ícones externa. Ganho: consistência visual e um conjunto enorme para os módulos novos.

### 5.2 Animações (pesquisa online, 07/12/2026)

| Opção | Peso | Quando usar |
|---|---|---|
| **CSS transitions/keyframes** (já em uso) | 0 KB | microinterações, toasts, botões, skeleton |
| **View Transitions API** | 0 KB (nativo) | troca de tela/seção; ~78% de suporte, com `document.startViewTransition` e fallback |
| **AutoAnimate** (FormKit, MIT) | <3 KB | entrada/saída/reordenação de itens de lista |
| **Motion One** (parte do pacote `motion`) | 3,8 KB | coreografias com a Web Animations API |
| **GSAP** | maior | cronogramas longos, storytelling por scroll |

**Recomendação:** agora, só **CSS + View Transitions com detecção de suporte** e `prefers-reduced-motion`.
Se a lista de itens precisar de transição, vendorizar o **AutoAnimate** depois (é o menor ganho com o menor custo).

### 5.3 Propostas de melhoria de design (sem perder o estilo Metro/WinPhone)

1. **Tokens**: escala de espaço 4/8/12/16/24; raio 0/2/6/14 (já é quase isso); tipos 11/12/13/15/18/24; sombra só em overlay.
2. **Estados explícitos**: `:focus-visible` (anel 2 px `--accent`), `:active` (escala .98), `:disabled` (opacidade .45), hover no desktop.
3. **Movimento com propósito**: 120 ms para botões/chips, 200 ms para drawer/modal, 260 ms para troca de tela; `ease-out`; tudo sob `prefers-reduced-motion: reduce`.
4. **Números tabulares**: `font-variant-numeric: tabular-nums` em quantidade, preço e peso — alinha colunas e evita "dança" ao digitar.
5. **Feedback de leitura**: pulso verde de 300 ms na linha recém-adicionada e contador "N lidos" no scanner (hoje só o toast).
6. **Listas longas**: barra de filtros/busca fixa (`position: sticky`) e skeleton enquanto o catálogo grande filtra.
7. **Relatórios**: manter o "papel recibo" (identidade forte), com tipografia tabular e linhas sem sobreposição (já ajustado nas alterações 3.x/2.2).
8. **Estados vazios úteis**: ícone + uma frase + ação ("Nenhum produto no filtro · Limpar filtro").
9. **Acessibilidade**: alvos ≥44 px, rótulos ligados por `for`, contraste do `--mango` sobre fundo claro.
10. **Retorno tátil** (`navigator.vibrate`) no sucesso/erro do leitor.
11. **Paridade claro/escuro**: revisar chips e cores semânticas nos dois temas.
12. **Ícone de módulo** com preenchimento suave no estado ativo (padrão Metro), usando o par contorno/preenchido do Tabler.

Prioridade sugerida: itens 2, 3, 4 e 5 (baratos, alto impacto), depois 6, 8 e 9; 10–12 quando houver teste no aparelho.

---

## 6. Status das correções (07/12/2026)

Aplicadas em `HTML/teste-E-controle-validade.html` e no invólucro (`HTML/apk-wrapper/`).

| # | Achado | Status |
|---|---|---|
| 1 | gravação silenciosa | **corrigido** — aviso na tela e sem indicador de "salvo" falso |
| 2 | limite de 30 coletas | **corrigido** — avisa quantas saíram antes de descartar |
| 3 | backup do app | **corrigido** — `allowBackup=false`, `fullBackupContent=false`, `dataExtractionRules` |
| 4 | APK depurável | **corrigido** — depuração do WebView só quando `debuggable`; `build.ps1 -Release` gera o APK sem depuração |
| 5 | porta ocupada | **melhorado** — tenta 8787–8791 e avisa (Toast) quando não é a 8787; origem ainda muda se a 8787 estiver ocupada |
| 6 | custo por toque | **não corrigido** (documentado) — exige refatorar render/save |
| 7 | cópias divergentes | **não corrigido** (processo) — recomendação: gerar as cópias por script |
| 8 | testes | **corrigido** — `tests/validadores.test.js` (16 casos, sem dependência) |
| 9 | backup do estado | **corrigido** — "Exportar backup"/"Importar backup" em Cadastros (JSON em Download) |
| 10 | cleartext global | **corrigido** — `network_security_config` libera HTTP só para 127.0.0.1/localhost |
| 11 | CSP | **corrigido** — meta CSP no HTML |
| 12 | gravação adiada | **melhorado** — grava também no `pagehide`; o debounce de 200 ms fica para busca/filtros |
| 13 | GTIN-14 | **corrigido** — `acharProduto()` tenta o código exato e os 13 últimos |
| 14 | mensagens duplicadas | **não corrigido** (documentado) |
| 15 | favicon 404 | **corrigido** — `<link rel="icon" href="./icon.svg">` |
| 16 | retorno tátil | **corrigido** — `navigator.vibrate` no feedback (quando suportado) |
| 17 | foco visível | **corrigido** — `:focus-visible` |
| 18 | campo `versao` inerte | **corrigido** — removido |
| 19 | código morto do exemplo | **corrigido** — removido |
| 20 | notificação do Controle | pendente por decisão (ponte `ViaNotificacoes` já existe) |

Artefato: `Via-Doc-Teste-E-r2-Correcoes.apk` (raiz) — 1021855 bytes
SHA-256 `DD6095B63FC293B5560E763FB2C7C0B61BD28F4436A0EE6EF01736A8B7D1DEDE`.

---

## Veredito

O app é **funcionalmente sólido e cuidadoso com detalhes de operação**, mas tem duas famílias de risco
sérias: **perda silenciosa de dados** (itens 1, 2, 5, 12) e **postura de segurança de APK de teste**
(itens 3, 4, 10, 11). Para uso profissional, corrigir 1–5 primeiro é o mínimo; 6–9 protegem a manutenção.
O visual está no caminho certo: faltam estados, movimento intencional e consistência de ícones, não um novo estilo.

`Economia: dá para remover as 4 mensagens duplicadas e o código morto do catálogo de exemplo (~60 linhas), e não depende de nenhuma biblioteca nova de ícone ou animação.`

`Não verificado: medição real de desempenho no aparelho de campo; fluxo de câmera no celular real; o backend do app de referência web-validade (é um site de terceiro, não distribuído no APK).`
