# Teste D — alterações 1–5 (plano e registro)

**Gate:** G2 aprovado pelo usuário em 05/12/2026 (decisões 1–4 abaixo). Alteração 6 (Controle de
Validade) fica para uma segunda rodada.
**Base:** `HTML/teste-D-alteracoes-1-5.html` = cópia de `HTML/index.html` (é a única com o módulo
Recebimento) + as alterações. `index.html`, `teste-A`, `teste-B` e `teste-C` não são tocados.

## Decisões fechadas com o usuário

1. **Arquivo alvo:** cópia nova `teste-D`.
2. **Excel (alteração 6):** CSV.
3. **Notificação de validade:** só dentro do app nesta rodada (sem notificação Android nativa).
4. **Escopo:** alterações 1–5 agora; redesenho do Validade depois.
5. **Departamento** (alteração 6): lista de departamentos cadastrados.
6. **Status do Validade** (alteração 6): referência `study/web-validade` em
   `D:\Projetos\APK\software-engineering-master-agent\Projeto Via Doc\study\web-validade`.

## Referência nominal do ESCANEAR

> **`ESCANEAR-PRODUTO-INVENTARIO`**

É a ação `ACOES['abrir-scanner']` → `abrirScannerGenerico({ formats:['ean_13','ean_8','upc_a','upc_e',
'code_128','code_39','itf'], onDetect ... })`. Pedir assim em outros módulos.

## O que mudou

| # | Alteração | Implementação |
|---|---|---|
| 1 | ESCANEAR do Recebimento = Inventário | removido o desvio `allowMultiple:!receb` e o `onMultiDetect` condicional; agora é o mesmo caminho (leitor do HTML/ZXing) |
| 2 / 2.1 | Avariados e peso informativos | `totalEntrada()` = `qtd × fator` (sem avariados); novo `totalColetadoEntrada()` = recebido + avariados, só para exibição; `.txt` grava o recebido (10 coletados → 9 no arquivo); peso nunca entra no total |
| 2.1 | Edição | no drawer do item, cada entrada tem campos Qtd / Avar. / Peso editáveis com Salvar e Remover |
| 2.2 | Relatório | bloco por item com GTIN, descrição, validade, Recebido, Coletado, Avarias, Peso + linha TOTAIS; tabela geral com fonte maior |
| 3 | Boletos | botão "Usar valor e venc." removido; valor e vencimento são extraídos da linha digitável ao digitar (campos seguem editáveis); Copiar ao lado de Foto; VOLTAR duplicado removido e Revisar ocupa a linha |
| 3.1 | Revisar NF | chave em blocos de 4 dígitos a 13,5px; linha digitável em linha única (nowrap, rolagem horizontal) logo abaixo de valor e vencimento |
| 3.2 | Mensagem WhatsApp | formato exato pedido (cabeçalho 📄, NF-e com "série", boletos numerados com valor/venc na linha de baixo, rodapé com data e hora); VOLTAR duplicado removido |
| 4 | Catálogo | `.li-cod` 11px → 13,5px/700 (min-width 112px) |
| 5 | Voltar na tela inicial | armadilha de histórico + modal "Tem certeza que deseja fechar o aplicativo?"; no APK o botão Fechar chama `ViaApp.sair()` (ponte nova em `MainActivity`), no navegador cai em `window.close()` |

## Evidência (emulador Android 37)

- Recebimento, formulário: `Recebido: 9 un · 1 avariado(s) · coletado 10`.
- Drawer: `1 entrada(s) · Recebido: 9 un · Coletado: 10 un · Avarias: 1 · Peso: 12,350 kg` + edição.
- Após editar (avar 2, peso 10,5): `Recebido: 9 un · Coletado: 11 un · Avarias: 2 · Peso: 10,500 kg`.
- Relatório: `... Recebido 9 Coletado 11 Avarias 2 Peso 10,500 kg ... TOTAIS Recebido 9 · Coletado 11 · Avarias 2 · Peso 10,500 kg`.
- `.txt`: `7908125208758;9` (avariados fora).
- ESCANEAR no Recebimento: log `produto: leitor do HTML (camera do WebView)` (antes ia para o nativo).
- Catálogo: `.li-cod` `font=13.5px peso=700 minw=112px`.
- Boletos: linha colada → `valor=4080,10 venc=2026-12-31`; sem o botão "Usar valor e venc.".
- Mensagem gerada:
  `📄 *NOTA FISCAL — VIA DOCUMENTOS* … *NF-e:* 616560 / série 001 … 1. 7569…8010 ⏎ — R$ 4.080,10 — Venc: 31/12/2026 …`
