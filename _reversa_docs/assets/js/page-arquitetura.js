/* page-arquitetura.js - Code City (Three.js). Le window.RV_DATA.modules. Sem fetch local. */
(function () {
  "use strict";
  var DATA = (window.RV_DATA && window.RV_DATA.modules) || {};
  var MODS = DATA.modules || [];
  var stage = document.getElementById("three-canvas");
  if (!stage || !window.THREE) return;
  var COLORS = { 1: 0x7c8a99, 2: 0xa06b4a, 3: 0x3d4a5c };
  var vScale = 1;
  var scene = new THREE.Scene();
  scene.background = new THREE.Color(0xf5f3ee);
  function W() { return stage.clientWidth || 800; }
  function H() { return stage.clientHeight || 520; }
  var camera = new THREE.PerspectiveCamera(50, W() / H(), 0.1, 5000);
  var renderer = new THREE.WebGLRenderer({ antialias: true });
  renderer.setPixelRatio(Math.min(2, window.devicePixelRatio || 1));
  renderer.setSize(W(), H());
  stage.appendChild(renderer.domElement);
  var controls = new THREE.OrbitControls(camera, renderer.domElement);
  controls.enableDamping = true;
  scene.add(new THREE.AmbientLight(0xffffff, 0.6));
  var dir = new THREE.DirectionalLight(0xffffff, 0.8);
  dir.position.set(80, 160, 60);
  scene.add(dir);
  var maxW = Math.max(1, MODS.reduce(function (a, m) { return Math.max(a, m.weight); }, 1));
  var cols = Math.max(1, Math.ceil(Math.sqrt(MODS.length)));
  var buildings = [];
  MODS.forEach(function (m, i) {
    var base = Math.max(3, (m.weight / maxW) * 38);
    var mesh = new THREE.Mesh(
      new THREE.BoxGeometry(10, base, 10),
      new THREE.MeshLambertMaterial({ color: COLORS[m.complexityScore] || 0x7c8a99 })
    );
    mesh.userData = { m: m, base: base };
    mesh.position.set((i % cols) * 15 - (cols - 1) * 7.5, base / 2, Math.floor(i / cols) * 15);
    scene.add(mesh);
    buildings.push(mesh);
    var plate = new THREE.Mesh(new THREE.BoxGeometry(12, 0.4, 12), new THREE.MeshLambertMaterial({ color: 0xbdb4a4 }));
    plate.position.set(mesh.position.x, 0.2, mesh.position.z);
    scene.add(plate);
  });
  var span = cols * 15;
  var rows = Math.ceil(MODS.length / cols);
  camera.position.set(span * 0.7, span * 0.6, span * 0.9);
  controls.target.set(0, 6, (rows - 1) * 7.5);
  controls.update();
  var loader = document.querySelector(".reversa-doc-3d-loader");
  if (loader) loader.style.display = "none";
  var raycaster = new THREE.Raycaster();
  var pointer = new THREE.Vector2();
  var tip = document.createElement("div");
  tip.style.cssText = "position:absolute;pointer-events:none;background:#1e2937;color:#f5f3ee;padding:6px 9px;border-radius:4px;font:12px/1.35 system-ui,sans-serif;display:none;z-index:5;max-width:260px;left:0;top:0";
  stage.style.position = "relative";
  stage.appendChild(tip);
  renderer.domElement.addEventListener("pointermove", function (e) {
    var r = renderer.domElement.getBoundingClientRect();
    pointer.x = ((e.clientX - r.left) / r.width) * 2 - 1;
    pointer.y = -((e.clientY - r.top) / r.height) * 2 + 1;
    raycaster.setFromCamera(pointer, camera);
    var hit = raycaster.intersectObjects(buildings)[0];
    if (hit) {
      var m = hit.object.userData.m;
      tip.innerHTML = "<strong>" + m.id + "</strong><br>RF: " + m.weight + " &middot; funcoes: " + (m.functions == null ? "n/d" : m.functions) + " &middot; complexidade: " + m.complexity + (m.partial ? "<br><em>cobertura parcial (surface.json)</em>" : "");
      tip.style.display = "block";
      tip.style.left = (e.clientX - r.left + 12) + "px";
      tip.style.top = (e.clientY - r.top + 12) + "px";
    } else tip.style.display = "none";
  });
  window.addEventListener("reversa:param-change", function (ev) {
    var d = ev.detail;
    if (d.param === "light") dir.intensity = d.value;
    if (d.param === "verticalScale") {
      vScale = d.value;
      buildings.forEach(function (b) {
        var hh = b.userData.base * vScale;
        b.scale.y = hh / b.geometry.parameters.height;
        b.position.y = hh / 2;
      });
    }
  });
  window.addEventListener("resize", function () { camera.aspect = W() / H(); camera.updateProjectionMatrix(); renderer.setSize(W(), H()); });
  (function loop() { requestAnimationFrame(loop); controls.update(); renderer.render(scene, camera); })();
})();
