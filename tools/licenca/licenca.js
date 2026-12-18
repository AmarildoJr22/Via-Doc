// Ferramenta de licenca offline do Via Documentos (nao vai para o APK).
//
//   node tools/licenca/licenca.js chaves
//   node tools/licenca/licenca.js emitir --empresa "Via Documentos" --validade 2027-12-31 [--serial 001]
//   node tools/licenca/licenca.js conferir "VD1...."
//
// A chave privada fica em licenca/chave-privada.pem (fora do HTML e do APK).
// O app so tem a chave publica e consegue VERIFICAR a assinatura, nunca gerar uma licenca.
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const RAIZ = path.join(__dirname, '..', '..');
const PRIVADA = path.join(RAIZ, 'licenca', 'chave-privada.pem');
const PUBLICADA = path.join(RAIZ, 'licenca', 'chave-publica.txt');
const APP = 'via-doc';

function b64url(buf) {
  return Buffer.from(buf).toString('base64').replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}
function deB64url(txt) {
  let s = String(txt).replace(/-/g, '+').replace(/_/g, '/');
  while (s.length % 4) s += '=';
  return Buffer.from(s, 'base64');
}

function chaves() {
  const { publicKey, privateKey } = crypto.generateKeyPairSync('ec', { namedCurve: 'prime256v1' });
  const spki = publicKey.export({ type: 'spki', format: 'der' });
  fs.mkdirSync(path.dirname(PRIVADA), { recursive: true });
  fs.writeFileSync(PRIVADA, privateKey.export({ type: 'pkcs8', format: 'pem' }));
  fs.writeFileSync(PUBLICADA, b64url(spki) + '\n');
  console.log('chave privada: ' + PRIVADA);
  console.log('chave publica: ' + b64url(spki));
}

function emitir(args) {
  const op = {};
  for (let i = 0; i < args.length; i += 2) if (args[i].startsWith('--')) op[args[i].slice(2)] = args[i + 1];
  if (!op.empresa) throw new Error('informe --empresa');
  const dados = { app: APP, empresa: op.empresa, validade: op.validade || '', serial: op.serial || '', emitidaEm: new Date().toISOString().slice(0, 10) };
  const corpo = b64url(Buffer.from(JSON.stringify(dados), 'utf8'));
  const pem = fs.readFileSync(PRIVADA, 'utf8');
  const assinatura = crypto.sign('sha256', deB64url(corpo), { key: crypto.createPrivateKey(pem), dsaEncoding: 'ieee-p1363' });
  const chave = 'VD1.' + corpo + '.' + b64url(assinatura);
  console.log(chave);
}

function conferir(chave) {
  const partes = String(chave || '').trim().split('.');
  if (partes.length !== 3 || partes[0] !== 'VD1') return console.log('formato invalido');
  const dados = deB64url(partes[1]);
  const sig = deB64url(partes[2]);
  const pub = fs.readFileSync(PUBLICADA, 'utf8').trim();
  const chavePublica = crypto.createPublicKey({ key: deB64url(pub), format: 'der', type: 'spki' });
  const ok = crypto.verify('sha256', dados, { key: chavePublica, dsaEncoding: 'ieee-p1363' }, sig);
  console.log((ok ? 'ASSINATURA OK' : 'ASSINATURA INVALIDA') + ' · ' + dados.toString('utf8'));
}

const [cmd, ...resto] = process.argv.slice(2);
if (cmd === 'chaves') chaves();
else if (cmd === 'emitir') emitir(resto);
else if (cmd === 'conferir') conferir(resto[0]);
else console.log('uso: chaves | emitir --empresa NOME --validade AAAA-MM-DD | conferir CHAVE');
