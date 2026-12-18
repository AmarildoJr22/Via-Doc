package br.com.viadocumentos;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Serve a pasta privada cache/fotos/ para o app de camera gravar a foto do documento.
 * Substitui o FileProvider do AndroidX (o build manual nao tem AndroidX).
 * Nada aqui e exportado: outros apps so veem o URI enquanto o grant do Intent vale.
 */
public class FotoProvider extends ContentProvider {

    public static final String AUTHORITY = "br.com.viadocumentos.fotos";

    public static Uri uriPara(String nome) {
        return Uri.parse("content://" + AUTHORITY + "/" + nome);
    }

    public static File pasta(Context c) {
        File d = new File(c.getCacheDir(), "fotos");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        String nome = uri.getLastPathSegment();
        if (nome == null || nome.isEmpty() || nome.contains("..") || nome.indexOf('/') >= 0) {
            throw new FileNotFoundException(uri.toString());
        }
        int flags;
        if ("r".equals(mode)) {
            flags = ParcelFileDescriptor.MODE_READ_ONLY;
        } else if (mode != null && mode.startsWith("w")) {
            flags = ParcelFileDescriptor.MODE_WRITE_ONLY | ParcelFileDescriptor.MODE_CREATE
                    | ParcelFileDescriptor.MODE_TRUNCATE;
        } else {
            flags = ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE;
        }
        return ParcelFileDescriptor.open(new File(pasta(getContext()), nome), flags);
    }

    @Override
    public String getType(Uri uri) {
        return "image/jpeg";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        throw new UnsupportedOperationException("query nao suportado");
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("insert nao suportado");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("delete nao suportado");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("update nao suportado");
    }
}