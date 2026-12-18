/* page-deck.js - navegacao de slides. Le window.RV_DATA. */
(function () {
  "use strict";
  var D = window.RV_DATA || {};
  var mods = (D.modules && D.modules.modules) || [];
  var feats = (D.featuresIndex && D.featuresIndex.specs) || [];
  var metrics = (D.metrics && D.metrics.language_distribution) || [];
  var deck = document.getElementById("deck-slides");
  if (!deck) return;
  var seal = D.sealSvg || "";
  function list(arr, fn) { return '<ul class="reversa-doc-deck-list">' + arr.map(fn).join("") + "</ul>"; }
  var totalLocs = (D.modules && D.modules.files || []).reduce(function (a, f) { return a + f.loc; }, 0);
  var slides = [
    '<section class="reversa-doc-deck-slide is-active" data-slide="1"><div class="reversa-doc-hero-seal">' + seal + '</div><h2>Via Documentos Metro Edition</h2><p>PWA offline single-file para notas fiscais, coletas e catalogo.</p></section>',
    '<section class="reversa-doc-deck-slide" data-slide="2"><h2>O que e</h2><p>Aplicacao HTML/PWA unica (~' + totalLocs + ' linhas uteis) que registra notas fiscais (chave NFe + boletos), coletas de estoque e catalogo de produtos, com persistencia em localStorage e uso 100% offline.</p></section>',
    '<section class="reversa-doc-deck-slide" data-slide="3"><h2>Modulos logicos (' + mods.length + ')</h2>' + list(mods, function (m) { return "<li><strong>" + m.id + "</strong> &middot; RF: " + m.weight + " &middot; complexidade: " + m.complexity + "</li>"; }) + "</section>",
    '<section class="reversa-doc-deck-slide" data-slide="4"><h2>Linguagens</h2>' + list(metrics, function (l) { return "<li>" + l.language + " &middot; " + l.modules + " arquivo(s) &middot; " + l.loc + " linhas uteis</li>"; }) + "</section>",
    '<section class="reversa-doc-deck-slide" data-slide="5"><h2>Features especificadas (' + feats.length + ')</h2>' + list(feats, function (f) { return "<li>" + f.id + " &middot; RF: " + (f.rf || "-") + "</li>"; }) + "</section>",
    '<section class="reversa-doc-deck-slide" data-slide="6"><h2>Como navegar</h2><p>Arquitetura 3D (Code City), mapa de modulos (D3), dashboards de metricas e o glossario do dominio. Cada feature tem pagina propria com requisitos, design e tarefas.</p></section>',
    '<section class="reversa-doc-deck-slide" data-slide="7"><h2>Fim</h2><p>Documentacao gerada pelo Reversa Docs a partir de _reversa_sdd/.</p></section>'
  ];
  deck.innerHTML = slides.join("");
  var els = deck.querySelectorAll(".reversa-doc-deck-slide");
  var counter = document.querySelector(".reversa-doc-deck-counter");
  var cur = 0;
  function show(i) {
    cur = Math.max(0, Math.min(els.length - 1, i));
    els.forEach(function (el, idx) { el.classList.toggle("is-active", idx === cur); });
    if (counter) counter.textContent = (cur + 1) + " / " + els.length;
  }
  show(0);
  document.querySelectorAll(".reversa-doc-deck-nav [data-action]").forEach(function (btn) {
    btn.addEventListener("click", function () {
      var a = btn.getAttribute("data-action");
      if (a === "prev") show(cur - 1);
      else if (a === "next") show(cur + 1);
      else if (a === "fullscreen") {
        var root = document.querySelector(".reversa-doc-deck");
        if (root && root.requestFullscreen) root.requestFullscreen();
      }
    });
  });
  document.addEventListener("keydown", function (e) {
    if (e.target.matches("input, textarea, select")) return;
    if (e.key === "ArrowRight") show(cur + 1);
    if (e.key === "ArrowLeft") show(cur - 1);
  });
})();
