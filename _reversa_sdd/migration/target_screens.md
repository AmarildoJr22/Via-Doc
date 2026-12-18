---
schemaVersion: 1
generatedAt: 2026-12-13T20:41:00-03:00
reversa:
  version: "desconhecida"
kind: target_screens
producedBy: screen-translator
mode: literal
sourcePlatform: html-legacy
targetPlatform: web-pwa
adapter: html_legacy__spa
screenCount: 21
hash: "sha256:e273fba1e02f2f778c20f66c89cc390aca302181e7e22cd77cfefb91e9c87241"
---

# Target Screens

> Especificação executável de cada tela do sistema novo, derivada do legado segundo o modo aprovado em `screen_modernization_decision.md`. Conteúdo textual preservado literalmente, salvo aprovação explícita de revisão linguística.
> Leitura primária para o codificador. Cada seção é um contrato.

## Resumo

- **Modo aplicado**: literal
- **Telas geradas**: 21
- **Adapter**: `html_legacy__spa` (mesma plataforma de renderização: WebView)
- **Tokens consumidos**: `_reversa_sdd/design-system/tokens-derived.md` (EC-17: `tokens.md` ausente)
- **Golden files**: 0 emitidos; manifest em `_reversa_sdd/screens/golden/manifest.yaml` com captura manual sugerida
- **Deviations registradas**: 4 em `screen_deviation_log.md`

> Regra do modo literal nesta migração: o legado é a fonte da verdade do markup. Cada spec referencia a função de render original e fixa o que não pode mudar (hierarquia, textos, tokens, transições). O codificador copia o markup do legado; não redesenha.

---

## Tela: abertura

**Origem**: `HTML/teste-E-controle-validade.html:5189` (`renderAbertura`)
**Modo aplicado**: literal
**Componentes do design-system**: [`metro.bg`, `metro.text`, `metro.accent`, `metro.font`]
**Pontos de interpolação**: `{{versao}}`, `{{licencaStatus}}`
**Transições de saída**: [home, licenca-modal]
**Tela crítica?**: sim (portão de licença)

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderAbertura"
spec.preserve: [logo/marca, textos literais, botões, ordem dos elementos]
spec.root:
  component: SplashPage
  children:
    - component: BrandHeader
      content: { text_ref: "renderAbertura" }
    - component: LicenseStatus
      props: { status: "{{licencaStatus}}", version: "{{versao}}" }
    - component: ButtonRow
      children:
        - component: Button
          variant: primary
          action: navigate.home
```

### Pontos de divergência aceitos

- DEV-001 (tokens derivados), DEV-002 (inventário de UI ausente), DEV-003 (golden não capturado)

---

## Tela: licenca-modal

**Origem**: `HTML/teste-E-controle-validade.html:5153` (`renderLicencaModal`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.border`, `metro.crimson`, `metro.accent`]
**Interpolação**: `{{mensagemLicenca}}`
**Transições**: [home]
**Crítica?**: sim

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderLicencaModal"
spec.preserve: [mensagem, campos de entrada, botões]
spec.root:
  component: Modal
  children:
    - component: ModalTitle
      content: { text_ref: "renderLicencaModal" }
    - component: Message
      content: { text: "{{mensagemLicenca}}" }
    - component: ButtonRow
      children:
        - component: Button
          variant: primary
          action: license.validate
        - component: Button
          variant: ghost
          action: modal.close
```

---

## Tela: home

**Origem**: `HTML/teste-E-controle-validade.html:2886` (`renderHome`)
**Modo aplicado**: literal
**Componentes**: [`metro.accent`, `metro.cobalt`, `metro.mango`, `metro.magenta`, `metro.emerald`, `metro.surface`, `metro.text`]
**Interpolações**: `{{filial}}`, `{{gerente}}`, `{{contadores}}`
**Transições**: [notas-chave, coleta-menu, catalogo, historico, cadastros-lista, validade-controle]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderHome"
spec.preserve: [grid de tiles, cores por módulo, rótulos e ícones, chip da topbar, atalhos]
spec.root:
  component: PageLayout
  children:
    - component: Topbar
      props: { filial: "{{filial}}", gerente: "{{gerente}}" }
    - component: TileGrid
      children:
        - { component: Tile, action: notas.open, tokens: [metro.cobalt] }
        - { component: Tile, action: coleta.open, tokens: [metro.mango] }
        - { component: Tile, action: catalogo.open, tokens: [metro.emerald] }
        - { component: Tile, action: historico.open, tokens: [metro.accent] }
        - { component: Tile, action: cadastro.open, tokens: [metro.surface] }
```

