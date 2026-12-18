# Teste E — Controle de Validade (alteração 6)

**Gate:** G2 aprovado em 05/12/2026 ("1–5 primeiro e o redesenho do Validade depois"); o redesenho foi
autorizado em 06/12/2026 ("prossiga com o redesenho do Controle de Validade").
**Base:** `HTML/teste-E-controle-validade.html` = cópia D (que já é o `index.html` + alterações 1–6).
`index.html`, `teste-A`, `teste-B`, `teste-C` e `teste-D` não foram tocados.

## Decisões

- Departamento = lista de departamentos cadastrados (`state.departamentos`).
- Excel = CSV (`;`, BOM UTF-8, datas dd/mm/aaaa) gravado em `Download/Via Documentos`.
- Notificação só dentro do app nesta rodada (sem notificação Android nativa).
- Status por item, inspirados no `study/web-validade`: `A vencer`, `Conferido`, `Marcado`, `Rebaixa`,
  `Excluído` (exclusão reversível). `Vencidos` e `Até 6 dias` são derivados da data.

## O que foi feito

| Item | Implementação |
|---|---|
| Entrada do módulo | o card Validade da Coleta abre o Controle (`tela: 'validade-controle'`); o fluxo antigo continua em "Coleta rápida" |
| [INCLUIR] | formulário com Filial, Código (+ Escanear / Foto / Catálogo), Descrição, Validade, R$ preço, Quantidade, Estoque, Departamento, Lote, Fornecedor, Informações adicionais |
| ESCANEAR / FOTO | reaproveitam as mesmas ações `abrir-scanner` / `abrir-foto` já aprovadas; elas agora escrevem em `cv-cod` quando o formulário do Controle está aberto |
| CATÁLOGO | drawer com busca no catálogo cadastrado; escolher preenche código e descrição |
| Lista | busca, filtros com contador (Todos, Vencidos, A vencer, Até 6 dias, Conferidos, Marcados, Rebaixa, Excluídos) e cartão com `vence em N dias` colorido, Qtd/Estoque, preço, departamento, lote e fornecedor |
| Ações do item | Marcar, Conferir, Rebaixa, Editar, Excluir/Restaurar |
| Aviso | faixa no topo com o total de vencidos e de itens vencendo em até 6 dias |
| Exportar Excel | CSV do que não está excluído |

## Evidência (emulador Android 37)

- Tela: `Controle de Validade | incluir=true | exportar=true | coleta-rapida=true`.
- 3 itens incluídos; chips `Todos (3) / A vencer (3) / Até 6 dias (2)`.
- Filtro Até 6 dias → 2 itens (`7899558310579`, `7891000265505`).
- Marcar/Conferir gravados: `7899558310579:conferido`.
- Editar manteve o status (`qtd=15 status=conferido`).
- CSV em `/sdcard/Download/Via Documentos/Validade-20261206-220544840.csv` com cabeçalho e linhas
  `codigo;descricao;validade;dias;status;preco;qtd;estoque;departamento;lote;fornecedor;observacoes`.
- Catálogo (2 produtos importados) → drawer → escolher preencheu `cod=7899558310579 | desc=CREATINA PURE NUTRITION 300G`.
- Excluir → aparece em Excluídos com Restaurar → volta para Todos.
- Coleta rápida abre o fluxo antigo (`tela=Validade | add-item=true`).
- Prints em `_reversa_sdd/teste-e/evidencias/` (01 lista, 02 incluir).

## Artefato

`Via-Doc-Teste-E-Controle-Validade.apk` (raiz) — 1017599 bytes
SHA-256 `80AC8D0646FB0E1A77BAA53E853B56D09DACAF0C4CC3F72C6439E2BB9E895DF1`
(selo no rodapé: `TESTE E · Controle de Validade · 06/12/2026`).

## Sexta rodada (07/12/2026) — aberturas animadas e ícones (exploração)

Página de visualização `HTML/apk-wrapper/mockups-abertura.html` (no APK como `mockups.html`, card
**MOCKUPS** no menu): 5 aberturas animadas em CSS puro, a galeria dos 29 ícones atuais (extraídos do
`teste-E` por script) e 20 ícones candidatos no mesmo estilo.

