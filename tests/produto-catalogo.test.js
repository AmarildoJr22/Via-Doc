// Teste do aviso "Produto não cadastrado" (sem dependencia, sem alterar o HTML).
// uso: node tests/produto-catalogo.test.js [arquivo.html]
// A funcao pura e extraida do proprio HTML: se o HTML mudar, o teste acompanha.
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

const nomes = ['soDigitos', 'padEAN13', 'produtoNoCatalogo'];
const fonte = nomes.map(n => extrairFuncao(html, n)).join('\n');
function apiCom(catalogo) {
  return new Function('state', fonte + '\nreturn {produtoNoCatalogo};')({ catalogo });
}

let falhas = 0, total = 0;
function eq(nome, a, b) {
  total++;
  if (a === b) console.log('  ok   ' + nome);
  else { falhas++; console.log('  FALHOU ' + nome + '  -> ' + JSON.stringify({ obtido: a, esperado: b })); }
}

console.log('aviso de catálogo de ' + path.basename(arquivo));

eq('catálogo vazio', apiCom([]).produtoNoCatalogo('7891000315507'), false);
eq('código exato no catálogo', apiCom([{ codigo: '7891000315507' }]).produtoNoCatalogo('7891000315507'), true);
eq('código com formatação', apiCom([{ codigo: '7891000315507' }]).produtoNoCatalogo('789-1000-315507'), true);
eq('código curto no catálogo', apiCom([{ codigo: '123' }]).produtoNoCatalogo('123'), true);
eq('código curto completa com zeros', apiCom([{ codigo: '0000000000123' }]).produtoNoCatalogo('123'), true);
eq('outro código', apiCom([{ codigo: '7891000315507' }]).produtoNoCatalogo('7891000315508'), false);
eq('sem dígitos', apiCom([{ codigo: '7891000315507' }]).produtoNoCatalogo('abc'), false);

console.log(falhas ? '\n' + falhas + ' de ' + total + ' falharam' : '\ntodos os ' + total + ' testes passaram');
process.exit(falhas ? 1 : 0);
