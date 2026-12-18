# Configuração / Empresa

## Visão Geral

Tela de cadastro que define a identidade operacional do aparelho: filial, gerente, empresa (entre 3 fixas), WhatsApp de destino, além de tema e som. Esses dados identificam todas as mensagens e o chip da topbar. 🟢

## Responsabilidades

- Capturar e persistir filial, gerente, empresa e WhatsApp. 🟢
- Selecionar a empresa entre 3 opções fixas. 🟢
- Exibir o chip (filial/gerente) na topbar com estado pendente quando incompleto. 🟢
- Alternar tema (dark/light) e som. 🟢
- Permitir desfazer alterações de cadastro. 🟢

## Regras de Negócio

- Empresas e filiais devem ser **configuráveis** (fora do código) — o legado tem 3 fixas (Empresa 1: matriz + 17 filiais; Empresa 2: matriz + 2 filiais; Empresa 3: matriz), a reimplementação deve permitir cadastro. 🟢 *(revisão Q14)*
- O aparelho deve suportar **múltiplos perfis/operadores**. 🟢 *(revisão Q15)*
- WhatsApp armazenado apenas como dígitos. 🟢
- Chip da topbar: se filial e gerente existem, mostra-os; senão marca "pendente". 🟢
- Tema persiste e atualiza `theme-color` (preto no dark, branco no light). 🟢
- Alterações de cadastro são reversíveis (undo de 1 nível). 🟢
- `limpar-cadastro` gera snapshot antes de limpar. 🟢

## Requisitos Funcionais

| ID | Requisito | Prioridade | Critério de Aceite |
|----|-----------|-----------|-------------------|
| RF-01 | Preencher filial e gerente | Must | Chip da topbar atualiza |
| RF-02 | Selecionar empresa (3 fixas) | Must | Valor persistido |
| RF-03 | Cadastrar WhatsApp de destino | Should | Número usado no envio |
| RF-04 | Alternar tema | Should | Tema aplica e persiste |
| RF-05 | Alternar som | Could | Beeps ligam/desligam |
| RF-06 | Limpar cadastro | Should | Campos esvaziados, reversível |
| RF-07 | Desfazer alteração de cadastro | Should | Restaura snapshot |
| RF-08 | Empresas/filiais configuráveis | Must | Cadastro/edição fora do código *(Q14)* |
| RF-09 | Múltiplos perfis/operadores por aparelho | Should | Troca de perfil separa dados *(Q15)* |

## Requisitos Não Funcionais

| Tipo | Requisito inferido | Evidência no código | Confiança |
|------|--------------------|---------------------|-----------|
| Usabilidade | Chip pendente sinaliza cadastro incompleto | `HTML/index.html:2577-2582` | 🟢 |
| Persistência | Cadastro salvo em `localStorage` | `HTML/index.html:3970` | 🟢 |
| Acessibilidade | `:focus-visible` e `theme-color` dinâmico | `HTML/index.html:85-88, 2571` | 🟢 |

## Critérios de Aceitação

```gherkin
Dado que estou no cadastro
Quando preencho filial e gerente
Então o chip da topbar exibe ambos e deixa de ficar pendente

Dado que seleciono uma empresa
Quando salvo
Então o valor é persistido e usado no contexto

Dado que cadastro um WhatsApp
Quando envio uma coleta
Então o link wa.me usa esse número

Dado que limpo o cadastro
Quando clico em desfazer
Então os valores anteriores são restaurados

Dado que alterno o tema
Quando recarrego o app
Então o tema escolhido persiste
```

## Prioridade (MoSCoW)

| Requisito | MoSCoW | Justificativa |
|-----------|--------|---------------|
| Filial + gerente | Must | Identidade das mensagens |
| Empresa | Must | Contexto organizacional |
| WhatsApp | Should | Destino do envio |
| Tema/som | Should | Preferências |
| Undo | Should | Recuperação |
| Limpar | Could | Manutenção |

## Rastreabilidade de Código

| Arquivo | Função / Classe | Cobertura |
|---------|-----------------|-----------|
| `HTML/index.html` | `EMPRESAS` (1488), `estadoDefault` (1545) | 🟢 |
| `HTML/index.html` | `renderCadastro` (2711), `renderTopbar` (2574), `nomeEmpresa` (2590) | 🟢 |
| `HTML/index.html` | `aplicarTema` (2569), `ACOES['toggle-tema']` (3390), `ACOES['toggle-som']` (3397) | 🟢 |
| `HTML/index.html` | `ACOES['salvar-cadastro']` (3403), `ACOES['limpar-cadastro']` (3417), `ACOES['undo']` (3424) | 🟢 |
| `HTML/index.html` | `input-filial` (3968), `change-empresa` (4055) | 🟢 |