| Opção | Animação |
|---|---|
| A · Tiles | 4 tiles Metro entram em escala escalonada; a marca abre o letter-spacing |
| B · Wipe | quadrado gira, a marca é revelada por `clip-path` e uma linha de progresso completa |
| C · Documento | pilha de papéis sobe e um código de barras "desenha" barra por barra |
| D · Grade | grade 6×4 acende em onda e a marca surge |
| E · Tipografia | "VIA" entra da esquerda e "DOC" da direita, com o quadrado de destaque no centro |

Pesquisa de bibliotecas Android: `androidx.core:core-splashscreen` (SplashScreen API; ícone animado só
em API 31+ com `AnimatedVectorDrawable`), Lottie (`com.airbnb.android:lottie`) e MotionLayout.
Como a interface é HTML no WebView, a splash nativa só cobre o instante antes da página pintar; a
abertura animada de verdade é CSS/WAAPI (0 dependência) ou Lottie-web vendorizado.

Artefato: `Via-Doc-Teste-E-r5-Mockups.apk` (raiz) — 1030112 bytes
SHA-256 `12B909AF6820E2ADF9D8BE40C0E2CED1122CF99C96A6FC957085795D62CCB41E`.
Prints `06-mockups-aberturas.png` e `07-mockups-icones.png`.

Nada foi implementado no app ainda: é exploração, aguardando a escolha do usuário.

## Sétima rodada (07/12/2026) — abertura A, ícones e licença

| Item | Implementação |
|---|---|
| Abertura **A · Tiles** | tiles entram em escala escalonada, a marca abre o letter-spacing e o resto surge; `prefers-reduced-motion` respeitado |
| **20 ícones candidatos** | adicionados ao mapa `icons` do app (`pallet`, `caixa`, `fardo`, `balanca`, `etiqueta`, `estrela`, `conferido`, `predio`, `caminhao`, `engrenagem`, `chave`, `sair`, `banco`, `planilha`, `calculadora`, `prateleira`, `impressora`, `lote`, `local`, `documento`); o FAB da calculadora já usa `calculadora` |
| **Licença offline** | verificação ECDSA P-256 no app + ferramenta `tools/licenca/licenca.js`; detalhes em `licenca/COMO-FUNCIONA.md` |

Licença: chave `VD1.<dados>.<assinatura>`, verificada com a chave pública embutida (`LIC_PUB`).
Medido no emulador: chave válida → `ATIVA`, rodapé `Licença: Via Documentos até 31/12/2027`, persistida
e reverificada após recarregar; chave vencida → `Licença vencida em 01/01/2020` (não aplicada);
assinatura adulterada → `Assinatura inválida` (não aplicada).
Bloqueio opcional: `LIC_BLOQUEIA` (hoje `false`); com `true`, `add-item`, `coleta-salvar-final`,
`nota-enviar` e `cv-salvar` exigem licença válida via `licencaPermite()`.

Artefato: `Via-Doc-Teste-E-r5-Licenca.apk` (raiz) — 1034208 bytes
SHA-256 `1DD65BC230A3B265128FBE5644EC84906A9366F8F65E18F2261E174B843BE22E`.

## Oitava rodada (08/12/2026) — caixa solta/unidade e licença como login

| Item | Implementação |
|---|---|
| **Caixa solta / Unidade solta** | dois campos novos ao lado de Laço e Camada (Recebimento e Inventário). A quantidade vira `laço × camada + caixas soltas` e o total soma `× fator + unidades soltas`. Ex.: 9×4 + 2 caixas, 12 un/caixa, 5 unidades soltas → `Recebido: 446 un`. O aviso mostra a conta por partes |
| **Licença = login** | `LIC_BOQUEIA` virou `true`: sem licença válida o botão **Entrar** da abertura fica bloqueado ("Ative a licença de uso para entrar"). Com licença válida, tudo fica liberado |
| **Sem limite** | removido o limite de 30 coletas salvas (armazenamento e exibição) e o de notas no histórico. O histórico mostra todas |
| **Ajustes de uso** | o FAB da calculadora agora usa o campo focado no toque (`data-foco`), e Editar no Controle rola até o formulário |

Medido no emulador: sem licença → `entrar disabled=true`; com licença → `disabled=false` e entra;
40 coletas salvas sobreviveram a reabrir o app e as 40 aparecem no histórico.
Limites com licença: nenhum bloqueio de inclusão ou exportação foi mantido.

Artefato: `Via-Doc-Teste-E-r6-Login.apk` (raiz) — 1034208 bytes
SHA-256 `A439C36372502BAD920D57DF62E560BA8176B0A297C86865B4DC3241A0F89A65`.