---

## Tela: cadastros-lista

**Origem**: `HTML/teste-E-controle-validade.html:2991` (`renderCadastros` / `renderCadastroLista`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.border`, `metro.accent`, `metro.text-2`]
**Interpolações**: `{{empresa}}`, `{{whatsapp}}`, `{{tema}}`
**Transições**: [home]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderCadastros + renderCadastroLista"
spec.preserve: [campos de filial/gerente/empresa/whatsapp, toggles de tema/som, botões de salvar/limpar/undo]
spec.root:
  component: PageLayout
  children:
    - component: Topbar
    - component: Form
      submit_event: cadastro.save
      children:
        - { component: FormField, name: filial }
        - { component: FormField, name: gerente }
        - { component: FormField, name: whatsapp, inputmode: numeric }
        - { component: Select, name: empresa }
        - { component: Toggle, name: tema }
        - { component: Toggle, name: som }
    - component: ButtonRow
      children:
        - { component: Button, variant: primary, action: cadastro.save }
        - { component: Button, variant: ghost, action: cadastro.clear }
        - { component: Button, variant: ghost, action: undo }
```

---

## Tela: notas-chave

**Origem**: `HTML/teste-E-controle-validade.html:3200` (`renderNotaChave`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.accent`, `metro.mono`, `metro.crimson`]
**Interpolações**: `{{chave}}`, `{{hintChave}}`
**Transições**: [notas-dados, scanner-drawer, foto-drawer]
**Crítica?**: sim

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderNotaChave"
spec.preserve: [stepper 3 passos, campo da chave, hint, botões Escanear/Foto, Continuar desabilitado até válida]
spec.root:
  component: WizardStep
  children:
    - component: Stepper
      props: { step: 1, total: 3 }
    - component: FormField
      name: chave
      inputmode: numeric
      validation: { length: 44, modulo11: true }
    - component: Hint
      content: { text: "{{hintChave}}" }
    - component: ButtonRow
      children:
        - { component: Button, variant: secondary, action: scanner.open }
        - { component: Button, variant: secondary, action: photo.open }
        - { component: Button, variant: primary, action: nota.next, disabled: "!chaveValida" }
```

---

## Tela: notas-dados

**Origem**: `HTML/teste-E-controle-validade.html:3235` (`renderNotaDados` / `renderBoletoCard`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.surface-2`, `metro.mono`, `metro.accent`]
**Interpolações**: `{{fornecedor}}`, `{{valorTotal}}`, `{{boletos}}`
**Transições**: [notas-revisar, notas-chave]
**Crítica?**: sim

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderNotaDados + renderBoletoCard"
spec.preserve: [campos fornecedor/valor, lista de boletos, botões de adicionar/remover boleto, usar valor/vencimento]
spec.root:
  component: WizardStep
  children:
    - component: Stepper
      props: { step: 2, total: 3 }
    - component: Form
      children:
        - { component: FormField, name: fornecedor }
        - { component: FormField, name: valorTotal, inputmode: decimal }
        - component: BoletoList
          children:
            - component: BoletoCard
              props: { linha: "", valor: "", vencimento: "" }
              actions: [boleto.use-values, boleto.remove]
        - { component: Button, variant: secondary, action: boleto.add }
    - component: ButtonRow
      children:
        - { component: Button, variant: ghost, action: nota.back }
        - { component: Button, variant: primary, action: nota.review, disabled: "!podeRevisar" }
```

---

## Tela: notas-revisar

**Origem**: `HTML/teste-E-controle-validade.html:3323` (`renderNotaRevisar` / `renderCheck`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.emerald`, `metro.crimson`, `metro.text-2`]
**Interpolações**: `{{checks}}`, `{{chave}}`, `{{valorTotal}}`
**Transições**: [notas-enviado, notas-dados]
**Crítica?**: sim

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderNotaRevisar + renderCheck"
spec.preserve: [checks individuais com ok/warn, resumo da nota, botões enviar/salvar/voltar]
spec.root:
  component: WizardStep
  children:
    - component: Stepper
      props: { step: 3, total: 3 }
    - component: CheckList
      items: "{{checks}}"
    - component: SummaryCard
      props: { chave: "{{chave}}", valorTotal: "{{valorTotal}}" }
    - component: ButtonRow
      children:
        - { component: Button, variant: ghost, action: nota.back }
        - { component: Button, variant: primary, action: nota.send }
        - { component: Button, variant: secondary, action: nota.save }
```

---

## Tela: notas-enviado

**Origem**: `HTML/teste-E-controle-validade.html:3401` (`renderNotaEnviado`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.emerald`, `metro.accent`]
**Interpolações**: `{{resultadoEnvio}}`
**Transições**: [home, historico]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderNotaEnviado"
spec.preserve: [mensagem de resultado, ações de abrir histórico/copiar mensagem/nova nota]
spec.root:
  component: ResultPage
  children:
    - component: ResultBanner
      props: { status: "{{resultadoEnvio}}" }
    - component: ButtonRow
      children:
        - { component: Button, variant: primary, action: home.open }
        - { component: Button, variant: secondary, action: historico.open }
        - { component: Button, variant: ghost, action: nota.new }
```

---

## Tela: coleta-menu

**Origem**: `HTML/teste-E-controle-validade.html:3433` (`renderColetaMenu`)
**Modo aplicado**: literal
**Componentes**: [`metro.cobalt`, `metro.mango`, `metro.magenta`, `metro.surface`]
**Interpolações**: `{{coletasAtivas}}`
**Transições**: [coleta-itens, validade-controle]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderColetaMenu"
spec.preserve: [3 tiles por tipo com cor, estado da coleta ativa, botões de retomar]
spec.root:
  component: MenuPage
  children:
    - component: Topbar
    - component: TileGrid
      children:
        - { component: Tile, action: coleta.start, type: inventario, tokens: [metro.cobalt] }
        - { component: Tile, action: coleta.start, type: devolucao, tokens: [metro.mango] }
        - { component: Tile, action: coleta.start, type: validade, tokens: [metro.magenta] }
        - { component: Tile, action: validade.controle.open, tokens: [metro.surface] }
```

---

## Tela: coleta-itens

**Origem**: `HTML/teste-E-controle-validade.html:3470` (`renderColetaWork` / `renderColetaItens`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.surface-2`, `metro.border`, `metro.mono`, `metro.accent`]
**Interpolações**: `{{itens}}`, `{{totais}}`, `{{tipoColeta}}`
**Transições**: [coleta-revisar, scanner-drawer, foto-drawer, produto-detalhe]
**Crítica?**: sim

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderColetaWork + renderColetaItens + renderListaColetaInline"
spec.preserve: [stepper, entrada de código/quantidade, botões Escanear/Foto, lista compacta/expandida, filtros, ordenação, toggles soma/compacto, totais, botão revisar]
spec.root:
  component: PageLayout
  children:
    - component: Stepper
      props: { step: 1 }
    - component: ScanInputRow
      children:
        - { component: FormField, name: codigo, inputmode: numeric }
        - { component: FormField, name: quantidade, inputmode: numeric }
        - { component: Button, variant: secondary, action: scanner.open }
        - { component: Button, variant: secondary, action: photo.open }
    - component: FilterBar
      actions: [filtro, ordem, soma.toggle, compacto.toggle]
    - component: ItemList
      items: "{{itens}}"
      item_action: produto.detail.open
    - component: TotalsBar
      props: { produtos: "{{totais.produtos}}", unidades: "{{totais.unidades}}" }
    - component: ButtonRow
      children:
        - { component: Button, variant: primary, action: coleta.review }
        - { component: Button, variant: ghost, action: coleta.pause }
```

---

## Tela: coleta-revisar

**Origem**: `HTML/teste-E-controle-validade.html:3700` (`renderColetaRevisar`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.mono`, `metro.accent`, `metro.crimson`]
**Interpolações**: `{{produtos}}`, `{{unidades}}`, `{{fornecedor}}`
**Transições**: [coleta-enviado, coleta-itens]
**Crítica?**: sim

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderColetaRevisar"
spec.preserve: [resumo de contagens, fornecedor obrigatório na devolução, botões enviar/salvar/voltar]
spec.root:
  component: PageLayout
  children:
    - component: Stepper
      props: { step: 2 }
    - component: SummaryCard
      props: { produtos: "{{produtos}}", unidades: "{{unidades}}", fornecedor: "{{fornecedor}}" }
    - component: WarningBanner
      props: { condition: "tipo === 'devolucao' && !fornecedor", text_ref: "renderColetaRevisar" }
    - component: ButtonRow
      children:
        - { component: Button, variant: ghost, action: coleta.back }
        - { component: Button, variant: primary, action: coleta.send }
        - { component: Button, variant: secondary, action: coleta.save }
```

---

## Tela: coleta-enviado

**Origem**: `HTML/teste-E-controle-validade.html:3805` (`renderColetaEnviado`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.emerald`, `metro.accent`]
**Interpolações**: `{{protocolo}}`, `{{arquivoNome}}`
**Transições**: [home, historico]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderColetaEnviado"
spec.preserve: [mensagem de sucesso, protocolo, nome do arquivo, ações abrir/ver conteúdo/compartilhar]
spec.root:
  component: ResultPage
  children:
    - component: ResultBanner
      props: { protocolo: "{{protocolo}}", arquivo: "{{arquivoNome}}" }
    - component: ButtonRow
      children:
        - { component: Button, variant: primary, action: arquivo.open }
        - { component: Button, variant: secondary, action: arquivo.view }
        - { component: Button, variant: secondary, action: arquivo.share }
        - { component: Button, variant: ghost, action: home.open }
```

---

## Tela: catalogo

**Origem**: `HTML/teste-E-controle-validade.html:3843` (`renderCatalogo`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.border`, `metro.mono`, `metro.accent`]
**Interpolações**: `{{produtos}}`, `{{busca}}`, `{{limite}}`
**Transições**: [home, produto-detalhe]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderCatalogo"
spec.preserve: [contador de produtos, importação de arquivo, busca, lista limitada a 120, carregar mais]
spec.root:
  component: ListPage
  children:
    - component: Topbar
    - component: CountLabel
      content: { text_ref: "renderCatalogo" }
    - component: FileImport
      accept: ".txt,text/plain"
      action: catalogo.import
    - component: SearchField
      value: "{{busca}}"
    - component: ProductList
      items: "{{produtos}}"
      limit: "{{limite}}"
      item_action: produto.detail.open
    - component: Button
      variant: secondary
      action: catalogo.more
```

---

## Tela: historico

**Origem**: `HTML/teste-E-controle-validade.html:3877` (`renderHistorico`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.surface-2`, `metro.accent`, `metro.text-2`]
**Interpolações**: `{{coletasSalvas}}`, `{{notasSalvas}}`, `{{abaAtiva}}`
**Transições**: [home, copiar-chave]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderHistorico"
spec.preserve: [abas Coletas/Notas com contadores, cards, botão copiar chave, estado vazio]
spec.root:
  component: ListPage
  children:
    - component: Topbar
    - component: Tabs
      props: { active: "{{abaAtiva}}", tabs: [coletas, notas] }
    - component: HistoryList
      items: "{{coletasSalvas}} | {{notasSalvas}}"
      item_actions: [copiar-chave]
