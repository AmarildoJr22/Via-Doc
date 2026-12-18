# C4 — Nível 3: Componentes

> Gerado pelo **Architect** em 2026-11-28. Componentes lógicos dentro da SPA. Confiança: 🟢 CONFIRMADO.

```mermaid
C4Component
    title Via Documentos — Componentes da SPA (index.html)

    Container_Boundary(spa, "Aplicação SPA (index.html)") {
        Component(ui, "UI / Render", "render*(), iconSVG, CSS Metro", "Renderiza telas, topbar, modais, drawers, toasts")
        Component(events, "Delegação de Eventos", "handleClick/Input/Change/Keydown + ACOES", "Roteia data-act para ações")
        Component(nav, "Navegação", "getAnterior(), voltar(), state.tela", "Máquina de telas e wizards")
        Component(state, "Estado", "state, estadoDefault()", "Objeto único de estado")
        Component(persist, "Persistência", "carregarEstado/salvarEstado/salvarImediato", "localStorage + migração")
        Component(domain, "Domínio", "validarChaveNFe, validarLinha47/48, fatorParaData, somaItem", "Validações e cálculos")
        Component(messages, "Mensagens/Arquivos", "msgNota, msgDevolucao, msgValidade, conteudoArquivoCol", "Formatação de texto e .txt")
        Component(share, "Envio", "compartilharComAnexo, enviarNota, baixarArquivo, linkWhatsApp", "Web Share / wa.me / download")
        Component(scanner, "Scanner", "iniciarScanner, processarFrameScanner, carregarZXing, abrirFotoGenerica", "BarcodeDetector / ZXing / nativo")
        Component(catalog, "Catálogo", "importarCatalogo, seedExemplo, renderCatalogo", "Importação e listagem")
        Component(pwa, "PWA", "registro do SW (script final)", "Offline e instalação")
    }

    Rel(events, nav, "Navega")
    Rel(events, state, "Muta")
    Rel(events, domain, "Valida/calcula")
    Rel(events, scanner, "Aciona")
    Rel(events, share, "Envia")
    Rel(events, catalog, "Importa")
    Rel(ui, state, "Lê")
    Rel(state, persist, "Serializa")
    Rel(messages, domain, "Usa extração/formatadores")
    Rel(share, messages, "Usa textos/arquivos")
    Rel(pwa, ui, "Serve app shell")
```

**Responsabilidades por componente:**

| Componente | Responsabilidade | Principais símbolos |
|------------|------------------|---------------------|
| UI/Render | Desenhar telas e feedback | `render`, `renderHome`, `renderNotas`, `renderColeta*`, `toast`, `abrirModal`, `abrirDrawer` |
| Eventos | Traduzir `data-act` em ações | `ACOES` (67), `handleClick`, `handleInput`, `handleChange`, `handleKeydown` |
| Navegação | Controlar tela/passos | `getAnterior`, `voltar`, `state.tela`, `notaStep`, `coletaStep` |
| Estado | Fonte única de verdade | `state`, `estadoDefault` |
| Persistência | Salvar/carregar/migrar | `carregarEstado`, `salvarEstado`, `salvarImediato` |
| Domínio | Regras e cálculos | `validarChaveNFe`, `validarCodigoBarrasBoleto`, `validarLinha47/48`, `fatorParaData`, `somaItem`, `unidadesCol` |
| Mensagens | Texto/arquivo de saída | `msgNota`, `msgDevolucao`, `msgValidade`, `conteudoArquivoCol`, `nomeArquivoColeta`, `gerarProtocolo` |
| Envio | Entregar ao destino | `compartilharComAnexo`, `enviarNota`, `planoB`, `baixarArquivo`, `linkWhatsApp` |
| Scanner | Ler códigos | `iniciarScanner`, `processarFrameScanner`, `pararScanner`, `alternarFlashScanner`, `carregarZXing`, `decodificarFotoBarcode`, `abrirFotoGenerica` |
| Catálogo | Manter produtos | `importarCatalogo`, `seedExemplo`, `catalogoExemplo`, `renderCatalogo` |
| PWA | Offline/instalação | registro do SW, `sw.js` |
