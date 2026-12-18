# ADR 001 — Aplicação single-file em HTML puro (sem build)

- **Status:** Aceito (retroativo)
- **Data:** 2026-11-28 (reconstruído)
- **Confiança:** 🟢 CONFIRMADO (estrutura) · 🟡 INFERIDO (motivação)

## Contexto

O app precisa ser distribuído a lojas/filiais como uma versão web do aplicativo Android existente, sem infraestrutura de servidor, pipeline de build ou equipe de frontend dedicada.

## Decisão

Concentrar toda a aplicação (HTML + CSS + JavaScript) em um único arquivo `index.html`, sem frameworks, sem bundler e sem dependências locais.

## Alternativas consideradas

| Alternativa | Prós | Contras |
|-------------|------|---------|
| Framework SPA (React/Vue) com build | Componentização, ecossistema, testes | Exige toolchain, npm, pipeline; pesa para um app interno pequeno |
| Múltiplos arquivos JS/CSS separados | Organização, cache granular | Mais arquivos para hospedar/versionar; sem ganho real num app de um desenvolvedor |
| Single-file (escolhido) | Deploy = copiar 1 pasta; zero build; fácil de hospedar em qualquer HTTPS | Arquivo grande (~178 KB), sem modularização, sem tree-shaking |

## Consequências

**Positivas:** deploy trivial; funciona em qualquer host estático; fácil de auditar e versionar; ideal para PWA offline.
**Negativas:** manutenção difícil em arquivo único; sem testes automatizados; sem separação de responsabilidades; risco de regressão silenciosa ao editar.
**Dívida:** extrair módulos (ou adotar bundler) se o app crescer além de um desenvolvedor.
