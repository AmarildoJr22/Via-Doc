# ADR 002 — Persistência em localStorage (sem backend)

- **Status:** Aceito (retroativo)
- **Data:** 2026-11-28 (reconstruído)
- **Confiança:** 🟢 CONFIRMADO · 🟡 INFERIDO (motivação)

## Contexto

O app precisa funcionar em campo (loja), com conectividade instável, sem servidor nem banco de dados, e sem cadastro de usuários. Os dados são operacionais e pertencem ao aparelho da filial.

## Decisão

Persistir todo o estado em uma única chave de `localStorage` (`viaDocumentos_v12`), serializando o objeto `state` em JSON a cada mutação, com migração tolerante de versões anteriores (v10, v11).

## Alternativas consideradas

| Alternativa | Prós | Contras |
|-------------|------|---------|
| Backend + banco (API REST) | Multiusuário, sincronização, auditoria | Exige infra, autenticação, custo, conectividade |
| IndexedDB | Mais capacidade, consultas, assíncrono | Complexidade maior; o volume aqui é pequeno |
| Arquivos locais (File System Access) | Controle do usuário | Suporte irregular em mobile; UX pior |
| localStorage (escolhido) | Simples, síncrono, universal, suficiente para o volume | Limite ~5 MB, sem sync, sem backup, texto plano |

## Consequências

**Positivas:** zero infraestrutura; funciona offline; implementação simples; migração por mesclagem tipada protege dados antigos.
**Negativas:** dados presos ao navegador/aparelho; perda ao limpar dados; sem backup/sincronização; sem consultas eficientes; exposição em texto plano.
**Dívida:** exportar/importar backup completo; considerar IndexedDB se o catálogo/histórico crescer; nunca usar `localStorage` para dados sensíveis.
