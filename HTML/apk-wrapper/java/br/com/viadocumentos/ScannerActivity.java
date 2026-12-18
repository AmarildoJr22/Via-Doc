package br.com.viadocumentos;

import android.app.Activity;
import android.content.Context;
import android.graphics.ImageFormat;
import android.graphics.Rect;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.AudioManager;
import android.media.Image;
import android.media.ImageReader;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.ResultReceiver;
import android.util.Log;
import android.util.Size;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Leitor de codigos nativo: preview Camera2 + decodificacao ZXing em frames 1920x1080 (YUV).
 * Entrega as leituras ao MainActivity por ResultReceiver, que as repassa ao HTML.
 */
public class ScannerActivity extends Activity implements TextureView.SurfaceTextureListener {

    private static final String TAG = "ViaTeste";

    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_DESC = "description";
    public static final String EXTRA_FORMATS = "formats";
    public static final String EXTRA_MULTI = "allowMultiple";
    public static final String EXTRA_RECEIVER = "receiver";

    public static final int R_SCAN = 1, R_CLOSED = 2, R_ERROR = 3;
    public static final String K_VALUE = "value", K_FORMAT = "format", K_MULTIPLE = "multiple", K_MESSAGE = "message";

    private static final int COOLDOWN_MULTI_MS = 1200;

    private static final Map<String, BarcodeFormat> FORMATOS = new HashMap<String, BarcodeFormat>();
    static {
        // Aceita as duas convencoes usadas pelo HTML: "code_128"/"qr_code" e "Code128"/"QRCode".
        FORMATOS.put("code128", BarcodeFormat.CODE_128);
        FORMATOS.put("code93", BarcodeFormat.CODE_93);
        FORMATOS.put("code39", BarcodeFormat.CODE_39);
        FORMATOS.put("itf", BarcodeFormat.ITF);
        FORMATOS.put("interleaved2of5", BarcodeFormat.ITF);
        FORMATOS.put("qr", BarcodeFormat.QR_CODE);
        FORMATOS.put("qrcode", BarcodeFormat.QR_CODE);
        FORMATOS.put("datamatrix", BarcodeFormat.DATA_MATRIX);
        FORMATOS.put("ean13", BarcodeFormat.EAN_13);
        FORMATOS.put("ean8", BarcodeFormat.EAN_8);
        FORMATOS.put("upca", BarcodeFormat.UPC_A);
        FORMATOS.put("upce", BarcodeFormat.UPC_E);
        FORMATOS.put("pdf417", BarcodeFormat.PDF_417);
        FORMATOS.put("aztec", BarcodeFormat.AZTEC);
        FORMATOS.put("codabar", BarcodeFormat.CODABAR);
        FORMATOS.put("maxicode", BarcodeFormat.MAXICODE);
    }

    private TextureView preview;
    private ImageReader reader;
    private CameraDevice camera;
    private CameraCaptureSession session;
    private Size size;
    private HandlerThread bg;
    private Handler bgHandler;
    private Handler uiHandler;
    private ToneGenerator tone;

    private ResultReceiver receiver;
    private boolean multi;
    private boolean emitted;   // ja entregou um evento terminal (leitura unica, fechou ou erro)
    private boolean busy;
    private String lastValue;
    private long lastTime;

    private MultiFormatReader zxing;
    private Rect areaAtiva;   // retangulo util do sensor, usado no zoom central

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        receiver = getIntent().getParcelableExtra(EXTRA_RECEIVER);
        multi = getIntent().getBooleanExtra(EXTRA_MULTI, false);

        zxing = new MultiFormatReader();
        Map<DecodeHintType, Object> hints = new EnumMap<DecodeHintType, Object>(DecodeHintType.class);
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        List<BarcodeFormat> desejados = parseFormatos(getIntent().getStringArrayExtra(EXTRA_FORMATS));
        // Etiqueta de produto costuma trazer o GTIN em QR, e o HTML pede so formatos 1D nessa tela.
        // As outras telas ja pedem qr_code; aqui completamos para o QR nao ser ignorado.
        if (!desejados.isEmpty() && !desejados.contains(BarcodeFormat.QR_CODE)) {
            desejados.add(BarcodeFormat.QR_CODE);
        }
        if (!desejados.isEmpty()) {
            hints.put(DecodeHintType.POSSIBLE_FORMATS, java.util.EnumSet.copyOf(desejados));
        }
        zxing.setHints(hints);
        Log.i(TAG, "formatos=" + desejados);

        bg = new HandlerThread("scanner-camera");
        bg.start();
        bgHandler = new Handler(bg.getLooper());
        uiHandler = new Handler(Looper.getMainLooper());

        setContentView(montarTela(
                getIntent().getStringExtra(EXTRA_DESC),
                getIntent().getStringExtra(EXTRA_TITLE)));

