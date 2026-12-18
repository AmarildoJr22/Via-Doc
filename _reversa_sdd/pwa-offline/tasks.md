# PWA / Offline — Tarefas de Implementação

## Pré-requisitos
- [ ] Host HTTPS disponível
- [ ] Assets do shell presentes na pasta

## Tarefas

- [ ] T-01, Criar `manifest.webmanifest`
  - Origem no legado: `HTML/manifest.webmanifest`
  - Critério de pronto: instalável (standalone, portrait, ícones)
  - Confiança: 🟢

- [ ] T-02, Implementar `install` do SW (cache do shell)
  - Origem no legado: `HTML/sw.js:4-6`
  - Critério de pronto: `APP_SHELL` cacheado no install
  - Confiança: 🟢

- [ ] T-03, Implementar `activate` (limpeza + claim)
  - Origem no legado: `HTML/sw.js:7-9`
  - Critério de pronto: apenas cache atual permanece
  - Confiança: 🟢

- [ ] T-04, Implementar `fetch` cache-first com fallback
  - Origem no legado: `HTML/sw.js:10-24`
  - Critério de pronto: same-origin do cache; offline cai no index
  - Confiança: 🟢

- [ ] T-05, Implementar registro condicional no app
  - Origem no legado: `HTML/index.html:4167-4176`
  - Critério de pronto: registra só em http(s) e sem `AndroidScanner`
  - Confiança: 🟢

- [ ] T-06, Vincular manifesto/ícones no HTML
  - Origem no legado: `HTML/index.html:7` + ícones
  - Critério de pronto: `<link rel=manifest>` e ícones referenciados
  - Confiança: 🟢

- [ ] T-07, Empacotar/cachear libs de leitura offline (Boletos-desc-br, JsQR, DANFE)
  - Origem no legado: substitui o `carregarZXing` via CDN (`HTML/index.html:2174-2206`)
  - Critério de pronto: leitura por foto/câmera funciona sem rede
  - Confiança: 🟢 *(revisão Q12)*

- [ ] T-08, Aviso de "nova versão disponível" + versionamento de cache
  - Origem no legado: `HTML/sw.js:2` (CACHE_NAME manual)
  - Critério de pronto: prompt aparece com SW em `waiting`; só atualiza no load/ação (sem quebrar coleta em andamento)
  - Confiança: 🟡 *(revisão Q13 — proposta)*

## Tarefas de Teste

- [ ] TT-01, App abre offline após 1ª visita
- [ ] TT-02, Novo deploy limpa cache antigo
- [ ] TT-03, Dentro do APK não registra SW
- [ ] TT-04, Requisição cross-origin não é interceptada
- [ ] TT-05, App instalável na tela inicial

## Tarefas de Migração de Dados (se aplicável)
- n/a (o SW não migra dados do app)

## Ordem Sugerida
1. T-01 (manifesto)
2. T-02..T-04 (SW)
3. T-05..T-06 (registro e vínculo)

## Lacunas Pendentes (🔴)
- Cachear ZXing para leitura por foto offline?
- Aviso de atualização de versão ao usuário?
