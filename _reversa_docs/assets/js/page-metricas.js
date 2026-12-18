/* page-metricas.js - dashboards Highcharts. Le window.RV_DATA.metrics. Sem fetch local. */
(function () {
  "use strict";
  if (!window.Highcharts) return;
  var M = (window.RV_DATA && window.RV_DATA.metrics) || {};
  Highcharts.setOptions({
    chart: { backgroundColor: "transparent", style: { fontFamily: "system-ui, Segoe UI, sans-serif" } },
    colors: ["#3d4a5c", "#7c8a99", "#a06b4a", "#4f6b5d", "#bdb4a4"],
    title: { text: null },
    credits: { enabled: false },
    legend: { enabled: false }
  });
  Highcharts.chart("chart-treemap", {
    colorByPoint: true,
    title: { text: "Peso por modulo (n de RF)", align: "left", style: { fontSize: "14px" } },
    series: [{ type: "treemap", layoutAlgorithm: "squarified", data: (M.treemap_loc_by_folder || []).map(function (d) { return { name: d.folder, value: d.loc }; }) }]
  });
  Highcharts.chart("chart-complexity", {
    chart: { type: "bar", marginLeft: 168 },
    title: { text: "Complexidade por modulo (1-3)", align: "left", style: { fontSize: "14px" } },
    xAxis: { categories: (M.top_complexity || []).map(function (d) { return d.id; }) },
    yAxis: { title: { text: "score" }, max: 3, allowDecimals: false, labels: { style: { fontSize: "11px" } } },
    series: [{ name: "complexidade", data: (M.top_complexity || []).map(function (d) { return d.complexity; }) }]
  });
  var hist = M.loc_histogram || { bins: [], counts: [] };
  var cats = [];
  for (var i = 0; i < hist.counts.length; i++) cats.push(hist.bins[i] + " a " + hist.bins[i + 1]);
  Highcharts.chart("chart-histogram", {
    chart: { type: "column" },
    title: { text: "Distribuicao: " + (hist.metric || "peso"), align: "left", style: { fontSize: "14px" } },
    xAxis: { categories: cats, title: { text: "faixa" } },
    yAxis: { title: { text: "n de modulos" }, allowDecimals: false },
    series: [{ name: "modulos", data: hist.counts }]
  });
  /* Acoplamento: quantas dependencias cada modulo tem (saida) e quantos dependem dele (entrada) */
  var DEPS = (window.RV_DATA && window.RV_DATA.deps) || { edges: [] };
  var ids = (window.RV_DATA.modules.modules || []).map(function (m) { return m.id; });
  var out = {}, inn = {};
  ids.forEach(function (i) { out[i] = 0; inn[i] = 0; });
  (DEPS.edges || []).forEach(function (e) { if (out[e.source] != null) out[e.source]++; if (inn[e.target] != null) inn[e.target]++; });
  var ordered = ids.slice().sort(function (a, b) { return (out[b] + inn[b]) - (out[a] + inn[a]); });
  Highcharts.chart("chart-dependencias", {
    chart: { type: "bar", marginLeft: 168 },
    title: { text: "Acoplamento por modulo (no de dependencias)", align: "left", style: { fontSize: "14px" } },
    xAxis: { categories: ordered },
    yAxis: { title: { text: "n de dependencias" }, allowDecimals: false, min: 0 },
    legend: { enabled: true, align: "right", verticalAlign: "top" },
    series: [
      { name: "depende de (saida)", data: ordered.map(function (i) { return out[i]; }) },
      { name: "e usado por (entrada)", data: ordered.map(function (i) { return inn[i]; }) }
    ]
  });
  var t = document.getElementById("files-table");
  if (t && window.RV_DATA.modules) {
    var files = window.RV_DATA.modules.files || [];
    t.innerHTML = "<table><thead><tr><th>Arquivo</th><th>Linguagem</th><th>LOC (linhas nao vazias)</th></tr></thead><tbody>" +
      files.map(function (f) { return "<tr><td>" + f.id + "</td><td>" + f.language + "</td><td>" + f.loc + "</td></tr>"; }).join("") +
      "</tbody></table>";
  }
})();