```

---

## Tela: validade-controle

**Origem**: `HTML/teste-E-controle-validade.html:4903` (`renderValidadeControle` / `renderValidadeItem`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.magenta`, `metro.mango`, `metro.crimson`, `metro.emerald`]
**Interpolações**: `{{itens}}`, `{{filtro}}`, `{{busca}}`
**Transições**: [validade-form, home]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderValidadeControle + renderValidadeItem"
spec.preserve: [filtros por situação, busca, cards com dias para vencer e cor semântica, ações editar/excluir/restaurar, exportar CSV, incluir]
spec.root:
  component: ListPage
  children:
    - component: Topbar
    - component: FilterBar
      actions: [cv.filtro, cv.busca]
    - component: ValidityList
      items: "{{itens}}"
      item_actions: [cv.editar, cv.status, cv.excluir]
    - component: ButtonRow
      children:
        - { component: Button, variant: primary, action: cv.incluir }
        - { component: Button, variant: secondary, action: cv.exportar }
```

---

## Tela: validade-form

**Origem**: `HTML/teste-E-controle-validade.html:4969` (`renderValidadeForm`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.accent`, `metro.mono`, `metro.crimson`]
**Interpolações**: `{{codigo}}`, `{{descricao}}`, `{{validade}}`, `{{preco}}`, `{{qtd}}`
**Transições**: [validade-controle, scanner-drawer, foto-drawer, catalogo-drawer-cv]
**Crítica?**: sim

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderValidadeForm"
spec.preserve: [filial read-only, código, botões Escanear/Foto/Catálogo, descrição, validade, preço, quantidade, estoque, departamento, lote, fornecedor, observações, salvar/cancelar]
spec.root:
  component: Form
  submit_event: cv.save
  children:
    - { component: ReadOnlyField, label_ref: "renderValidadeForm", value: "{{filial}}" }
    - component: FormField
      name: codigo
      inputmode: numeric
      actions: [scanner.open, photo.open, catalogo.open]
    - { component: FormField, name: descricao }
    - { component: FormField, name: validade, type: date, required: true }
    - { component: FormField, name: preco, inputmode: decimal }
    - { component: FormField, name: qtd, inputmode: numeric }
    - { component: FormField, name: estoque, inputmode: numeric }
    - { component: Select, name: departamento }
    - { component: FormField, name: lote }
    - { component: FormField, name: fornecedor }
    - { component: FormField, name: obs, multiline: true }
    - component: ButtonRow
      children:
        - { component: Button, variant: primary, action: cv.save }
        - { component: Button, variant: ghost, action: cv.cancelar }
