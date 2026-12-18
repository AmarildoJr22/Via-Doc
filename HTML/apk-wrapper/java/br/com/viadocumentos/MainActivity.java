package br.com.viadocumentos;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ResultReceiver;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebChromeClient.FileChooserParams;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final int REQ_FILE = 1001;
    private static final int REQ_SCAN = 1002;

    private WebView web;
    private AssetServer server;
    private ValueCallback<Uri[]> fileCallback;
    private Uri cameraUri;

    // Resultados do leitor nativo (ScannerActivity) chegam aqui e vao para o HTML.
    private final ResultReceiver scanReceiver = new ResultReceiver(new Handler(Looper.getMainLooper())) {
        @Override protected void onReceiveResult(int code, Bundle data) {
            if (web == null) return;
            if (code == ScannerActivity.R_SCAN) {
                String v = data == null ? "" : data.getString(ScannerActivity.K_VALUE, "");
                String f = data == null ? "" : data.getString(ScannerActivity.K_FORMAT, "");
                boolean m = data != null && data.getBoolean(ScannerActivity.K_MULTIPLE, false);
                Log.i("ViaTeste", "scanner leitura -> " + v + " (" + f + ")");
                avaliar("window.ViaNativeScanner.onScan(" + JSONObject.quote(v) + ","
                        + JSONObject.quote(f) + "," + m + ")");
            } else if (code == ScannerActivity.R_CLOSED) {
                Log.i("ViaTeste", "scanner encerrado");
                avaliar("window.ViaNativeScanner.onClosed()");
            } else if (code == ScannerActivity.R_ERROR) {
                String msg = data == null ? "Erro" : data.getString(ScannerActivity.K_MESSAGE, "Erro");
                Log.e("ViaTeste", "scanner erro -> " + msg);
                avaliar("window.ViaNativeScanner.onError(" + JSONObject.quote(msg) + ")");
            }
        }
    };

    // Objeto exposto ao JS como window.AndroidScanner (mesma ponte que o index.html ja procura).
    public class ScannerBridge {
        @JavascriptInterface
        public void openScanner(String json) {
            runOnUiThread(() -> {
                // A tela de produto (unica com allowMultiple) fica com o leitor do proprio HTML,
                // que ja funcionava para GTIN; as demais (notas/boletos) usam o leitor nativo.
                if (ehFluxoProduto(json)) devolverAoHtml(json);
                else abrirScanner(json);
            });
        }

        @JavascriptInterface
        public void openScannerNativo(String json) {
            runOnUiThread(() -> abrirScanner(json));
        }
    }

    // Fecha o app depois da confirmacao do HTML (voltar na tela inicial).
    public class AppBridge {
        @JavascriptInterface
        public void sair() {
            runOnUiThread(new Runnable() {
                @Override public void run() { finish(); }
            });
        }
    }

    private static boolean ehFluxoProduto(String json) {        try {
            return new JSONObject(json == null ? "{}" : json).optBoolean("allowMultiple", false);
        } catch (Exception e) {
            return false;
        }
    }

    // Esconde a ponte, repete o clique do botao original (o HTML abre a camera do WebView) e a restaura.
    private void devolverAoHtml(String json) {
        Log.i("ViaTeste", "produto: leitor do HTML (camera do WebView)");
        avaliar("(function(){"
                + "var el=document.querySelector('[data-act=\"abrir-scanner\"]');"
                + "if(!el||el.offsetParent===null){window.AndroidScanner.openScannerNativo("
                + JSONObject.quote(json == null ? "{}" : json) + ");return;}"
                + "var b=window.AndroidScanner;window.AndroidScanner=null;"
                + "try{el.click();}finally{window.AndroidScanner=b;}})()");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        List<String> permissoes = new ArrayList<String>();
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissoes.add(Manifest.permission.CAMERA);
        }
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissoes.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (!permissoes.isEmpty()) {
            requestPermissions(permissoes.toArray(new String[0]), 1);
        }

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);

        // Precisa estar registrado ANTES de loadUrl: o index.html procura window.AndroidScanner ao abrir o scanner.
        web.addJavascriptInterface(new ScannerBridge(), "AndroidScanner");
        // Grava o .txt da coleta em Download/Via Documentos e abre/compartilha o arquivo salvo.
        web.addJavascriptInterface(new ArquivoBridge(this), "ViaArquivo");
        // Fecha o app depois da confirmacao do HTML (voltar na tela inicial).
        web.addJavascriptInterface(new AppBridge(), "ViaApp");
        // Agenda as notificacoes nativas de vencimento pedidas pelo HTML.
        web.addJavascriptInterface(new NotificacoesBridge(this), "ViaNotificacoes");

        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, android.webkit.WebResourceRequest req,
                                        android.webkit.WebResourceError err) {
                Log.e("ViaTeste", "erro ao carregar " + req.getUrl() + " -> "
                        + err.getErrorCode() + " " + err.getDescription());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                Log.i("ViaTeste", "pagina carregada: " + url + " :: "
                        + view.getTitle());
            }

            // O relatorio sai por https://wa.me/..., que redireciona para whatsapp://send/...;
            // esse esquema nao existe dentro do WebView (ERR_UNKNOWN_URL_SCHEME), vai para o app.
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                return tratarUrl(req.getUrl().toString());
            }
        });

        // Depuracao do WebView so em build de teste (debuggable). No APK de uso fica desligada.
        if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            WebView.setWebContentsDebuggingEnabled(true);
        }
        web.setWebChromeClient(new WebChromeClient() {
            // Sem isto o WebView ignora todo <input type="file"> (a opcao FOTO nao abria nada).
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb,
                                             FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                cameraUri = null;
                Log.i("ViaTeste", "seletor de arquivo pedido; capture=" + params.isCaptureEnabled());
                Intent intent = params.isCaptureEnabled() ? intentCamera() : null;
                if (intent == null) intent = intentArquivo(params);
                try {
                    startActivityForResult(intent, REQ_FILE);
                } catch (Exception e) {
                    Log.e("ViaTeste", "nenhum app atende o seletor: " + e);
                    fileCallback = null;
                    cb.onReceiveValue(null);
                }
                return true;
            }

            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage m) {
                Log.i("ViaWeb", m.message() + "  (" + m.sourceId() + ":" + m.lineNumber() + ")");
                return true;
            }

            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            request.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});
                        } else {
                            request.deny();
                        }
                    }
                });
            }
        });

        setContentView(web);
        web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        limparFotos();

        try {
            server = new AssetServer(getAssets());
            int port = server.start();
            Log.i("ViaTeste", "servidor local em 127.0.0.1:" + port);
            if (port != 8787) {
                android.widget.Toast.makeText(this,
                        "Porta 8787 ocupada por outro app. Os dados salvos podem não aparecer nesta sessão.",
                        android.widget.Toast.LENGTH_LONG).show();
            }
            web.loadUrl("http://127.0.0.1:" + port + "/index.html");
        } catch (Exception e) {
            web.loadData("<body style='background:#0d1117;color:#e6edf3;font:16px sans-serif;padding:24px'>"
                    + "<h2>Falha ao iniciar o servidor local</h2><pre>" + e + "</pre></body>",
                    "text/html; charset=utf-8", "utf-8");
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    // Abre o leitor nativo (Camera2 + ZXing) pedido pelo HTML.
    private void abrirScanner(String json) {
        try {
            JSONObject o = new JSONObject(json == null || json.isEmpty() ? "{}" : json);
            String multi = o.optBoolean("allowMultiple", false) ? "sim" : "nao";
            String[] formatos = null;
            JSONArray fa = o.optJSONArray("formats");
            if (fa != null) {
                List<String> l = new ArrayList<String>();
                for (int i = 0; i < fa.length(); i++) {
                    String s = fa.optString(i, null);
                    if (s != null && !s.isEmpty()) l.add(s);
                }
                formatos = l.toArray(new String[0]);
            }
            if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                Log.e("ViaTeste", "scanner sem permissao de camera");
                avaliar("window.ViaNativeScanner.onError("
                        + JSONObject.quote("Permita o acesso à câmera para escanear.") + ")");
                return;
            }
            Intent i = new Intent(this, ScannerActivity.class);
            i.putExtra(ScannerActivity.EXTRA_TITLE, o.optString("title", "Escanear código"));
            i.putExtra(ScannerActivity.EXTRA_DESC, o.optString("description", ""));
            i.putExtra(ScannerActivity.EXTRA_FORMATS, formatos);
            i.putExtra(ScannerActivity.EXTRA_MULTI, "sim".equals(multi));
            i.putExtra(ScannerActivity.EXTRA_RECEIVER, scanReceiver);
            Log.i("ViaTeste", "scanner nativo aberto; formato="
                    + (formatos == null ? "todos" : String.join(",", formatos)) + " multiplo=" + multi);
            startActivityForResult(i, REQ_SCAN);
        } catch (Exception e) {
            Log.e("ViaTeste", "scanner falhou: " + e);
            avaliar("window.ViaNativeScanner.onError("
                    + JSONObject.quote("Não foi possível abrir o leitor nativo: " + e.getMessage()) + ")");
        }
    }

    private void avaliar(String js) {
        if (web != null) web.evaluateJavascript(js, null);
    }

    // false = o proprio WebView carrega; qualquer outro esquema vai para o app do sistema.
    private boolean tratarUrl(String url) {
        if (url == null) return false;
        String esq = Uri.parse(url).getScheme();
        if (esq == null || esq.equals("http") || esq.equals("https") || esq.equals("blob")
                || esq.equals("data") || esq.equals("file") || esq.equals("about")
                || esq.equals("javascript")) return false;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            Log.i("ViaTeste", "esquema externo -> " + url);
        } catch (Exception e) {
            // shortcut: sem app que atenda, o toque nao faz nada; avisar o usuario se reclamarem.
            Log.e("ViaTeste", "nenhum app atende " + url + ": " + e);
        }
        return true;
    }

    // Fotos de documento nao ficam guardadas: cada captura apaga o que sobrou antes.
    private void limparFotos() {
        File[] arquivos = FotoProvider.pasta(this).listFiles();
        if (arquivos == null) return;
        for (File f : arquivos) {
            if (!f.delete()) Log.w("ViaTeste", "nao consegui apagar " + f.getName());
        }
    }

    // capture="environment" no HTML: abre a camera e grava em cache/fotos (privado, fora da galeria).
    private Intent intentCamera() {
        try {
            limparFotos();
            String nome = "foto-" + System.currentTimeMillis() + ".jpg";
            cameraUri = FotoProvider.uriPara(nome);
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            i.putExtra(MediaStore.EXTRA_OUTPUT, cameraUri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            if (i.resolveActivity(getPackageManager()) == null) {
                Log.i("ViaTeste", "camera indisponivel: sem app de camera");
                cameraUri = null;
                return null;
            }
            Log.i("ViaTeste", "camera aberta; destino=" + cameraUri);
            return i;
        } catch (Exception e) {
            Log.e("ViaTeste", "camera indisponivel: " + e);
            cameraUri = null;
            return null;
        }
    }

    // Picker do sistema: o usuario escolhe uma foto (inclusive as tiradas na camera).
    private Intent intentArquivo(FileChooserParams params) {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        String[] aceitos = params.getAcceptTypes();
        String mime = (aceitos != null && aceitos.length > 0) ? aceitos[0] : "*/*";
        i.setType(mime == null || mime.isEmpty() ? "*/*" : mime);
        return Intent.createChooser(i, "Escolher imagem");
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req != REQ_FILE) {
            super.onActivityResult(req, res, data);
            return;
        }
        Uri[] out = null;
        if (res == RESULT_OK) {
            if (cameraUri != null) out = new Uri[]{cameraUri};
            else if (data != null && data.getData() != null) out = new Uri[]{data.getData()};
        }
        Log.i("ViaTeste", "captura -> " + (out == null ? "cancelada" : out[0].toString()));
        if (out == null && cameraUri != null) {
            File orfa = new File(FotoProvider.pasta(this), cameraUri.getLastPathSegment());
            if (orfa.exists() && !orfa.delete()) Log.w("ViaTeste", "nao apaguei a foto cancelada");
        }
        if (fileCallback != null) {
            fileCallback.onReceiveValue(out);
            fileCallback = null;
        }
        cameraUri = null;
    }

    @Override
    protected void onDestroy() {
        if (server != null) server.stop();
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
