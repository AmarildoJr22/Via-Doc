package br.com.viadocumentos;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import android.webkit.JavascriptInterface;

import org.json.JSONArray;
import org.json.JSONObject;

// Ponte JS -> alarmes nativos dos alertas de validade.
public class NotificacoesBridge {

    private static final String PREFS = "venc_alarmes";
    private final Context ctx;

    public NotificacoesBridge(Context ctx) {
        this.ctx = ctx;
    }

    @JavascriptInterface
    public void agendarVencimentos(String json) {
        try {
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;

            // Reagendamento completo: cancela os alarmes anteriores para nao notificar
            // produto excluido ou com validade alterada.
            SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String antigos = sp.getString("ids", "");
            if (!antigos.isEmpty()) {
                for (String s : antigos.split(",")) {
                    try {
                        int id = Integer.parseInt(s);
                        am.cancel(pending(ctx, id, new Intent(ctx, VencimentoReceiver.class), 0));
                    } catch (Exception ignored) { }
                }
            }

            JSONArray arr = new JSONArray(json == null ? "[]" : json);
            StringBuilder novos = new StringBuilder();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                long quando = o.optLong("quando", 0);
                if (quando <= System.currentTimeMillis()) continue;
                int id = o.optInt("id", Math.abs((o.optString("texto", "") + quando).hashCode()));
                Intent it = new Intent(ctx, VencimentoReceiver.class);
                it.putExtra("titulo", o.optString("titulo", "Via Documentos"));
                it.putExtra("texto", o.optString("texto", ""));
                it.putExtra("id", id);
                PendingIntent pi = PendingIntent.getBroadcast(ctx, id, it,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                    am.set(AlarmManager.RTC_WAKEUP, quando, pi);
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, pi);
                }
                if (novos.length() > 0) novos.append(',');
                novos.append(id);
            }
            sp.edit().putString("ids", novos.toString()).apply();
            Log.i("ViaTeste", "alertas de validade agendados: " + arr.length());
        } catch (Exception e) {
            Log.e("ViaTeste", "falha ao agendar alertas de validade", e);
        }
    }

    private static PendingIntent pending(Context ctx, int id, Intent it, int flags) {
        return PendingIntent.getBroadcast(ctx, id, it,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @JavascriptInterface
    public boolean notificarAgora(String titulo, String texto) {
        return VencimentoReceiver.notificar(ctx,
                Math.abs((titulo + texto + System.currentTimeMillis()).hashCode()),
                titulo, texto);
    }
}
