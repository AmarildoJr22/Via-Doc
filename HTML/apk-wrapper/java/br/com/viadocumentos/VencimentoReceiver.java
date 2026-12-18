package br.com.viadocumentos;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

// Recebe o alarme agendado pelo JS e publica a notificacao nativa.
public class VencimentoReceiver extends BroadcastReceiver {

    static final String CHANNEL = "vencimentos";

    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (intent == null) return;
        notificar(ctx, intent.getIntExtra("id", 1),
                intent.getStringExtra("titulo"), intent.getStringExtra("texto"));
    }

    static boolean notificar(Context ctx, int id, String titulo, String texto) {
        try {
            if (Build.VERSION.SDK_INT >= 33
                    && ctx.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                    != PackageManager.PERMISSION_GRANTED) return false;

            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return false;

            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(CHANNEL, "Vencimentos",
                        NotificationManager.IMPORTANCE_DEFAULT);
                ch.setDescription("Alertas de validade dos produtos");
                nm.createNotificationChannel(ch);
            }

            Intent open = new Intent(ctx, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent pi = PendingIntent.getActivity(ctx, id, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            String corpo = texto == null ? "" : texto;
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(ctx, CHANNEL)
                    : new Notification.Builder(ctx);
            b.setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(titulo == null || titulo.isEmpty() ? "Via Documentos" : titulo)
                    .setContentText(corpo)
                    .setStyle(new Notification.BigTextStyle().bigText(corpo))
                    .setAutoCancel(true)
                    .setContentIntent(pi);
            nm.notify(id, b.build());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