## Nona rodada (08/12/2026) — unidades soltas e posição da calculadora

| Item | Implementação |
|---|---|
| **Unidade solta evidenciada** | a entrada agora guarda `solta`; o "Coletado" passou a ser `recebido + avarias + soltas`. Formulário, drawer, relatório e mensagem mostram os quatro números: `Recebido: 456 un · Coletado: 473 un · Avarias: 12 · Soltas: 5` (laço 9 × camada 4 + 2 caixas soltas, 12 un/caixa, 5 unidades soltas, 12 avarias) |
| **Edição** | o editor da entrada ganhou o campo "Soltas" (salva junto com qtd, avarias e peso) |
| **Calculadora** | FAB desceu para `bottom: 20px` e fica **oculto** enquanto há cortina/modal aberto (`body.overlay-aberto`), sem sobrepor o ✕ de remover entrada nem o COPIAR |

O `.txt` continua com o total **recebido** (`GTIN;456`) — as soltas entram no "Coletado" e nos relatórios.
Se as soltas também devem ir para o arquivo, é uma linha.

Artefato: `Via-Doc-Teste-E-r7-Soltas.apk` (raiz) — 1034208 bytes
SHA-256 `58E3D935006D28C074CACDC3FC6E8A383DA73043E7DC510559A1AF1998963FF1`.

## Pendências

- Teste no celular.
- Notificação nativa Android (fora desta rodada por decisão do usuário).
- Login/licença: não implementado (ver abaixo).

## Quinta rodada (07/12/2026) — tela inicial (abertura)

Criada a tela de abertura Metro (`renderAbertura`), exibida a cada abertura do app, com a topbar
escondida (`body.sem-topbar`):

- bloco de tiles coloridos + marca `VIA DOC`, subtítulo, chip de filial/gerente;
- **Entrar** (vai para o início), **Licença de uso** (modal com o status atual e os caminhos possíveis)
  e **Configurar filial**;
- rodapé `Uso local · sem login · v12`;
- o voltar do aparelho na abertura também pede confirmação antes de fechar.

**Login/licença:** o app não tem autenticação hoje. Sem servidor, as opções honestas são PIN local
(protege do acesso casual, não dos dados), chave de licença offline (pode ser burlada) ou login com
backend (controle real, exige internet). Nada disso foi implementado sem decisão do usuário.

Artefato: `Via-Doc-Teste-E-r4-Abertura.apk` (raiz) — 1025951 bytes
SHA-256 `B959CF8932C5FB53429E1C00C62734A9CA719BEBF0BA429617E5FFA08DD14C16`.

## Quarta rodada (07/12/2026) — ajustes de campo (recebimento real)

| # | Pedido | Implementação |
|---|---|---|
| 1 | Laço e camada antes da quantidade | campos `Laço`/`Camada` no Recebimento e no Inventário; preencher os dois define `qtd = laço × camada` e mostra `Laço × camada = N volume(s) × fator = total un`; limpos ao adicionar |
| 1 | Ferramentas da logística | lista de propostas na resposta ao usuário (não implementadas) |
| 1 | Calculadora de acesso rápido | FAB 🧮 nas telas de coleta e do Controle; cortina lateral com as 4 operações, `%`, `C`, `⌫`; botões **Usar no campo** (último campo focado) e **Copiar** |
| 2 | Unidade CX pré-fixada | `Unidade de medida` abre em `CX — Caixa`, com o campo "Unidades por caixa" visível |
| 2 | Exportar em CX/UN | seletor "Exportar o total em" na revisão do recebimento (padrão CX); `.txt` sai `GTIN;total` na unidade escolhida — medido: CX `7908125208758;36`, UN `…;432` para 36 CX12 |
| 3 | Busca da descrição | `acharProduto()` unificado (produtos cadastrados + catálogo, com GTIN-13/14); `produtoPorCodigo` delega nele; no Controle a descrição também é buscada ao digitar o código |
| 3 | Fonte de vencimento e valor | no cartão do Controle: vencimento e preço em 13 px/negrito, com a cor semântica do vencimento |

Artefato: `Via-Doc-Teste-E-r3-Recebimento.apk` (raiz) — 1021855 bytes
SHA-256 `5F85B7CE2F0547607B012498D53FE0DF0CAC0637DA4CE47DF025CFA1D688EF3E`.
