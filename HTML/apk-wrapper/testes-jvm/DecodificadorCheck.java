import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.EnumMap;
import java.util.Map;

/**
 * Auto-checagem do decodificador: usa o MESMO jar e as MESMAS opcoes do ScannerActivity
 * (TRY_HARDER, sem POSSIBLE_FORMATS) sobre as imagens de teste reais.
 * Uso: java -cp "libs/zxing-core-3.5.3.jar;." DecodificadorCheck <imagem> [imagem...]
 */
public class DecodificadorCheck {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) { System.out.println("sem imagens"); System.exit(2); }

        MultiFormatReader reader = new MultiFormatReader();
        Map<DecodeHintType, Object> hints = new EnumMap<DecodeHintType, Object>(DecodeHintType.class);
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        reader.setHints(hints);

        int falhas = 0;
        for (String caminho : args) {
            File f = new File(caminho);
            try {
                BufferedImage img = ImageIO.read(f);
                int w = img.getWidth(), h = img.getHeight();
                int[] px = img.getRGB(0, 0, w, h, null, 0, w);
                LuminanceSource fonte = new RGBLuminanceSource(w, h, px);
                BinaryBitmap bmp = new BinaryBitmap(new HybridBinarizer(fonte));
                Result r = reader.decodeWithState(bmp);
                System.out.println("OK    " + f.getName() + " [" + w + "x" + h + "] -> "
                        + r.getBarcodeFormat() + " : " + r.getText());
            } catch (Exception e) {
                falhas++;
                System.out.println("FALHA " + f.getName() + " -> " + e.getClass().getSimpleName());
            }
        }
        System.out.println(falhas == 0 ? "TODOS OK" : falhas + " FALHA(S)");
        if (falhas > 0) System.exit(1);
    }
}
