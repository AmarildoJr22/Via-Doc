// Testes dos validadores do app (sem dependencia, sem alterar o HTML).
// uso: node tests/validadores.test.js [arquivo.html]
// As funcoes puras sao extraidas do proprio HTML: se o HTML mudar, o teste acompanha.
const fs = require('fs');
const path = require('path');

const arquivo = process.argv[2] || path.join(__dirname, '..', 'HTML', 'teste-E-controle-validade.html');
const html = fs.readFileSync(arquivo, 'utf8');

function extrairFuncao(src, nome) {
  const i = src.indexOf('function ' + nome + '(');
  if (i < 0) throw new Error('não achei a função ' + nome);
  const j = src.indexOf('{', i);
  let nivel = 0;
  for (let k = j; k < src.length; k++) {
    const ch = src[k];
    if (ch === '{') nivel++;
    else if (ch === '}') { nivel--; if (nivel === 0) return src.slice(i, k + 1); }
  }
  throw new Error('fim da função não encontrado: ' + nome);
}

const nomes = ['soDigitos', 'modulo10', 'modulo11', 'fatorParaData', 'validarEAN13', 'validarChaveNFe',
  'padEAN13', 'validarLinha47', 'totalEntrada', 'totalColetadoEntrada'];
const fonte = nomes.map(n => extrairFuncao(html, n)).join('\n');
const api = new Function(fonte + '\nreturn {' + nomes.join(',') + '};')();

let falhas = 0, total = 0;
function ok(nome, cond, detalhe) {
  total++;
  if (cond) console.log('  ok   ' + nome);
  else { falhas++; console.log('  FALHOU ' + nome + (detalhe !== undefined ? '  -> ' + JSON.stringify(detalhe) : '')); }
}
function eq(nome, a, b) { ok(nome, a === b, { obtido: a, esperado: b }); }

console.log('validadores de ' + path.basename(arquivo));

// chave NF-e (44 digitos, DV mod 11)
eq('chave NF-e valida', api.validarChaveNFe('35201100776574002108550010006165601815565355'), true);
eq('chave NF-e com 1 digito trocado', api.validarChaveNFe('35201100776574002108550010006165601815565354'), false);
eq('chave NF-e curta', api.validarChaveNFe('123'), false);

// EAN-13
eq('EAN-13 valido', api.validarEAN13('7899558310579'), true);
eq('EAN-13 DV errado', api.validarEAN13('7899558310580'), false);
eq('EAN-13 curto completa com zeros (DV bate)', api.validarEAN13('123'), true);
eq('EAN-13 curto com DV errado', api.validarEAN13('124'), false);
eq('padEAN13 completa', api.padEAN13('123'), '0000000000123');

// linha digitavel de boleto (47)
const b = api.validarLinha47('75691314070101146180132914510014116770000408010');
eq('linha 47 ok', b.ok, true);
ok('linha 47 valor', Math.abs(b.valor - 4080.10) < 0.001, b.valor);
eq('linha 47 vencimento', b.vencimento, '2026-12-31');
eq('linha 47 truncada', api.validarLinha47('7569131407010114618013291451001411677000040801').ok, false);

// avariados ficam fora do total; so entram no "coletado"
eq('recebido ignora avariados', api.totalEntrada({qtd: 9, fator: 1, avar: 1}), 9);
eq('coletado soma avariados', api.totalColetadoEntrada({qtd: 9, fator: 1, avar: 1}), 10);
eq('caixa x fator', api.totalEntrada({qtd: 2, fator: 12, avar: 3}), 24);
eq('coletado caixa x fator', api.totalColetadoEntrada({qtd: 2, fator: 12, avar: 3}), 27);

console.log(falhas ? '\n' + falhas + ' de ' + total + ' falharam' : '\ntodos os ' + total + ' testes passaram');
process.exit(falhas ? 1 : 0);
