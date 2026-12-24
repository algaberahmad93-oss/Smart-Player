package com.floattube.minimal;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    private WindowManager wm;
    private View overlay;
    private WindowManager.LayoutParams params;

    static String extractVideoId(String input) {
        if (input == null || input.isEmpty()) return null;
        if (input.matches("[A-Za-z0-9_-]{11}")) return input;
        try {
            UriParts p = new UriParts(input);
            String id = p.id;
            return id != null && id.matches("[A-Za-z0-9_-]{11}") ? id : null;
        } catch (Exception e) { return null; }
    }
    private static class UriParts {
        final String id;
        UriParts(String s) {
            android.net.Uri u = android.net.Uri.parse(s);
            String v = u.getQueryParameter("v");
            if (v == null && u.getHost() != null && u.getHost().contains("youtu.be")) v = u.getLastPathSegment();
            if (v == null && u.getPathSegments().size() >= 2 && "embed".equals(u.getPathSegments().get(0))) v = u.getPathSegments().get(1);
            id = v;
        }
    }

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("float_player", "Floating player", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
            Notification n = new Notification.Builder(this, "float_player").setContentTitle("FloatTube Mini").setContentText("مشغل النافذة العائمة يعمل").setSmallIcon(android.R.drawable.ic_media_play).build();
            startForeground(7, n);
        }
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String id = intent == null ? null : intent.getStringExtra("video_id");
        if (id != null) showPlayer(id);
        return START_NOT_STICKY;
    }

    private void showPlayer(String id) {
        if (overlay != null) { try { wm.removeView(overlay); } catch (Exception ignored) {} }
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.BLACK);
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(Color.rgb(28,28,28));
        TextView label = new TextView(this);
        label.setText("FloatTube Mini"); label.setTextColor(Color.WHITE); label.setPadding(10,4,10,4);
        bar.addView(label, new LinearLayout.LayoutParams(0, 44, 1));
        Button close = new Button(this); close.setText("×");
        bar.addView(close, new LinearLayout.LayoutParams(52, 44));
        panel.addView(bar);
        WebView web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient());
        web.loadDataWithBaseURL("https://www.youtube.com", "<!doctype html><meta name='viewport' content='width=device-width,initial-scale=1'><style>html,body{margin:0;background:#000;height:100%;}iframe{border:0;width:100%;height:100%;}</style><iframe src='https://www.youtube.com/embed/"+id+"?autoplay=1&playsinline=1' allow='autoplay; encrypted-media; picture-in-picture' allowfullscreen></iframe>", "text/html", "UTF-8", null);
        panel.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(520, 310, type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.LEFT;
        overlay = panel;
        close.setOnClickListener(v -> stopSelf());
        bar.setOnTouchListener(new View.OnTouchListener() {
            int sx, sy; float tx, ty;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) { sx=params.x; sy=params.y; tx=e.getRawX(); ty=e.getRawY(); return true; }
                if (e.getAction() == MotionEvent.ACTION_MOVE) { params.x=sx+(int)(e.getRawX()-tx); params.y=sy+(int)(e.getRawY()-ty); wm.updateViewLayout(overlay,params); return true; }
                return true;
            }
        });
        try { wm.addView(overlay, params); } catch (Exception e) { stopSelf(); }
    }

    @Override public void onDestroy() {
        if (overlay != null) { try { wm.removeView(overlay); } catch (Exception ignored) {} overlay = null; }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