```

---

## Tela: scanner-drawer

**Origem**: `HTML/teste-E-controle-validade.html:2511` (`abrirScannerGenerico`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.border`, `metro.accent`, `metro.mono`]
**Interpolações**: `{{scanLast}}`, `{{scanCount}}`
**Transições**: [coleta-itens, validade-form]
**Crítica?**: sim

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "abrirScannerGenerico"
spec.preserve: [vídeo da câmera, painel de última leitura/contagem, botões single/multi, flash, concluir, fallback manual]
spec.root:
  component: Drawer
  children:
    - component: CameraPreview
      props: { facing: environment }
    - component: ScanPanel
      props: { last: "{{scanLast}}", count: "{{scanCount}}" }
    - component: ButtonRow
      children:
        - { component: Button, variant: secondary, action: scan.mode.single }
        - { component: Button, variant: secondary, action: scan.mode.multi }
        - { component: Button, variant: secondary, action: scan.flash }
        - { component: Button, variant: danger, action: scan.finish }
```

---

## Tela: foto-drawer

**Origem**: `HTML/teste-E-controle-validade.html:2403` (`abrirFotoGenerica`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.border`, `metro.accent`, `metro.mono`]
**Interpolações**: `{{fotoDigits}}`, `{{fotoStatus}}`
**Transições**: [coleta-itens, validade-form]
**Crítica?**: sim

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "abrirFotoGenerica"
spec.preserve: [input de arquivo com capture, preview da imagem, status de decodificação, campo de dígitos, aplicar/cancelar]
spec.root:
  component: Drawer
  children:
    - component: FileInput
      props: { accept: "image/*", capture: environment }
    - component: ImagePreview
    - component: StatusChip
      content: { text: "{{fotoStatus}}" }
    - component: FormField
      name: digits
      inputmode: numeric
      multiline: true
    - component: ButtonRow
      children:
        - { component: Button, variant: primary, action: foto.apply }
        - { component: Button, variant: ghost, action: drawer.close }
