/* page-glossario.js - busca cliente-side nos conceitos. Le window.RV_DATA.glossary. */
(function () {
  "use strict";
  var G = (window.RV_DATA && window.RV_DATA.glossary) || { concepts: [] };
  var grid = document.getElementById("glossary-grid");
  if (!grid) return;
  var input = document.getElementById("glossary-search");
  function render(q) {
    q = (q || "").toLowerCase();
    var items = (G.concepts || []).filter(function (c) {
      return !q || (c.term || "").toLowerCase().indexOf(q) >= 0 || (c.definition || "").toLowerCase().indexOf(q) >= 0;
    });
    grid.innerHTML = items.length
      ? items.map(function (c) { return '<article class="reversa-doc-glossary-card"><h3>' + c.term + "</h3><p>" + c.definition + "</p></article>"; }).join("")
      : '<p class="reversa-doc-empty-hint">Nenhum conceito encontrado.</p>';
  }
  render("");
  if (input) input.addEventListener("input", function () { render(input.value); });
})();
