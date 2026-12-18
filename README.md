# Via Documentos

App de documentos/coletas para uso fiscal e de estoque: Notas Fiscais e Boletos, Coleta de Produtos
(Inventário, Devolução, Validade, Recebimento), Controle de Validade, Catálogo, Histórico,
Cadastros e Licença de uso.

Feito para funcionar **offline**: um único arquivo HTML rodando dentro de um WebView (APK próprio),
sem servidor e sem internet, com os dados no aparelho (`localStorage`).

## Estrutura

| Caminho | O que é |
|---|---|
| `HTML/index.html` | app em desenvolvimento |
| `HTML/teste-*.html` | cópias de teste (A–E) de cada rodada aprovada |
| `HTML/vendor/` | bibliotecas locais (ZXing, boletos-desc-br, jsQR) |
| `HTML/apk-wrapper/` | invólucro Android (Java, manifest, `build.ps1` sem Gradle) |
| `tests/` | testes em Node sem dependência |
| `tools/licenca/` | ferramenta que emite/conferir a chave de licença |
| `licenca/` | chave pública + explicação (a privada não vai para o repositório) |
| `sql/` | esquema do banco para a fase online |
| `_reversa_sdd/` | documentação de engenharia reversa e planos por rodada |
| `RETOMAR.md` | estado atual do projeto, artefatos aceitos e pendências |

## Rodar

- **App no navegador:** abra `HTML/teste-E-controle-validade.html` no Chrome/Edge.
- **Testes:** `node tests/validadores.test.js`
- **APK de teste:** `powershell -NoProfile -ExecutionPolicy Bypass -File HTML\apk-wrapper\build.ps1`
- **APK sem depuração:** o mesmo comando com `-Release`
- **Licença:** `node tools\licenca\licenca.js emitir --empresa "Via Documentos" --validade 2027-12-31`
  (veja `licenca/COMO-FUNCIONA.md`)

Requisitos do build: Android SDK (build-tools 36, plataforma 37), JDK 17+ e PowerShell.

## Fase online (em preparação)

- Banco: **Supabase** (PostgreSQL). Esquema em `sql/` (`001-esquema-inicial.sql`,
  `002-supabase-rls.sql` com RLS por empresa).
- Hospedagem da interface: **Cloudflare** (Pages, estático). Variáveis de ambiente do Supabase
  ficam no painel do Cloudflare, nunca no repositório (modelo em `.env.example`).
- O APK continua offline-first; a sincronização com o banco entra nas próximas rodadas.

## Segredos

Nunca comitar: `licenca/chave-privada.pem`, keystores e APKs (use Releases).
O `.gitignore` já cobre esses arquivos.

## Uso

Projeto privado da Via Documentos. Sem licença de uso válida o app não abre
(`licenca/COMO-FUNCIONA.md`).
