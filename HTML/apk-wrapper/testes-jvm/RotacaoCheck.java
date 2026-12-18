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
 * Prova o que motivou a correcao de orientacao: com o frame do sensor "deitado", o leitor 1D
 * nao acha o EAN-13 (varre linhas horizontais); depois do giro de 90 graus, acha.
 * Usa a MESMA matematica de girar90 do ScannerActivity.
 */
public class RotacaoCheck {
    static final int FW = 1920, FH = 1080;

    public static void main(String[] args) throws Exception {
        BufferedImage codigo = ImageIO.read(new File(args[0]));
        MultiFormatReader reader = new MultiFormatReader();
        Map<DecodeHintType, Object> hints = new EnumMap<DecodeHintType, Object>(DecodeHintType.class);
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        hints.put(DecodeHintType.POSSIBLE_FORMATS, EnumSet.of(BarcodeFormat.EAN_13, BarcodeFormat.EAN_8,
                BarcodeFormat.UPC_A, BarcodeFormat.UPC_E));
        reader.setHints(hints);

        // codigo horizontal no mundo -> aparece deitado (girado 90) no frame
        byte[] cru = compositarDeitado(codigo, 420);
        System.out.println("deitado (cru)      -> " + decodificar(reader, cru, FW, FH));
        byte[] emPe = girar90(cru, FW, FH, true);
        System.out.println("apos girar90        -> " + decodificar(reader, emPe, FH, FW));

        if (!decodificar(reader, emPe, FH, FW).startsWith("OK")) {
            System.out.println("FALHOU: o giro nao recuperou o codigo");
            System.exit(1);
        }
    }

    static String decodificar(MultiFormatReader reader, byte[] y, int w, int h) {
        try {
            Result r = reader.decodeWithState(new BinaryBitmap(new HybridBinarizer(
                    new PlanarYUVLuminanceSource(y, w, h, 0, 0, w, h, false))));
            return "OK " + r.getBarcodeFormat() + " " + r.getText();
        } catch (Exception e) {
            return "FALHOU (" + e.getClass().getSimpleName() + ")";
        }
    }

    // Mesma matematica do ScannerActivity.girar90.
    static byte[] girar90(byte[] y, int w, int h, boolean horario) {
        byte[] out = new byte[w * h];
        for (int j = 0; j < h; j++) {
            int linha = j * w;
            for (int i = 0; i < w; i++) {
                int dx = horario ? (h - 1 - j) : j;
                int dy = horario ? i : (w - 1 - i);
                out[dy * h + dx] = y[linha + i];
            }
        }
        return out;
    }

    static byte[] compositarDeitado(BufferedImage codigo, int largura) {
        int alt = Math.max(1, (int) Math.round(codigo.getHeight() * (largura / (double) codigo.getWidth())));
        BufferedImage c = new BufferedImage(largura, alt, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = c.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(codigo, 0, 0, largura, alt, null);
        g.dispose();

        BufferedImage frame = new BufferedImage(FW, FH, BufferedImage.TYPE_INT_RGB);
        Graphics2D fg = frame.createGraphics();
        fg.setColor(new java.awt.Color(236, 236, 234));
        fg.fillRect(0, 0, FW, FH);
        fg.translate(FW / 2.0, FH / 2.0);
        fg.rotate(Math.PI / 2);                     // codigo deitado no frame
        fg.drawImage(c, -largura / 2, -alt / 2, null);
        fg.dispose();

        byte[] y = new byte[FW * FH];
        for (int j = 0; j < FH; j++)
            for (int k = 0; k < FW; k++) {
                int p = frame.getRGB(k, j);
                y[j * FW + k] = (byte) Math.round(0.299 * ((p >> 16) & 255) + 0.587 * ((p >> 8) & 255) + 0.114 * (p & 255));
            }
        return y;
    }
}