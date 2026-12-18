// cdp.js - avalia expressoes no WebView e captura console/erros
// uso: node cdp.js <wsUrl> '<json: [{expr, waitMs}, ...]>'
const [wsUrl, stepsArg] = process.argv.slice(2);
const fs = require("fs");
const steps = JSON.parse((stepsArg.startsWith("@") ? fs.readFileSync(stepsArg.slice(1), "utf8") : stepsArg).replace(/^\uFEFF/, ""));

const ws = new WebSocket(wsUrl);
let id = 0;
const pending = new Map();
const logs = [];

function send(method, params) {
  const msgId = ++id;
  ws.send(JSON.stringify({ id: msgId, method, params }));
  return new Promise((res, rej) => pending.set(msgId, { res, rej }));
}

ws.addEventListener("message", (ev) => {
  const msg = JSON.parse(ev.data);
  if (msg.id && pending.has(msg.id)) {
    const p = pending.get(msg.id);
    pending.delete(msg.id);
    msg.error ? p.rej(new Error(JSON.stringify(msg.error))) : p.res(msg.result);
    return;
  }
  if (msg.method === "Runtime.consoleAPICalled") {
    const txt = (msg.params.args || []).map(a => a.value ?? a.description ?? a.type).join(" ");
    logs.push(`[console.${msg.params.type}] ${txt}`);
  }
  if (msg.method === "Runtime.exceptionThrown") {
    const d = msg.params.exceptionDetails;
    logs.push(`[excecao] ${d.text} ${d.exception?.description || ""}`);
  }
  if (msg.method === "Log.entryAdded") {
    const e = msg.params.entry;
    logs.push(`[log.${e.level}] ${e.text}`);
  }
});

const sleep = (ms) => new Promise(r => setTimeout(r, ms));

ws.addEventListener("open", async () => {
  await send("Runtime.enable");
  await send("Log.enable");
  const out = [];
  for (const st of steps) {
    try {
      const r = await send("Runtime.evaluate", {
        expression: st.expr,
        awaitPromise: true,
        returnByValue: true,
        userGesture: true,
      });
      const v = r.result?.value ?? r.result?.description ?? JSON.stringify(r.exceptionDetails ?? null);
      out.push({ expr: st.expr.slice(0, 90), value: v });
    } catch (e) {
      out.push({ expr: st.expr.slice(0, 90), erro: String(e.message) });
    }
    if (st.waitMs) await sleep(st.waitMs);
  }
  console.log(JSON.stringify({ resultados: out, console: logs }, null, 2));
  ws.close();
  process.exit(0);
});

ws.addEventListener("error", (e) => { console.error("ws erro", e.message); process.exit(1); });
setTimeout(() => { console.error("timeout"); process.exit(2); }, 120000);