        try { tone = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80); } catch (Exception ignored) { }
    }

    private ViewGroup montarTela(String descricao, String titulo) {
        FrameLayout root = new FrameLayout(this);

        preview = new TextureView(this);
        preview.setSurfaceTextureListener(this);
        root.addView(preview, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView dica = new TextView(this);
        dica.setText(descricao == null || descricao.isEmpty()
                ? "Aponte a camera para o codigo" : descricao);
        dica.setTextColor(0xFFFFFFFF);
        dica.setBackgroundColor(0x99000000);
        dica.setPadding(24, 20, 24, 20);
        dica.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams lpDica = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpDica.gravity = Gravity.BOTTOM;
        root.addView(dica, lpDica);

        Button fechar = new Button(this);
        fechar.setText(titulo == null || titulo.isEmpty() ? "Fechar" : "Fechar");
        fechar.setOnClickListener(v -> finish());
        FrameLayout.LayoutParams lpFechar = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpFechar.gravity = Gravity.TOP | Gravity.END;
        root.addView(fechar, lpFechar);

        return root;
    }

    private static List<BarcodeFormat> parseFormatos(String[] raw) {
        List<BarcodeFormat> out = new ArrayList<BarcodeFormat>();
        if (raw == null) return out;
        for (String s : raw) {
            if (s == null) continue;
            BarcodeFormat f = FORMATOS.get(s.toLowerCase(Locale.US).replace("_", "").replace("-", ""));
            if (f != null && !out.contains(f)) out.add(f);
        }
        return out;
    }

    // ----- ciclo de vida / camera -----

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture st, int w, int h) {
        abrirCamera();
    }

    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture st, int w, int h) { }

    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture st) { return true; }

    @Override public void onSurfaceTextureUpdated(SurfaceTexture st) { }

    @Override
    protected void onResume() {
        super.onResume();
        if (preview != null && preview.isAvailable() && camera == null) abrirCamera();
    }

    @Override
    protected void onPause() {
        super.onPause();
        fecharCamera();
    }

    @Override
    protected void onDestroy() {
        fecharCamera();
        if (tone != null) { tone.release(); tone = null; }
        if (bg != null) bg.quitSafely();
        super.onDestroy();
    }

    private void abrirCamera() {
        if (camera != null) return;
        try {
            CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            String id = null;
            for (String c : cm.getCameraIdList()) {
                CameraCharacteristics ch = cm.getCameraCharacteristics(c);
                Integer facing = ch.get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) { id = c; break; }
                if (id == null) id = c;
            }
            if (id == null) { erro("Nenhuma camera disponivel"); return; }

            CameraCharacteristics ch = cm.getCameraCharacteristics(id);
            StreamConfigurationMap map = ch.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            areaAtiva = ch.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
            Size[] tamanhos = map == null ? null : map.getOutputSizes(ImageFormat.YUV_420_888);
            if (tamanhos == null || tamanhos.length == 0) { erro("Camera sem saida de video compativel"); return; }
            size = escolher(tamanhos);

            reader = ImageReader.newInstance(size.getWidth(), size.getHeight(), ImageFormat.YUV_420_888, 2);
            reader.setOnImageAvailableListener(quadro -> analisar(quadro), bgHandler);
            cm.openCamera(id, estadoCamera, bgHandler);
        } catch (Exception e) {
            Log.e(TAG, "scanner: falha ao abrir camera: " + e);
            erro("Falha ao abrir a camera");
        }
    }

    private static Size escolher(Size[] tamanhos) {
        for (Size s : tamanhos) if (s.getWidth() == 1920 && s.getHeight() == 1080) return s;
        for (Size s : tamanhos) if (s.getWidth() == 1280 && s.getHeight() == 720) return s;
        return tamanhos[0];
    }

    private final CameraDevice.StateCallback estadoCamera = new CameraDevice.StateCallback() {
        @Override public void onOpened(CameraDevice c) { camera = c; iniciarPreview(); }
        @Override public void onDisconnected(CameraDevice c) { c.close(); camera = null; }
        @Override public void onError(CameraDevice c, int code) {
            c.close(); camera = null;
            Log.e(TAG, "scanner: erro de camera " + code);
            erro("Erro na camera (" + code + ")");
        }
    };

    private void iniciarPreview() {
        try {
            SurfaceTexture st = preview.getSurfaceTexture();
            if (st == null) return;
            st.setDefaultBufferSize(size.getWidth(), size.getHeight());
            Surface surface = new Surface(st);

            final CaptureRequest.Builder b = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            b.addTarget(surface);
            b.addTarget(reader.getSurface());
            b.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
            // Zoom central de 1,5x: a etiqueta de produto vista de longe chega com ~3 px por modulo,
            // e o EAN-13 so decodifica com nitidez acima disso. Nao custa CPU (o sensor entrega recortado).
            Rect recorte = recorteCentral();
            if (recorte != null) b.set(CaptureRequest.SCALER_CROP_REGION, recorte);

            camera.createCaptureSession(Arrays.asList(surface, reader.getSurface()),
                    new CameraCaptureSession.StateCallback() {
                        @Override public void onConfigured(CameraCaptureSession s) {
                            if (camera == null) return;
                            session = s;
                            try {
                                s.setRepeatingRequest(b.build(), null, bgHandler);
                                Log.i(TAG, "scanner nativo ativo; frame " + size.getWidth() + "x" + size.getHeight()
                                        + " recorte=" + (recorte == null ? "cheio" : recorte.width() + "x" + recorte.height()));
                            } catch (Exception e) {
                                Log.e(TAG, "scanner: falha ao iniciar preview: " + e);
                                erro("Falha ao iniciar a camera");
                            }
                        }
                        @Override public void onConfigureFailed(CameraCaptureSession s) { erro("Falha ao configurar a camera"); }
                    }, bgHandler);
        } catch (Exception e) {
            Log.e(TAG, "scanner: falha no preview: " + e);
            erro("Falha ao iniciar a camera");
        }
    }

    // Recorte central de 2/3 do sensor (equivale a um zoom optico de 1,5x na imagem entregue).
    private Rect recorteCentral() {
        if (areaAtiva == null || areaAtiva.width() < 3 || areaAtiva.height() < 3) return null;
        int w = areaAtiva.width() * 2 / 3, h = areaAtiva.height() * 2 / 3;
        int x = areaAtiva.left + (areaAtiva.width() - w) / 2;
        int y = areaAtiva.top + (areaAtiva.height() - h) / 2;
        return new Rect(x, y, x + w, y + h);
    }

    private void fecharCamera() {
        try { if (session != null) { session.close(); session = null; } } catch (Exception ignored) { }
        try { if (camera != null) { camera.close(); camera = null; } } catch (Exception ignored) { }
        try { if (reader != null) { reader.close(); reader = null; } } catch (Exception ignored) { }
        busy = false;
    }

    // ----- decodificacao -----

    private void analisar(ImageReader origem) {
        Image img = origem.acquireLatestImage();
        if (img == null) return;
        if (busy || emitted) { img.close(); return; }
        busy = true;
        try {
            int w = img.getWidth(), h = img.getHeight();
            byte[] y = copiarY(img);
            PlanarYUVLuminanceSource fonte = new PlanarYUVLuminanceSource(y, w, h, 0, 0, w, h, false);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(fonte));
            Result r = zxing.decodeWithState(bitmap);   // lanca NotFoundException quando nao ha codigo
            if (r != null) entrega(r);
        } catch (Exception ignored) {
            // NotFound e o caso normal: frame sem codigo.
        } finally {
            img.close();
            busy = false;
        }
    }

    // O plano Y pode ter rowStride maior que a largura; copiar linha a linha evita imagem embaralhada.
    private static byte[] copiarY(Image img) {
        Image.Plane p = img.getPlanes()[0];
        ByteBuffer buf = p.getBuffer();
        int w = img.getWidth(), h = img.getHeight();
        int rowStride = p.getRowStride(), pixelStride = p.getPixelStride();
        byte[] out = new byte[w * h];
        if (pixelStride == 1 && rowStride == w) {
            buf.get(out);
        } else {
            for (int y = 0; y < h; y++) {
                int base = y * rowStride;
                for (int x = 0; x < w; x++) out[y * w + x] = buf.get(base + x * pixelStride);
            }
        }
        return out;
    }

    private void entrega(Result r) {
        if (emitted) return;
        String valor = r.getText() == null ? "" : r.getText();
        String formato = r.getBarcodeFormat().name().toLowerCase(Locale.US);
        Log.i(TAG, "leitura " + formato + (multi ? " (multi)" : " (unico)") + ": " + valor);

        if (!multi) {
            emitted = true;
            bipe();
            send(R_SCAN, bundle(valor, formato, false));
            uiHandler.post(this::finish);
            return;
        }
        long agora = System.currentTimeMillis();
        if (valor.equals(lastValue) && agora - lastTime < COOLDOWN_MULTI_MS) return;
        lastValue = valor;
        lastTime = agora;
        bipe();
        send(R_SCAN, bundle(valor, formato, true));
    }

    private void bipe() {
        if (tone != null) tone.startTone(ToneGenerator.TONE_PROP_BEEP, 120);
    }

    private static Bundle bundle(String valor, String formato, boolean multiplo) {
        Bundle b = new Bundle();
        b.putString(K_VALUE, valor);
        b.putString(K_FORMAT, formato);
        b.putBoolean(K_MULTIPLE, multiplo);
        return b;
    }

    private void send(int code, Bundle b) {
        if (receiver != null) receiver.send(code, b);
    }

    private void erro(String mensagem) {
        Log.e(TAG, "scanner: " + mensagem);
        emitted = true;
        Bundle b = new Bundle();
        b.putString(K_MESSAGE, mensagem);
        send(R_ERROR, b);
        uiHandler.post(this::finish);
    }

    @Override
    public void finish() {
        if (!emitted) {
            emitted = true;
            send(R_CLOSED, null);
        }
        super.finish();
    }
}
