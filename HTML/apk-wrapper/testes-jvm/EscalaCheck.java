import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

/**
 * Mede se o ZXing acha o codigo quando ele ocupa pouco espaco num frame 1920x1080
 * (etiqueta de produto vista de longe) — o caso que falhou no celular, embora
 * boleto/DANFE (codigo grande no quadro) funcionem.
 *
 * Uso: java EscalaCheck <imagem.png> <formato> [larguraPx ...]
 *   formato: ean13 | qr
 */
public class EscalaCheck {
    static final int FW = 1920, FH = 1080;

    public static void main(String[] args) throws Exception {
        BufferedImage codigo = ImageIO.read(new File(args[0]));
        String tipo = args[1];
        EnumSet<BarcodeFormat> formatos = "qr".equals(tipo)
                ? EnumSet.of(BarcodeFormat.QR_CODE)
                : "ean".equals(tipo)
                    ? EnumSet.of(BarcodeFormat.EAN_13, BarcodeFormat.EAN_8,
                                 BarcodeFormat.UPC_A, BarcodeFormat.UPC_E)
                    : EnumSet.of(BarcodeFormat.CODE_128);

        MultiFormatReader reader = new MultiFormatReader();
        Map<DecodeHintType, Object> hints = new EnumMap<DecodeHintType, Object>(DecodeHintType.class);
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        hints.put(DecodeHintType.POSSIBLE_FORMATS, formatos);
        reader.setHints(hints);

        for (int i = 2; i < args.length; i++) {
            int largura = Integer.parseInt(args[i]);
            for (int blur : new int[]{0, 1}) {
                byte[] y = compositar(codigo, largura, blur);
                String r;
                try {
                    Result res = reader.decodeWithState(new BinaryBitmap(
                            new HybridBinarizer(new PlanarYUVLuminanceSource(y, FW, FH, 0, 0, FW, FH, false))));
                    r = res.getBarcodeFormat() + " " + res.getText();
                } catch (Exception e) {
                    r = "FALHOU (" + e.getClass().getSimpleName() + ")";
                }
                System.out.println("largura=" + largura + "px blur=" + blur + " -> " + r);
            }
        }
    }

    // Fundo cinza claro (parede/mesa) + codigo centralizado, escala preservada.
    static byte[] compositar(BufferedImage codigo, int largura, int blur) {
        int alt = Math.max(1, (int) Math.round(codigo.getHeight() * (largura / (double) codigo.getWidth())));
        BufferedImage c = new BufferedImage(largura, alt, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = c.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(codigo, 0, 0, largura, alt, null);
        g.dispose();

        BufferedImage frame = new BufferedImage(FW, FH, BufferedImage.TYPE_INT_RGB);
        Graphics2D fg = frame.createGraphics();
        fg.setColor(new java.awt.Color(232, 232, 230));
        fg.fillRect(0, 0, FW, FH);
        fg.drawImage(c, (FW - largura) / 2, (FH - alt) / 2, null);
        fg.dispose();

        byte[] y = new byte[FW * FH];
        float[][] cinza = new float[FH][FW];
        for (int j = 0; j < FH; j++)
            for (int k = 0; k < FW; k++) {
                int p = frame.getRGB(k, j);
                cinza[j][k] = (float) (0.299 * ((p >> 16) & 255) + 0.587 * ((p >> 8) & 255) + 0.114 * (p & 255));
            }
        if (blur > 0) cinza = boxBlur(cinza, blur);
        for (int j = 0; j < FH; j++)
            for (int k = 0; k < FW; k++)
                y[j * FW + k] = (byte) Math.max(0, Math.min(255, Math.round(cinza[j][k])));
        return y;
    }

    static float[][] boxBlur(float[][] src, int raio) {
        int h = src.length, w = src[0].length;
        float[][] out = new float[h][w];
        for (int j = 0; j < h; j++)
            for (int k = 0; k < w; k++) {
                float soma = 0; int n = 0;
                for (int dy = -raio; dy <= raio; dy++) {
                    int yy = j + dy; if (yy < 0 || yy >= h) continue;
                    for (int dx = -raio; dx <= raio; dx++) {
                        int xx = k + dx; if (xx < 0 || xx >= w) continue;
                        soma += src[yy][xx]; n++;
                    }
                }
                out[j][k] = soma / n;
            }
        return out;
    }
}