- Chave no recibo: `3520 1100 7765 7400 2108 5500 1000 6165 6018 1556 5355` a 13,5px; linha digitável nowrap 10,5px.
- Voltar na home: modal com a pergunta; Cancelar fecha; em outra tela o voltar navega normalmente.

## Pendências

- Testar no celular (impressora/câmera reais) e validar o fechar do app no aparelho.
- Alteração 6 (Controle de Validade) — próxima rodada.

## Artefato

**Aprovado pelo usuário no celular em 06/12/2026.**

`Via-Doc-Teste-D-r3.apk` (raiz, 06/12/2026) — 960190 bytes
SHA-256 `6F41A811EDB335A5DC6BF0144CECDAB91B8CFC436F592DD31E764873852D8B4A`
Versões anteriores: `Via-Doc-Teste-D-r2.apk` (`64D6C242…`) e `Via-Doc-Teste-D-Alteracoes-1-5.apk`
(`1E7A7AD4…`). O selo no rodapé diz a versão: `TESTE D · ajustes 1-6 · r3 · 06/12/2026`.
Assinado com a keystore de debug. Prints em `_reversa_sdd/teste-d/evidencias/` (01–14).

## Terceira rodada (06/12/2026)

| # | Alteração | Implementação |
|---|---|---|
| 1 | ESCANEAR/FOTO longe do CÓDIGO | os botões foram para logo abaixo do campo Código (14px), antes de quantidade; visíveis na primeira tela |
| 2 | Espaçamento da prévia | uma linha em branco entre um produto e outro na mensagem do recebimento (`1. código — descrição · venc` / `Recebido: …`), igual ao formato pedido |
| 2 | Prévia em todo módulo com WhatsApp | `zapPreviewHTML()` compartilhado: recebimento, devolução, inventário e a revisão da nota fiscal |
| 2 | Inventário no WhatsApp | `msgInventario()` + botão Enviar no WhatsApp (compartilha o .txt) mantendo o Confirmar e arquivar |
| 3 | Gerar imagem | removido o botão, a ação e a função |

Evidência: `distancia codigo->scanner=14px | visivel=true`; mensagem
`…1. 7899558310579 — SEM DESCRIÇÃO · venc: 31/12/2026⏎Recebido: 9 un · Coletado: 10 un · Avarias: 1⏎⏎*Total recebido:* 14 un…`;
inventário com `previa=true | enviar=true | arquivar=true`; "Gerar imagem presente? false".

## Segunda rodada (05/12/2026) — Notas/Boletos, Recebimento e compartilhamento

| # | Alteração | Implementação |
|---|---|---|
| 1 | Fornecedor da nota | botão "Buscar fornecedor cadastrado" abre a lista de `state.fornecedores`; o campo continua editável |
| 2 | Valor/vencimento não extraídos | `derivarBoleto()` roda ao digitar a linha **e ao renderizar o cartão** (cobre o caso de escanear/fotografar, que não dispara `input`) |
| 3 | Observação do boleto | campo próprio por parcela (`b.obs`), ex. "Boleto possui desconto comercial de 2%", entra na mensagem como `— Obs.: ...` |
| 4 | Revisar sem valor/venc | `podeIrRevisarNota()` exige valor > 0 e vencimento em cada parcela; o botão Revisar atualiza na hora; aviso no cartão |
| 5 | Relatório | `VENCIMENTO:` em destaque (rótulo 12px, data 15px negrito); linha digitável a 13px em formato bancário (`75691.31407 01011.461801 ...`) numa linha com rolagem |
| 6 | Recebimento no WhatsApp | `msgRecebimento()` + botões "Enviar no WhatsApp", "Gerar imagem" (canvas → PNG no modal) e "Confirmar e arquivar" |
| obs | Compartilhar | passa a compartilhar o **arquivo .txt** salvo (`content://`) via `ViaArquivo.compartilhar(uri, texto, assunto)`; o texto vai junto como mensagem. Fallback para o compartilhamento antigo fora do APK |

Evidência: fornecedor `AMERICANAS` selecionado da lista; ao limpar valor o botão Revisar fica `disabled=true` e volta com o valor; mensagem com `— Obs.: Boleto possui desconto comercial de 2%`;
relatório com `VENCIMENTO: 31/12/2026` (b 15px) e linha `75691.31407 01011.461801 32914.510014 1 16770000408010` (13px nowrap);
recebimento com os três botões e imagem PNG gerada; compartilhar abriu o `ChooserActivity` do Android com o arquivo.

Não implementado: PDF (exigiria biblioteca externa) e notificação nativa.
