package br.com.viadocumentos;

import android.content.res.AssetManager;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Servidor HTTP minimo em 127.0.0.1 servindo os assets do APK.
 * Motivo: http://127.0.0.1 e contexto seguro, entao o WebView libera
 * getUserMedia e o fetch do .wasm (coisas que file:// bloqueia).
 */
public class AssetServer {

    private final AssetManager assets;
    private ServerSocket socket;
    private volatile boolean running = true;

    public AssetServer(AssetManager assets) {
        this.assets = assets;
    }

    // Porta fixa: o localStorage e por origem (host+porta); com porta aleatoria o historico
    // sumia a cada abertura do app. Se a porta estiver ocupada, tenta as seguintes antes de desistir.
    private static final int[] PORTAS = {8787, 8788, 8789, 8790, 8791};

    public int start() throws IOException {
        socket = null;
        for (int i = 0; i < PORTAS.length && socket == null; i++) {
            try {
                socket = new ServerSocket(PORTAS[i], 8, InetAddress.getByName("127.0.0.1"));
            } catch (IOException e) {
                if (i == PORTAS.length - 1) throw e;
            }
        }
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                while (running) {
                    try {
                        final Socket c = socket.accept();
                        Thread w = new Thread(new Runnable() {
                            @Override public void run() { handle(c); }
                        });
                        w.setDaemon(true);
                        w.start();
                    } catch (IOException e) {
                        if (running) e.printStackTrace();
                    }
                }
            }
        });
        t.setDaemon(true);
        t.start();
        return socket.getLocalPort();
    }

    public void stop() {
        running = false;
        try { if (socket != null) socket.close(); } catch (IOException ignored) { }
    }

    private void handle(Socket c) {
        try {
            Socket s = c;
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
            String line = in.readLine();
            while (true) {
                String h = in.readLine();
                if (h == null || h.isEmpty()) break;
            }
            if (line == null) return;
            String[] parts = line.split(" ");
            if (parts.length < 2) return;

            String path = parts[1].split("\\?")[0];
            if (path.equals("/")) path = "/index.html";
            if (path.contains("..")) {
                send(s, 403, "text/plain; charset=utf-8", "403".getBytes("UTF-8"));
                return;
            }

            String name = path.substring(1);
            byte[] body;
            try {
                InputStream is = assets.open(name);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                int n;
                while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
                is.close();
                body = bos.toByteArray();
            } catch (IOException e) {
                android.util.Log.w("ViaTeste", "404 " + name);
                send(s, 404, "text/plain; charset=utf-8", ("404 " + name).getBytes("UTF-8"));
                return;
            }
            android.util.Log.i("ViaTeste", "200 " + name + " (" + body.length + " bytes)");
            send(s, 200, contentType(name), body);
        } catch (Exception ignored) {
        } finally {
            try { c.close(); } catch (IOException ignored) { }
        }
    }

    private static String contentType(String n) {
        String l = n.toLowerCase();
        if (l.endsWith(".html")) return "text/html; charset=utf-8";
        if (l.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (l.endsWith(".wasm")) return "application/wasm";
        if (l.endsWith(".json") || l.endsWith(".webmanifest")) return "application/json; charset=utf-8";
        if (l.endsWith(".png")) return "image/png";
        if (l.endsWith(".svg")) return "image/svg+xml";
        if (l.endsWith(".css")) return "text/css; charset=utf-8";
        if (l.endsWith(".ico")) return "image/x-icon";
        return "application/octet-stream";
    }

    private static void send(Socket s, int code, String type, byte[] body) throws IOException {
        String reason = code == 200 ? "OK" : (code == 404 ? "Not Found" : "Forbidden");
        OutputStream out = s.getOutputStream();
        String head = "HTTP/1.1 " + code + " " + reason + "\r\n"
                + "Content-Type: " + type + "\r\n"
                + "Content-Length: " + body.length + "\r\n"
                + "Cache-Control: no-store\r\n"
                + "Connection: close\r\n\r\n";
        out.write(head.getBytes("UTF-8"));
        out.write(body);
        out.flush();
    }
}