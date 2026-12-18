# Análise Técnica Consolidada (Code Analysis) — Via Documentos Metro Edition

> Gerado pelo **Archaeologist** em 2026-11-28. Nível: **detalhado**. Confiança: 🟢 CONFIRMADO.

## 1. Visão Arquitetural e Organização de Código

O sistema é uma aplicação SPA (Single Page Application) monolítica contida inteiramente em `HTML/index.html` (~178 KB). 
- **Padrão de Projeto:** Módulos lógicos organizados por funções IIFE (Immediately Invoked Function Expression) com escopo fechado, sem dependência de frameworks externos (React/Vue/Angular), utilizando manipulação direta do DOM via seletores nativos e renderização baseada em templates de strings HTML.
- **Estilização:** CSS moderno embutido utilizando custom properties (`:root`) para implementar o Design System "Metro / Windows Phone 8" (flat design, cores sólidas primárias e de accent do Windows, sem sombras ou gradientes, transições suaves, suporte a temas `dark` e `light`).
- **Ponto de Entrada e Boot:** O script principal executa a função auto-invocada (`(function(){ 'use strict'; ... })()`), que inicializa o estado, carrega o `localStorage`, aplica o tema, registra os ouvintes globais de eventos (`click`, `input`, `change`, `keydown`) por delegação e dispara a renderização inicial (`render()`).

---

## 2. Análise Detalhada por Módulo

### 2.1. Módulo: `notas-fiscais`
Responsável pela coleta guiada em 3 passos (Wizard) de notas fiscais eletrônicas e seus boletos bancários associados.
- **Passo 1 (Chave NFe):** Entrada de chave de acesso de 44 dígitos. Validação matemática via dígito verificador módulo 11 adaptado para NFe (`validarChaveNFe`). Extração automática de metadados da chave (UF, AAMM, CNPJ, Modelo, Série, Número, Tipo de Emissão, Código Numérico) (`extrairChaveNFe`).
- **Passo 2 (Dados e Boletos):** Entrada de fornecedor, valor total e múltiplos boletos associados. Cada boleto possui linha digitável, valor e data de vencimento. Validação de linha digitável de boleto bancário (`validarCodigoBarrasBoleto`) com cálculo do fator de vencimento (`fatorParaData` / base fixa 07/10/1997).
- **Passo 3 (Revisão e Envio):** Exibição resumida, validação de completude (`podeIrRevisarNota`) e disparo para WhatsApp (`enviarNota` / `compartilhamentoComAnexo`) ou salvamento no histórico local.

### 2.2. Módulo: `coletas`
Gerencia três tipos de apontamento de estoque (`inventario`, `devolucao`, `validade`), definidos em `TIPOS_ITEM`.
- **Tipos suportados:**
  - `inventario` (Cobalt): contagem física de estoque.
  - `devolucao` (Mango): retorno de mercadoria ao fornecedor.
  - `validade` (Magenta): conferência de produtos com data de validade obrigatória.
- **Fluxo de Coleta:** Wizard de escaneamento/inserção de código (13 dígitos EAN ou digitação), busca no catálogo local, abertura de modal de quantidade (`abrirModalQtd`) com suporte a múltiplos lançamentos por item e soma automática (`somaItem`).
- **Filtros e Ordenação:** Filtragem por texto (`filtrarItens`), ordenação por ordem de coleta, alfabética ou quantidade (`ordenarItens`), e visualização compacta/expandida.

### 2.3. Módulo: `catalogo-produtos`
- **Seed de Exemplo:** `seedExemplo()` fornece um catálogo inicial para testes imediatos.
- **Importação de Catálogo:** Suporte a upload de arquivo de texto (`importarCatalogo`, codificação `ISO-8859-1`) onde cada linha contém um código EAN de 13 dígitos seguido da descrição do produto. Validação rigorosa por regex (`/^\d{13}$/`).
- **Busca e Limite:** Gerenciamento de busca reativa e limite de renderização (`catalogoLimite`) para performance em dispositivos móveis.

### 2.4. Módulo: `scanner-codigos`
Mecanismo robusto de captura de códigos de barras com tripla estratégia:
1. **BarcodeDetector API nativa:** Verificação de suporte (`'BarcodeDetector' in window`), abertura de stream de vídeo (`navigator.mediaDevices.getUserMedia`), suporte a flash (`alternarFlashScanner`) e detecção contínua por `requestAnimationFrame`.
2. **ZXing-WASM (Foto de arquivo):** Carregamento assíncrono sob demanda via CDN (`carregarZXing` com fallback `jsdelivr` → `unpkg`), processamento de arquivos de imagem capturados por input file com `capture="environment"`, chamando `lib.readBarcodes`.
3. **Ponte Nativa Android (`window.ViaNativeScanner`):** Callback seguro injetado pelo WebView do aplicativo nativo Android (APK), desativando o service worker e delegando o scan para o hardware nativo do dispositivo.

### 2.5. Módulo: `historico-e-persistencia`
- **Chave de Armazenamento:** `viaDocumentos_v12` no `localStorage`, com rotina de migração retrocompatível de `viaDocumentos_v11` e `v10`.
- **Serialização e Sanitização:** Salvamento automático a cada alteração (`salvarEstado`, `salvarImediato`) e proteção contra falhas de quota.
- **Service Worker (`sw.js`):** Cache-first strategy para o App Shell (`./`, `index.html`, `manifest.webmanifest`, ícones), permitindo funcionamento offline após a primeira carga.
- **Tratamento de Falhas (`mostrarPainelDeFalha`):** Captura global de exceções e erros de inicialização, oferecendo botão para recarregar ou restaurar dados de exemplo limpando o storage.

---

## 3. Matriz de Algoritmos Críticos

| Algoritmo / Validação | Função Responsável | Complexidade / Lógica |
|-----------------------|--------------------|------------------------|
| Dígito Verificador NFe | `validarChaveNFe` | Pesos cíclicos de 2 a 9 da direita para a esquerda, módulo 11. |
| Linha Digitável de Boleto | `validarCodigoBarrasBoleto` | Verificação de DV por módulo 10 e 11 conforme padrão FEBRABAN. |
| Fator de Vencimento | `fatorParaData` | Adição de dias a partir da data base `2022-05-29` (reset FEBRABAN). |
| Decodificação de Foto | `decodificarFotoBarcode` | Promessa wrapper em torno do WebAssembly `zxing-wasm`. |
| Importação de Catálogo | `importarCatalogo` | Parser de linhas com split por quebra de linha e slice de 13 caracteres EAN. |
