# Permissões e Papéis — Via Documentos Metro Edition

> Gerado pelo **Detective** em 2026-11-28. Nível: **detalhado**. Confiança: 🟢 CONFIRMADO.

## Resultado: não há RBAC/ACL no sistema

O sistema **não implementa autenticação, papéis ou controle de acesso**. Não há login, sessão, token, perfil de usuário nem verificação de autorização em nenhuma função. Todo o controle é local ao dispositivo.

| Aspecto | Situação | Evidência |
|---------|----------|-----------|
| Autenticação | Ausente | Nenhuma tela/função de login em `index.html` |
| Papéis de usuário | Ausente (apenas campos descritivos `gerente`, `filial`, `empresa`) | `estadoDefault()` (1545) |
| Autorização por funcionalidade | Ausente | Todas as `ACOES` executam sem checagem de identidade |
| Isolamento de dados | Por aparelho/navegador | Persistência em `localStorage` (não compartilhado) |
| Proteção de dados sensíveis | Nenhuma | Estado serializado em texto plano no `localStorage` |

## Papel implícito

Embora não haja RBAC, o modelo de uso pressupõe **um único ator**: o **gerente da filial**, dono do aparelho.

| Campo | Onde aparece | Efeito |
|-------|--------------|--------|
| `filial` | Chip da topbar, mensagens enviadas | Identifica a origem dos registros |
| `gerente` | Chip da topbar, assinatura das mensagens | Responsável nominal |
| `empresa` | Seleção fixa entre 3 empresas | Contexto organizacional |
| `whatsapp` | Destino do deep link `wa.me` | Rota de envio |

## Matriz de acesso (efetiva)

| Recurso | Acesso | Observação |
|---------|--------|------------|
| Notas fiscais (criar/editar/enviar) | Total | Sem restrição |
| Coletas (criar/editar/salvar/enviar) | Total | Sem restrição |
| Catálogo (importar/remover) | Total | Sem restrição |
| Histórico (ver/excluir) | Total | Sem restrição |
| Cadastro (filial/gerente/empresa/whatsapp) | Total | Sem restrição |
| Dados de outros aparelhos | Inacessível | Não há sincronização |

## Riscos e lacunas (🔴)

| # | Risco | Impacto |
|---|-------|---------|
| P-1 | Qualquer pessoa com o aparelho desbloqueado opera o app integralmente. | Fraude/alteração de registros. |
| P-2 | Dados em texto plano no `localStorage`. | Exposição em aparelho compartilhado/roubado. |
| P-3 | Sem trilha de auditoria (quem fez o quê). | Impossível rastrear autoria de alterações. |
| P-4 | Exclusões no histórico são definitivas. | Perda de registros sem rastro. |
| P-5 | Sem backup automático. | Limpar dados do navegador apaga tudo. |

> 🟡 Inferido: o modelo parece intencional para uso interno simples por gerente de confiança, não por omissão de segurança.
