/* page-modulos.js - mapa force-directed (D3 v7). Le window.RV_DATA.modules + deps. Sem fetch local.
   Layout em espaco fixo (900x600) + forcas de centragem, para os nos nao sairem do viewBox. */
(function () {
  "use strict";
  if (!window.d3) return;
  var D = window.RV_DATA || {};
  var MODS = (D.modules && D.modules.modules) || [];
  var DEPS = D.deps || { edges: [], cycles: [] };
  var svgEl = document.getElementById("d3-canvas");
  if (!svgEl) return;
  var COLORS = { 1: "#7c8a99", 2: "#a06b4a", 3: "#3d4a5c" };
  var W = 900, H = 600; /* espaco de desenho fixo */
  var nodes = MODS.map(function (m) { return { id: m.id, weight: m.weight, score: m.complexityScore, inCycle: (DEPS.cycles || []).indexOf(m.id) >= 0 }; });
  var links = (DEPS.edges || []).map(function (e) { return { source: e.source, target: e.target }; });
  var svg = d3.select(svgEl)
    .attr("viewBox", "0 0 " + W + " " + H)
    .attr("preserveAspectRatio", "xMidYMid meet");
  var maxW = Math.max(1, nodes.reduce(function (a, n) { return Math.max(a, n.weight); }, 1));
  var r = d3.scaleSqrt().domain([0, maxW]).range([11, 32]);
  svg.append("defs").append("marker")
    .attr("id", "arrow").attr("viewBox", "0 -5 10 10").attr("refX", 26).attr("refY", 0)
    .attr("markerWidth", 6).attr("markerHeight", 6).attr("orient", "auto")
    .append("path").attr("d", "M0,-5L10,0L0,5").attr("fill", "#bdb4a4");
  var g = svg.append("g");
  var link = g.append("g").attr("stroke", "#bdb4a4").attr("stroke-opacity", 0.75)
    .selectAll("line").data(links).join("line").attr("stroke-width", 1.3).attr("marker-end", "url(#arrow)");
  var sim = d3.forceSimulation(nodes)
    .force("charge", d3.forceManyBody().strength(-600))
    .force("link", d3.forceLink(links).id(function (d) { return d.id; }).distance(150))
    .force("center", d3.forceCenter(W / 2, H / 2))
    .force("x", d3.forceX(W / 2).strength(0.06))
    .force("y", d3.forceY(H / 2).strength(0.06))
    .force("collide", d3.forceCollide().radius(function (d) { return r(d.weight) + 8; }));
  var nodeG = g.append("g").selectAll("g").data(nodes).join("g")
    .call(d3.drag()
      .on("start", function (ev, d) { if (!ev.active) sim.alphaTarget(0.3).restart(); d.fx = d.x; d.fy = d.y; })
      .on("drag", function (ev, d) { d.fx = ev.x; d.fy = ev.y; })
      .on("end", function (ev, d) { if (!ev.active) sim.alphaTarget(0); d.fx = null; d.fy = null; }));
  nodeG.append("circle")
    .attr("r", function (d) { return r(d.weight); })
    .attr("fill", function (d) { return d.inCycle ? "#c0392b" : (COLORS[d.score] || "#7c8a99"); })
    .attr("stroke", "#f5f3ee").attr("stroke-width", 1.5);
  nodeG.append("text").text(function (d) { return d.id; })
    .attr("dy", function (d) { return r(d.weight) + 15; })
    .attr("text-anchor", "middle").attr("font-size", 13).attr("fill", "#1e2937");
  nodeG.append("title").text(function (d) { return d.id + " | RF: " + d.weight + (d.inCycle ? " | ciclo" : ""); });
  sim.on("tick", function () {
    link.attr("x1", function (d) { return d.source.x; }).attr("y1", function (d) { return d.source.y; })
      .attr("x2", function (d) { return d.target.x; }).attr("y2", function (d) { return d.target.y; });
    nodeG.attr("transform", function (d) { return "translate(" + d.x + "," + d.y + ")"; });
  });
  window.addEventListener("reversa:param-change", function (ev) {
    var d = ev.detail;
    if (d.param === "repel") sim.force("charge").strength(-d.value).alpha(0.7).restart();
    if (d.param === "linkDist") sim.force("link").distance(d.value).alpha(0.7).restart();
    if (d.param === "filter") nodeG.style("opacity", function (n) { return (d.value === "all" || String(n.score) === d.value) ? 1 : 0.13; });
  });
})();
