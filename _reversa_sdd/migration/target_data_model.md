---
schemaVersion: 1
generatedAt: 2026-12-13T20:36:00-03:00
reversa:
  version: "desconhecida"
kind: target_data_model
producedBy: designer
hash: "sha256:b7bedb1462ed20d30114139c4ee44c9faf1203915c6b2a648fa8a4cdc630ad7a"
---

# Target Data Model

> Modelo de dados do sistema novo. Schema, relacionamentos e restrições.

## Visão geral

Não há banco relacional: o armazenamento é o `localStorage` do WebView/navegador, um único documento JSON versionado sob `viaDocumentos_v12` (mantido para preservar dados existentes). Cada aggregate é uma seção do documento; os registros salvos (histórico) são arrays. Há ainda um arquivo de backup exportável (`ViaDocumentos-backup-*.json`). Em modo de teste no navegador, o mesmo modelo vale por origem.

## Entidades de dados

| Entidade | Tabela / coleção | Aggregate dono | PK | Bounded context |
|---|---|---|---|---|
| Produto | `state.catalogo[]` | AGG-Catalogo | `codigo` | Catálogo |
| Coleta | `state.coletas[tipo]` | AGG-Coleta | `tipo` | Coletas |
| ItemColeta | `state.coletas[tipo].itens[]` | AGG-Coleta | `codigo` (+ validade no tipo validade) | Coletas |
| Lancamento | `itens[].lancamentos[]` | AGG-Coleta | índice | Coletas |
| ControleValidadeItem | `state.controleValidade[]` | AGG-ControleValidade | `id` | Coletas |
| NotaFiscal | `state.notaAtual` | AGG-NotaFiscal | singleton | Notas |
| Boleto | `state.notaAtual.boletos[]` | AGG-NotaFiscal | índice | Notas |
| ColetaSalva | `state.coletasSalvas[]` | AGG-Historico | `protocolo` | Histórico |
| NotaSalva | `state.notasSalvas[]` | AGG-Historico | `chave` + `data` | Histórico |
| Perfil | `state.perfis[]` / `state.perfilAtivo` | AGG-PerfilCadastro | `id` | Configuração |
| Empresa | `state.empresas[]` | AGG-PerfilCadastro | `id` | Configuração |
| Licenca | `state.licenca` | AGG-Licenca | singleton | Configuração |
| Preferências | `state.tema`, `state.somAtivo`, `state.historicoAba` | AGG-PerfilCadastro / Histórico | chave | Kernel |

## Schema (DDL ou equivalente)

```jsonc
// localStorage["viaDocumentos_v12"]  (documento único)
{
  "versao": 12,
  "catalogo": [{ "codigo": "7891000315507", "descricao": "..." }],
  "catalogoEhExemplo": false,
  "coletas": {
    "inventario": { "tipo": "inventario", "fornecedor": "", "observacao": "", "iniciadaEm": "...", "itens": [
      { "codigo": "789...", "descricao": "...", "tipo": "inventario", "validade": "", "lancamentos": [1, 1] }
    ]}
  },
  "coletasSalvas": [{ "protocolo": "VD-...", "data": "...", "tipo": "inventario", "fornecedor": "", "arquivoNome": "...", "linhas": 0, "produtos": 0, "unidades": 0, "autor": "...", "itens": [] }],
  "notasSalvas": [{ "numero": "", "serie": "", "fornecedor": "", "valor": 0, "parcelas": 0, "chave": "...", "data": "...", "autor": "..." }],
  "notaAtual": { "chave": "", "fornecedor": "", "valorTotal": "", "boletos": [{ "linha": "", "valor": "", "vencimento": "", "obs": "" }], "observacao": "" },
  "controleValidade": [{ "id": "cv...", "codigo": "789...", "descricao": "", "validade": "YYYY-MM-DD", "preco": 0, "qtd": 0, "estoque": 0, "departamentoId": "", "lote": "", "fornecedor": "", "obs": "", "status": "ativo", "criadoEm": "..." }],
  "perfis": [{ "id": "p...", "nome": "", "filial": "", "gerente": "", "empresaId": "", "whatsapp": "" }],
  "perfilAtivo": "p...",
  "empresas": [{ "id": "e...", "nome": "", "filiais": [] }],
  "whatsapp": "5511...",
  "tema": "dark",
  "somAtivo": true,
  "historicoAba": "coletas",
  "licenca": { "chave": "", "valida": false }
}
```

## Relacionamentos

| Origem | Destino | Cardinalidade | Integridade | Notas |
|---|---|---|---|---|
| `coletas[tipo].itens[].codigo` | `catalogo[].codigo` | N:1 | lógica (não FK) | Descrição copiada no item; item órfão é permitido (descrição vazia) |
| `coletasSalvas[].itens[]` | `catalogo[].codigo` | N:1 | snapshot | Histórico não depende do catálogo atual |
| `perfis[].empresaId` | `empresas[].id` | N:1 | lógica | Empresa inexistente → mostra "pendente" |
| `perfilAtivo` | `perfis[].id` | 1:1 | lógica | Fallback ao primeiro perfil |
| `controleValidade[].departamentoId` | `departamentos[].id` | N:1 | lógica | "Geral" quando vazio |

## Restrições

- **Unicidade**: `catalogo[].codigo`; `controleValidade[].id`; `coletasSalvas[].protocolo`; identidade lógica do item de validade `codigo|validade`.
- **Integridade referencial**: lógica, não imposta pelo armazenamento; o código valida ao exibir e faz fallback gracioso.
- **Particionamento / sharding**: não aplicável; se múltiplos perfis exigirem isolamento físico, usar subchaves por perfil (`viaDocumentos_v12:perfilId`) como opção futura.
- **Índices críticos**: nenhum persistido; a busca no histórico/catálogo opera em memória sobre os arrays já carregados (restrição Q11).

## Considerações específicas do paradigma alvo

> Seção dedicada quando o paradigma alvo é event-driven, funcional ou outro com implicação direta no modelo de dados.

- Paradigma procedural/imperativo: sem outbox, event store ou projeções. O estado é mutado e serializado inteiro.
- Migração tolerante campo a campo (v10→v11→v12): campos novos herdam default; campos inválidos são corrigidos.
- Backup por export/import do documento inteiro (BR-HUMANA-008) para sobreviver à limpeza do WebView.
- `versao` no documento é o único controle de schema; alterações futuras incrementam e mantêm a leitura antiga.

## Origem no legado

| Tabela / coleção nova | Origem no legado | Transformação |
|---|---|---|
| `viaDocumentos_v12` | mesma chave do `index.html` | preservação direta; novos campos com default |
| `perfis` / `empresas` | `EMPRESAS` fixas + campos filial/gerente/empresa | promoção para listas configuráveis (Q14/Q15) |
| `autor` em registros salvos | ausente | novo campo curto (Q11) |
| `licenca` | cópia E | novo em relação às specs |

## Notas

O volume por aparelho é pequeno (um único documento JSON; histórico pode crescer, mas é texto). A decisão de manter `localStorage` evita reescrever a persistência no oficial.
