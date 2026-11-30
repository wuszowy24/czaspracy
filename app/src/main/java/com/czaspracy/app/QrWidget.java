package com.czaspracy.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;

import java.io.File;

/** Widget na ekran główny: kod QR (dotknięcie pokazuje go w aplikacji) i licznik czasu pracy z płomieniem. */
public class QrWidget extends AppWidgetProvider {

    static final String PREFS = "widget";
    static final String QR_FILE = "qr.bin";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            update(ctx, mgr, id);
        }
    }

    static void updateAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, QrWidget.class));
        for (int id : ids) {
            update(ctx, mgr, id);
        }
    }

    private static Bitmap loadQr(Context ctx) {
        File f = new File(ctx.getFilesDir(), QR_FILE);
        if (!f.exists()) return null;
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(f.getAbsolutePath(), o);
        int sample = 1;
        while (o.outWidth / sample > 480 || o.outHeight / sample > 480) sample *= 2;
        BitmapFactory.Options d = new BitmapFactory.Options();
        d.inSampleSize = sample;
        return BitmapFactory.decodeFile(f.getAbsolutePath(), d);
    }

    private static void update(Context ctx, AppWidgetManager mgr, int id) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long start = p.getLong("start", 0);
        long norm = p.getLong("norm", 8L * 3600000L);
        boolean working = start > 0;
        long elapsed = working ? Math.max(0, System.currentTimeMillis() - start) : 0;

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget);

        rv.setChronometer(R.id.w_time, SystemClock.elapsedRealtime() - elapsed, null, working);
        rv.setViewVisibility(R.id.w_flames, working ? View.VISIBLE : View.INVISIBLE);

        String status;
        int color;
        if (!working) {
            status = "Zgaszone";
            color = 0xFFA09384;
        } else {
            double fr = norm > 0 ? (double) elapsed / norm : 0;
            status = fr < 0.12 ? "Tli się" : fr < 0.35 ? "Rozgrzewka" : fr < 0.65 ? "Rozpędzony"
                    : fr < 1 ? "W ogniu" : fr < 1.25 ? "Biały żar" : "Płonie na maksa";
            color = fr >= 1 ? 0xFF7CC0FF : 0xFFF2A03D;
        }
        rv.setTextViewText(R.id.w_status, status);
        rv.setTextColor(R.id.w_status, color);

        Bitmap qr = loadQr(ctx);
        if (qr != null) {
            rv.setImageViewBitmap(R.id.w_qr, qr);
        } else {
            rv.setImageViewResource(R.id.w_qr, R.drawable.ic_launcher);
        }

        Intent open = new Intent(ctx, MainActivity.class);
        open.putExtra("qr", true);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.w_root, pi);
        rv.setOnClickPendingIntent(R.id.w_qr, pi);

        mgr.updateAppWidget(id, rv);
    }
}