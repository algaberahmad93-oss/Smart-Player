package com.floattube.minimal;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private EditText videoInput;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 24, 20, 20);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("FloatTube Mini – تجربة أولية");
        title.setTextSize(21);
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        videoInput = new EditText(this);
        videoInput.setSingleLine(true);
        videoInput.setHint("ألصق رابط فيديو YouTube هنا");
        root.addView(videoInput, new LinearLayout.LayoutParams(-1, -2));

        Button search = new Button(this);
        search.setText("بحث في YouTube");
        search.setOnClickListener(v -> {
            String q = videoInput.getText().toString().trim();
            if (q.isEmpty()) { videoInput.setError("اكتب كلمة البحث أولاً"); return; }
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(q)));
            startActivity(i);
        });
        root.addView(search, new LinearLayout.LayoutParams(-1, -2));

        Button play = new Button(this);
        play.setText("تشغيل في نافذة عائمة");
        play.setOnClickListener(v -> {
            String id = OverlayService.extractVideoId(videoInput.getText().toString().trim());
            if (id == null) { videoInput.setError("ألصق رابط فيديو أو معرّف الفيديو"); return; }
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
                Toast.makeText(this, "اسمح بالظهور فوق التطبيقات ثم ارجع واضغط تشغيل", Toast.LENGTH_LONG).show();
                return;
            }
            Intent service = new Intent(this, OverlayService.class).putExtra("video_id", id);
            startForegroundService(service);
        });
        root.addView(play, new LinearLayout.LayoutParams(-1, -2));

        TextView note = new TextView(this);
        note.setText("نسخة اختبار: البحث يفتح YouTube في المتصفح. الصق رابط الفيديو هنا لتجربة النافذة العائمة. تسجيل الدخول غير مفعّل بعد.");
        note.setTextSize(14);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.topMargin = 18;
        root.addView(note, np);
        setContentView(root);
    }
}