```

---

## Tela: produto-detalhe

**Origem**: `HTML/teste-E-controle-validade.html:4545` (`abrirDrawerItem`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.surface-2`, `metro.mono`, `metro.accent`]
**Interpolações**: `{{codigo}}`, `{{descricao}}`, `{{lancamentos}}`
**Transições**: [coleta-itens]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "abrirDrawerItem"
spec.preserve: [código, descrição, lista de lançamentos, editar/remover/adicionar lançamento, salvar validade]
spec.root:
  component: Drawer
  children:
    - component: ItemHeader
      props: { codigo: "{{codigo}}", descricao: "{{descricao}}" }
    - component: LaunchList
      items: "{{lancamentos}}"
      item_actions: [edit-lanc, rm-lanc]
    - component: ButtonRow
      children:
        - { component: Button, variant: secondary, action: add-lanc }
        - { component: Button, variant: primary, action: salvar-validade-item }
```

---

## Tela: catalogo-drawer-cv

**Origem**: `HTML/teste-E-controle-validade.html:5003` (`renderCvCatalogoDrawer`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.border`, `metro.accent`]
**Interpolações**: `{{produtosCatalogo}}`, `{{busca}}`
**Transições**: [validade-form]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderCvCatalogoDrawer"
spec.preserve: [busca, lista de produtos (até 80), seleção preenche código/descrição, fechar]
spec.root:
  component: Drawer
  children:
    - component: SearchField
    - component: ProductList
      items: "{{produtosCatalogo}}"
      item_action: cv.escolher
    - component: Button
      variant: ghost
      action: drawer.close
