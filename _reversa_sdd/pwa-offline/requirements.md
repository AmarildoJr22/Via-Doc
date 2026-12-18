# PWA / Offline

## Visão Geral

Empacota o app como PWA instalável e offline: manifesto (`standalone`, portrait) e service worker que serve o app shell do cache (cache-first), permitindo abrir sem rede após a primeira visita. 🟢

## Responsabilidades

- Declarar o manifesto de instalação (nome, ícones, display). 🟢
- Registrar o service worker quando aplicável. 🟢
- Cachear o app shell e servir offline. 🟢
- Limpar caches antigos na ativação. 🟢
- Ignorar o SW quando dentro do APK (`AndroidScanner`). 🟢

## Regras de Negócio

- SW registrado apenas se `'serviceWorker' in navigator`, protocolo `http(s)` e **sem** `window.AndroidScanner`. 🟢
- App shell cacheado: `./`, `index.html`, `manifest.webmanifest`, `icon-192.png`, `icon-512.png`. 🟢
- Estratégia **cache-first** para GET same-origin; requisições cross-origin são ignoradas. 🟢
- Falha de rede cai no `index.html` cacheado (fallback SPA). 🟢
- Cache nomeado `via-documentos-metro-shell-v1`; caches antigos são deletados na ativação. 🟢
- As bibliotecas de leitura (Boletos-desc-br, JsQR, DANFE) devem ser **empacotadas localmente** para funcionar offline (substitui-se a dependência de CDN). 🟢 *(revisão Q12)*
- Deve haver **aviso de "nova versão disponível"** e política de invalidação de cache (versão em `CACHE_NAME` + prompt de atualização). 🟡 *(revisão Q13 — proposta do Revisor)*
- As fotos usadas na leitura vão para uma **pasta temporária** (não à galeria). 🟢 *(revisão Q12)*

## Requisitos Funcionais

| ID | Requisito | Prioridade | Critério de Aceite |
|----|-----------|-----------|-------------------|
| RF-01 | Registrar service worker | Must | SW ativo fora do APK em HTTPS |
| RF-02 | Cachear app shell | Must | App abre offline |
| RF-03 | Servir cache-first same-origin | Must | Assets vêm do cache; rede atualiza |
| RF-04 | Fallback offline para `index.html` | Should | Navegação offline cai no shell |
| RF-05 | Limpar caches antigos | Should | Apenas o cache atual permanece |
| RF-06 | Manifesto de instalação | Must | App instalável na tela inicial |
| RF-07 | Cachear libs de leitura para uso offline | Must | Boletos-desc-br/JsQR/DANFE disponíveis sem rede *(Q12)* |
| RF-08 | Aviso de "nova versão disponível" | Should | Prompt ao detectar novo SW aguardando *(Q13)* |

## Requisitos Não Funcionais

| Tipo | Requisito inferido | Evidência no código | Confiança |
|------|--------------------|---------------------|-----------|
| Disponibilidade | Abre sem rede após 1ª visita | `HTML/sw.js:4-9` | 🟢 |
| Performance | Resposta imediata via cache | `HTML/sw.js:15-16` | 🟢 |
| Segurança | Exige contexto seguro (HTTPS) | `HTML/index.html:4169` | 🟢 |
| Escalabilidade | Cache same-origin apenas | `HTML/sw.js:13-14` | 🟢 |

## Critérios de Aceitação

```gherkin
Dado que hospedo a pasta em HTTPS
Quando carrego o app
Então o service worker é registrado

Dado que o app foi carregado uma vez
Quando perco a conexão
Então o app abre offline a partir do cache

Dado que estou dentro do APK
Quando o app carrega
Então o service worker NÃO é registrado

Dado uma requisição GET de outro domínio
Quando o fetch passa pelo SW
Então ela não é interceptada

Dado um novo deploy do shell
Quando o SW ativa
Então o cache antigo é removido
```

## Prioridade (MoSCoW)

| Requisito | MoSCoW | Justificativa |
|-----------|--------|---------------|
| Cache do shell + offline | Must | Requisito central do uso em loja |
| Registro condicional | Must | Evita conflito com APK |
| Manifesto | Must | Instalação |
| Fallback SPA | Should | Navegação robusta |
| Limpeza de cache | Should | Higiene de versões |

## Rastreabilidade de Código

| Arquivo | Função / Classe | Cobertura |
|---------|-----------------|-----------|
| `HTML/sw.js` | `install`/`activate`/`fetch` | 🟢 |
| `HTML/manifest.webmanifest` | Manifesto PWA | 🟢 |
| `HTML/index.html` | Registro do SW (final do arquivo, 4167-4176) | 🟢 |
