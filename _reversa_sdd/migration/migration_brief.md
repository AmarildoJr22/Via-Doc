---
schemaVersion: 1
generatedAt: 2026-12-13T20:18:50-03:00
reversa:
  version: "desconhecida"
kind: migration_brief
producedBy: orchestrator
hash: "sha256:3eab9be957b0af1423f8eb11ce3dc9aaa75b70b9817a3ca21655ffc37e7f1c45"
---

# Migration Brief

> Documento de critério de migração coletado em entrevista no início do `/reversa-migrate`.
> Consumido pelos seis agentes do Time de Migração. Não pergunta paradigma (responsabilidade do Paradigm Advisor) nem apetite (derivado em `paradigm_decision.md`).

## Objetivo da migração

Promover o teste aprovado (cópia E, artefato `Via-Doc-Teste-E-r8-Aviso-Catalogo.apk`) ao **Via Doc Oficial**, fora da base de testes, materializado em `HTML/indexoficial.html`, e entregar um **APK offline standalone instalável**. O aplicativo está finalizado, mas pode receber novas implementações futuramente se necessário.

## Métricas de sucesso

- `HTML/indexoficial.html` com paridade funcional com a cópia E r8 (mesmos módulos e comportamentos).
- APK oficial instala em Android 24+ e opera 100% offline (sem rede).
- APK assinado e verificado (`zipalign` e `apksigner` exit 0).
- `HTML/index.html` original preservado, com backup e SHA-256 registrados.

## Restrições

- **Prazo**: sem prazo declarado.
- **Orçamento**: nenhum custo externo; apenas ferramentas locais já instaladas.
- **Técnicas**: sem backend; WebView + assets locais; ZXing vendorizado; licença offline; sem publicação em loja.
- **Operacionais**: assinatura com keystore de **debug**; sem deploy/push; substituição do `index.html` **não** autorizada (o oficial nasce como `indexoficial.html`).

## Fatores de risco conhecidos

- Regressão funcional ao promover a cópia E r8 como oficial.
- Perda do `index.html` original (mitigado: backup + SHA-256 antes de qualquer mudança).
- Vazamento da chave privada de licença (`licenca/chave-privada.pem`).
- Diferença de comportamento entre navegador comum e WebView do APK (câmera, seletor de arquivos, WhatsApp).
- Dependência do ZXing vendorizado/wasm servido localmente.

## Stakeholders

| Nome / papel | Responsabilidade na migração |
|---|---|
| Junior | Dono, decisor e validador no aparelho |

## Stack alvo

- **Linguagem**: HTML/CSS/JavaScript (single-file).
- **Framework**: PWA manual, sem framework.
- **Banco**: `localStorage` no aparelho.
- **Mensageria** (se houver): nenhuma.
- **Infra**: Android WebView + servidor HTTP local (`AssetServer`), APK montado sem Gradle.
- **Outros componentes relevantes**: ZXing local (wasm/js), scanner nativo Camera2 + ZXing core, licença offline.

## Escopo declarado

- **Incluído**: todos os módulos da cópia E (notas, boletos, coletas, controle de validade, catálogo, histórico, PWA offline, licença, scanner/foto, compartilhamento).
- **Excluído**: cópias A–D, menu de testes, `index.html` antigo (mantido como backup; não será apagado).

## Notas livres

- O arquivo oficial será `HTML/indexoficial.html` (decisão do usuário em 13/12/2026).
- O APK oficial deve ser gerado a partir dele (build `-App` adaptado ou parâmetro novo, sem tocar no `index.html`).
- Assinatura: keystore de debug.