```

---

## Tela: calculadora

**Origem**: `HTML/teste-E-controle-validade.html:5266` (`renderCalculadora`)
**Modo aplicado**: literal
**Componentes**: [`metro.surface`, `metro.mono`, `metro.accent`]
**Interpolações**: `{{display}}`
**Transições**: [coleta-itens, validade-form]
**Crítica?**: não

### Especificação

```yaml
spec.kind: component-tree
spec.render_source: "renderCalculadora"
spec.preserve: [display, teclado 0-9 + operações + % + C + backspace, usar no campo, copiar]
spec.root:
  component: FloatingPanel
  children:
    - component: Display
      content: { text: "{{display}}" }
    - component: Keypad
      keys: ["7","8","9","/","4","5","6","*","1","2","3","-","0",",","=","+","%","C","⌫"]
    - component: ButtonRow
      children:
        - { component: Button, variant: secondary, action: calc.use }
        - { component: Button, variant: ghost, action: calc.copy }
```

---

## Apêndice: rastreabilidade ao inventário

| Tela do `target_screens.md` | Origem em `_reversa_sdd/ui/inventory.md` | Origem em `_reversa_sdd/screens/inventory.json` |
|---|---|---|
| abertura | ausente (EC-18) | SCR-0001 |
| licenca-modal | ausente (EC-18) | SCR-0002 |
| home | ausente (EC-18) | SCR-0003 |
| cadastros-lista | ausente (EC-18) | SCR-0004 |
| notas-chave | ausente (EC-18) | SCR-0005 |
| notas-dados | ausente (EC-18) | SCR-0006 |
| notas-revisar | ausente (EC-18) | SCR-0007 |
| notas-enviado | ausente (EC-18) | SCR-0008 |
| coleta-menu | ausente (EC-18) | SCR-0009 |
| coleta-itens | ausente (EC-18) | SCR-0010 |
| coleta-revisar | ausente (EC-18) | SCR-0011 |
| coleta-enviado | ausente (EC-18) | SCR-0012 |
| catalogo | ausente (EC-18) | SCR-0013 |
| historico | ausente (EC-18) | SCR-0014 |
| validade-controle | ausente (EC-18) | SCR-0015 |
| validade-form | ausente (EC-18) | SCR-0016 |
| scanner-drawer | ausente (EC-18) | SCR-0017 |
| foto-drawer | ausente (EC-18) | SCR-0018 |
| produto-detalhe | ausente (EC-18) | SCR-0019 |
| catalogo-drawer-cv | ausente (EC-18) | SCR-0020 |
| calculadora | ausente (EC-18) | SCR-0021 |
