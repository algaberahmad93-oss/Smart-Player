package com.nexora.carplayer;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Rational;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerView;

import org.schabi.newpipe.extractor.InfoItem;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.search.SearchExtractor;
import org.schabi.newpipe.extractor.stream.StreamExtractor;
import org.schabi.newpipe.extractor.stream.StreamInfoItem;
import org.schabi.newpipe.extractor.stream.VideoStream;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private LinearLayout root;
    private LinearLayout results;
    private LinearLayout body;
    private ScrollView resultsScroll;
    private EditText searchBox;
    private PlayerView playerView;
    private ExoPlayer player;
    private TextView status;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        NewPipe.init(new CarDownloader());
        buildScreen();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(Color.WHITE);
        view.setTextSize(size);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    private void buildScreen() {
        boolean wide = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(8), dp(12), dp(8));
        root.setBackgroundColor(Color.rgb(17, 22, 29));

        TextView heading = text("مشغّل ذكي", 22);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, dp(4), 0, dp(8));
        root.addView(heading, new LinearLayout.LayoutParams(-1, dp(42)));

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchBox = new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setTextColor(Color.WHITE);
        searchBox.setHintTextColor(Color.LTGRAY);
        searchBox.setHint("ابحث عن فيديو في YouTube");
        searchBox.setTextSize(16);
        searchBox.setPadding(dp(12), 0, dp(12), 0);
        searchBox.setBackgroundColor(Color.rgb(42, 51, 63));
        searchRow.addView(searchBox, new LinearLayout.LayoutParams(0, dp(52), 1));
        Button searchButton = button("بحث");
        searchButton.setOnClickListener(v -> search());
        searchRow.addView(searchButton, new LinearLayout.LayoutParams(dp(88), dp(52)));
        root.addView(searchRow, new LinearLayout.LayoutParams(-1, dp(56)));

        status = text("اكتب اسم الفيديو ثم اضغط بحث", 13);
        status.setTextColor(Color.LTGRAY);
        root.addView(status, new LinearLayout.LayoutParams(-1, dp(34)));

        body = new LinearLayout(this);
        body.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(-1, 0, 1);

        resultsScroll = new ScrollView(this);
        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        resultsScroll.addView(results);
        if (wide) {
            body.addView(resultsScroll, new LinearLayout.LayoutParams(0, -1, 0.42f));
        }

        playerView = new PlayerView(this);
        playerView.setUseController(true);
        playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
        playerView.setBackgroundColor(Color.BLACK);
        playerView.setMinimumHeight(dp(wide ? 180 : 190));

        if (wide) {
            body.addView(playerView, new LinearLayout.LayoutParams(0, -1, 0.58f));
        } else {
            body.addView(playerView, new LinearLayout.LayoutParams(-1, dp(220)));
            body.addView(resultsScroll, new LinearLayout.LayoutParams(-1, 0, 1));
        }
        root.addView(body, bodyParams);
        setContentView(root);
        if (player != null) playerView.setPlayer(player);
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(16);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setMinHeight(dp(48));
        return b;
    }

    private void search() {
        String query = searchBox.getText().toString().trim();
        if (query.isEmpty()) return;
        status.setText("جارٍ البحث...");
        results.removeAllViews();
        worker.execute(() -> {
            try {
                SearchExtractor extractor = ServiceList.YouTube.getSearchExtractor(
                        ServiceList.YouTube.getSearchQHFactory().fromQuery(query));
                extractor.fetchPage();
                List<InfoItem> items = extractor.getInitialPage().getItems();
                runOnUiThread(() -> {
                    status.setText("نتائج البحث: " + items.size());
                    for (InfoItem item : items) {
                        if (item instanceof StreamInfoItem) {
                            StreamInfoItem video = (StreamInfoItem) item;
                            Button row = button(video.getName() + "\n" +
                                    (video.getUploaderName() == null ? "" : video.getUploaderName()));
                            row.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                            row.setPadding(dp(10), dp(4), dp(10), dp(4));
                            row.setOnClickListener(v -> play(video.getUrl()));
                            results.addView(row, new LinearLayout.LayoutParams(-1, dp(72)));
                        }
                    }
                    if (results.getChildCount() == 0) status.setText("لم تظهر نتائج. حاول مرة أخرى.");
                });
            } catch (Exception error) {
                runOnUiThread(() -> status.setText("تعذر البحث: " + error.getClass().getSimpleName()));
            }
        });
    }

    private void play(String url) {
        status.setText("جارٍ تجهيز الفيديو...");
        worker.execute(() -> {
            try {
                StreamExtractor extractor = ServiceList.YouTube.getStreamExtractor(
                        ServiceList.YouTube.getStreamLHFactory().fromUrl(url));
                extractor.fetchPage();
                List<VideoStream> streams = extractor.getVideoStreams();
                VideoStream selected = null;
                for (VideoStream stream : streams) {
                    if (!stream.isVideoOnly() && stream.getContent() != null
                            && stream.getContent().startsWith("http")) {
                        selected = stream;
                        break;
                    }
                }
                String streamUrl = selected == null ? extractor.getDashMpdUrl() : selected.getContent();
                if (streamUrl == null || streamUrl.isEmpty()) {
                    throw new IllegalStateException("No compatible video stream");
                }
                runOnUiThread(() -> startPlayer(streamUrl));
            } catch (Exception error) {
                runOnUiThread(() -> status.setText("تعذر تشغيل الفيديو: " +
                        error.getClass().getSimpleName()));
            }
        });
    }

    private void startPlayer(String url) {
        if (player == null) {
            player = new ExoPlayer.Builder(this).build();
            playerView.setPlayer(player);
            player.addListener(new Player.Listener() {
                @Override public void onPlaybackStateChanged(int state) {
                    if (state == Player.STATE_READY) status.setText("يعمل الفيديو");
                }
            });
        }
        player.setMediaItem(MediaItem.fromUri(url));
        player.prepare();
        player.play();
        status.setText("تم إرسال الفيديو إلى المشغّل");
    }

    @Override
    public void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (Build.VERSION.SDK_INT >= 26 && player != null && player.isPlaying()
                && !isInPictureInPictureMode()) {
            PictureInPictureParams params = new PictureInPictureParams.Builder()
                    .setAspectRatio(new Rational(16, 9)).build();
            enterPictureInPictureMode(params);
        }
    }

    @Override
    public void onPictureInPictureModeChanged(boolean inPip, Configuration newConfig) {
        super.onPictureInPictureModeChanged(inPip, newConfig);
        if (inPip && root != null) {
            for (int i = 0; i < root.getChildCount(); i++) {
                View child = root.getChildAt(i);
                child.setVisibility(child == body ? View.VISIBLE : View.GONE);
            }
            if (resultsScroll != null) resultsScroll.setVisibility(View.GONE);
            if (playerView != null) playerView.setLayoutParams(
                    new LinearLayout.LayoutParams(-1, -1));
        } else if (root != null) {
            buildScreen();
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        buildScreen();
    }

    @Override
    protected void onDestroy() {
        if (player != null) {
            player.release();
            player = null;
        }
        worker.shutdownNow();
        super.onDestroy();
    }
}
