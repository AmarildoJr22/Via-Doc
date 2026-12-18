# Licença de uso offline — como funciona

Implementado na cópia `HTML/teste-E-controle-validade.html` (r5) e ferramenta em
`tools/licenca/licenca.js`. A chave privada fica em `licenca/chave-privada.pem` (fora do app).

## Modelo

Assinatura digital **ECDSA P-256 / SHA-256** (criptografia assimétrica):

- Eu (quem emite) assino o conteúdo da licença com a **chave privada**. Ela nunca vai para o app.
- O app tem apenas a **chave pública** (`LIC_PUB` dentro do HTML) e só consegue **verificar**.
  Quem tiver o APK não consegue criar licenças novas.

Formato da chave:

```
VD1.<dados em base64url>.<assinatura em base64url>
```

`dados` é o JSON `{app, empresa, validade, serial, emitidaEm}` e a assinatura cobre exatamente esses bytes.

## Verificação no app

1. Separa em 3 partes; a primeira tem de ser `VD1`.
2. Decodifica os dados e a assinatura.
3. Confere `app === "via-doc"` (licença de outro app é recusada).
4. `crypto.subtle.verify` com a chave pública: se a assinatura não bater, recusa.
5. Se houver `validade`, recusa depois do último dia dela.

Status possíveis: **ATIVA**, **sem licença ativa**, **vencida em dd/mm/aaaa**, **assinatura inválida**,
**licença de outro aplicativo**, **formato inválido**.

## Emitir e conferir (na sua máquina)

```powershell
node tools\licenca\licenca.js emitir --empresa "Via Documentos" --validade 2027-12-31 --serial 001
node tools\licenca\licenca.js conferir "VD1...."
```

`chaves` gera um par novo (só use se quiser trocar a chave; depois é preciso atualizar o `LIC_PUB` no HTML).

## Onde usar

Abertura → **Licença de uso** → colar a chave → **Ativar**. A licença fica salva no aparelho e é
reverificada a cada abertura (o rodapé da abertura mostra empresa e validade).

**A licença é o portão de entrada** (desde 08/12/2026): sem licença válida o botão **Entrar** fica
bloqueado; com licença válida todas as funcionalidades ficam liberadas — sem limite de coletas,
sem bloqueio de importação ou exportação. O modo online/integrado, se vier no futuro, terá outro
modelo de licenciamento.

## Limites (importante)

- É controle **offline**: o app é do cliente e o HTML pode ser alterado para pular a checagem.
  Serve para impedir cópia casual e organizar quem tem licença, não é DRM.
- A validade depende do relógio do aparelho (adiantar a data não ajuda, atrasar prolonga).
- Hoje o bloqueio está **ativo** (`LIC_BLOQUEIA = true` em `teste-E`): sem licença válida não se entra, e
  incluir/enviar também exigem licença (a função `licencaPermite()` guarda as ações).
