package br.com.viadocumentos;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.webkit.JavascriptInterface;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

// window.ViaArquivo: grava o .txt da coleta em Download/Via Documentos e devolve o content:// para abrir.
public class ArquivoBridge {

    private static final String TAG = "ViaTeste";
    private static final String SUBPASTA = "Via Documentos";
    private final Activity act;

    public ArquivoBridge(Activity act) {
        this.act = act;
    }

    @JavascriptInterface
    public String salvar(String nome, String texto) {
        if (nome == null || nome.isEmpty()) return "";
        String limpo = nome.replaceAll("[\\\\/:*?\"<>|]", "-");
        String mime = "text/plain";
        String baixo = limpo.toLowerCase();
        if (baixo.endsWith(".csv")) mime = "text/csv";
        else if (baixo.endsWith(".json")) mime = "application/json";
        else if (baixo.endsWith(".txt")) mime = "text/plain";
        try {
            if (Build.VERSION.SDK_INT >= 29) return salvarMediaStore(limpo, texto, mime);
            return salvarLegado(limpo, texto);
        } catch (Exception e) {
            Log.e(TAG, "falha ao salvar " + limpo + ": " + e);
            return "";
        }
    }

    private String salvarMediaStore(String nome, String texto, String mime) throws Exception {
        ContentValues v = new ContentValues();
        v.put(MediaStore.MediaColumns.DISPLAY_NAME, nome);
        v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
        v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + SUBPASTA);
        Uri uri = act.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
        if (uri == null) throw new Exception("MediaStore recusou o arquivo");
        OutputStream os = act.getContentResolver().openOutputStream(uri);
        if (os == null) throw new Exception("sem stream de escrita");
        try {
            os.write(texto == null ? new byte[0] : texto.getBytes(StandardCharsets.UTF_8));
        } finally {
            os.close();
        }
        Log.i(TAG, "arquivo salvo em Download/" + SUBPASTA + "/" + nome + " -> " + uri);
        return uri.toString();
    }

    // API 24-28: pasta publica direto (WRITE_EXTERNAL_STORAGE); sem URI para abrir, so o arquivo.
    private String salvarLegado(String nome, String texto) throws Exception {
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), SUBPASTA);
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("nao criei a pasta");
        File f = new File(dir, nome);
        FileOutputStream os = new FileOutputStream(f);
        try {
            os.write(texto == null ? new byte[0] : texto.getBytes(StandardCharsets.UTF_8));
        } finally {
            os.close();
        }
        Log.i(TAG, "arquivo salvo (legado) em " + f);
        return "";
    }

    @JavascriptInterface
    public boolean abrir(final String uri) {
        if (uri == null || uri.isEmpty()) return false;
        act.runOnUiThread(() -> {
            try {
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setDataAndType(Uri.parse(uri), "text/plain");
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                act.startActivity(i);
            } catch (Exception e) {
                Log.e(TAG, "nenhum app abre " + uri + ": " + e);
            }
        });
        return true;
    }

    @JavascriptInterface
    public boolean compartilhar(final String uri, final String texto, final String assunto) {
        if (uri == null || uri.isEmpty()) return false;
        act.runOnUiThread(() -> {
            try {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_STREAM, Uri.parse(uri));
                i.putExtra(Intent.EXTRA_SUBJECT, assunto == null ? "Coleta" : assunto);
                if (texto != null && !texto.isEmpty()) i.putExtra(Intent.EXTRA_TEXT, texto);
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                act.startActivity(Intent.createChooser(i, "Compartilhar arquivo"));
            } catch (Exception e) {
                Log.e(TAG, "falha ao compartilhar " + uri + ": " + e);
            }
        });
        return true;
    }
}
