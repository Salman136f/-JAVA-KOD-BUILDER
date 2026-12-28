package com.salman.javakod;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ProgressBar;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {

    private static final String SERVER =
        "https://salman-ai-server.mehrdad-1-hashemi.workers.dev";

    private final int BG = Color.rgb(13, 17, 28);
    private final int PANEL = Color.rgb(24, 31, 47);
    private final int BLUE = Color.rgb(67, 117, 255);
    private final int GREEN = Color.rgb(35, 190, 130);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(160, 173, 195);

    private LinearLayout root, messages, timerCard;
    private EditText input;
    private TextView status, timerValue, timerStage;
    private Button buildButton, downloadButton;
    private ProgressBar buildProgress;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private volatile boolean building = false;
    private int pollCount = 0;
    private String downloadUrl = "";

    private long buildStartTime = 0;
    private boolean timerRunning = false;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!timerRunning) return;

            long elapsed = (SystemClock.elapsedRealtime() - buildStartTime) / 1000;

            long minutes = elapsed / 60;
            long seconds = elapsed % 60;

            if (timerValue != null) {
                timerValue.setText(
                    String.format("%02d:%02d", minutes, seconds)
                );
            }

            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        createInterface();

        addMessage(
            "سلام! من JAVA KOD هستم. 🤖\n\n" +
            "درخواستت را بنویس تا در کدنویسی و ساخت برنامه اندروید کمکت کنم.",
            false
        );

        checkServer();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private Button makeButton(String title, int color) {
        Button b = new Button(this);
        b.setText(title);
        b.setTextColor(WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(shape(color, 24));
        b.setPadding(12, 8, 12, 8);
        return b;
    }

    private void createInterface() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(16, 12, 16, 10);
        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(15, 12, 15, 12);
        header.setBackground(shape(PANEL, 20));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);

        TextView title = text("JAVA KOD", 22, WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);

        TextView subtitle = text("دستیار هوشمند برنامه‌نویسی", 12, MUTED);

        titleBox.addView(title);
        titleBox.addView(subtitle);

        header.addView(titleBox, new LinearLayout.LayoutParams(0, -2, 1));

        TextView logo = text("✦", 30, BLUE);
        logo.setGravity(Gravity.CENTER);
        header.addView(logo, new LinearLayout.LayoutParams(45, 45));

        root.addView(header);

        status = text("● در حال اتصال به سرور...", 12, MUTED);
        status.setPadding(8, 10, 8, 10);
        root.addView(status);

        createTimerCard();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackground(shape(PANEL, 20));

        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(12, 15, 12, 15);

        scroll.addView(messages);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        downloadButton = makeButton("⬇ دانلود فایل خروجی APK", GREEN);
        downloadButton.setVisibility(View.GONE);

        downloadButton.setOnClickListener(v -> {
            if (!downloadUrl.isEmpty()) {
                try {
                    startActivity(new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(downloadUrl)
                    ));
                } catch (Exception e) {
                    addMessage("باز کردن لینک دانلود ناموفق بود.", false);
                }
            }
        });

        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
        dp.setMargins(0, 10, 0, 5);
        root.addView(downloadButton, dp);

        LinearLayout inputPanel = new LinearLayout(this);
        inputPanel.setOrientation(LinearLayout.VERTICAL);
        inputPanel.setPadding(10, 10, 10, 10);
        inputPanel.setBackground(shape(PANEL, 20));

        input = new EditText(this);
        input.setTextColor(WHITE);
        input.setHintTextColor(MUTED);
        input.setHint("درخواستت رو اینجا بنویس...");
        input.setTextSize(15);
        input.setGravity(Gravity.TOP | Gravity.RIGHT);
        input.setMinLines(2);
        input.setMaxLines(5);
        input.setPadding(12, 10, 12, 10);
        input.setBackground(shape(BG, 14));

        inputPanel.addView(input, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setGravity(Gravity.CENTER_VERTICAL);

        Button sendButton = makeButton("ارسال پیام", BLUE);
        buildButton = makeButton("⚙ ساخت APK", GREEN);

        buttons.addView(sendButton, new LinearLayout.LayoutParams(0, -2, 1));

        View space = new View(this);
        buttons.addView(space, new LinearLayout.LayoutParams(10, 1));

        buttons.addView(buildButton, new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.setMargins(0, 9, 0, 0);
        inputPanel.addView(buttons, bp);

        root.addView(inputPanel);

        sendButton.setOnClickListener(v -> sendMessage());
        buildButton.setOnClickListener(v -> buildProject());
    }

    private void createTimerCard() {

        timerCard = new LinearLayout(this);
        timerCard.setOrientation(LinearLayout.VERTICAL);
        timerCard.setPadding(16, 12, 16, 12);
        timerCard.setBackground(shape(Color.rgb(28, 43, 68), 18));
        timerCard.setVisibility(View.GONE);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = text("⚙  وضعیت ساخت برنامه", 14, WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);

        timerValue = text("00:00", 23, GREEN);
        timerValue.setTypeface(Typeface.DEFAULT_BOLD);
        timerValue.setGravity(Gravity.CENTER);

        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        top.addView(timerValue, new LinearLayout.LayoutParams(-2, -2));

        timerCard.addView(top);

        timerStage = text("در حال آماده‌سازی...", 12, MUTED);
        timerStage.setPadding(0, 8, 0, 5);
        timerCard.addView(timerStage);

        buildProgress = new ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        );

        buildProgress.setIndeterminate(true);
        buildProgress.setProgress(0);

        LinearLayout.LayoutParams pp =
            new LinearLayout.LayoutParams(-1, 8);

        pp.setMargins(0, 8, 0, 2);
        timerCard.addView(buildProgress, pp);

        LinearLayout.LayoutParams cp =
            new LinearLayout.LayoutParams(-1, -2);

        cp.setMargins(0, 0, 0, 10);
        root.addView(timerCard, cp);
    }

    private void startBuildTimer() {
        timerRunning = true;
        buildStartTime = SystemClock.elapsedRealtime();

        timerCard.setVisibility(View.VISIBLE);
        timerStage.setText("در حال ارسال پروژه به سرور...");
        timerValue.setText("00:00");

        buildProgress.setIndeterminate(true);
        handler.removeCallbacks(timerRunnable);
        handler.post(timerRunnable);
    }

    private void updateBuildStage(String stage) {
        if (timerStage != null) {
            timerStage.setText(stage);
        }
    }

    private void stopBuildTimer(boolean success) {
        timerRunning = false;
        handler.removeCallbacks(timerRunnable);

        if (buildProgress != null) {
            buildProgress.setIndeterminate(false);
            buildProgress.setProgress(success ? 100 : 0);
        }

        if (timerStage != null) {
            timerStage.setText(
                success ? "ساخت برنامه با موفقیت تمام شد ✓" : "ساخت برنامه متوقف شد"
            );
        }
    }

    private void addMessage(String message, boolean user) {
        LinearLayout line = new LinearLayout(this);
        line.setGravity(user ? Gravity.RIGHT : Gravity.LEFT);
        line.setPadding(0, 5, 0, 5);

        TextView bubble = text(message, 14, WHITE);
        bubble.setGravity(Gravity.RIGHT);
        bubble.setPadding(14, 11, 14, 11);
        bubble.setMaxWidth(
            (int)(getResources().getDisplayMetrics().widthPixels * 0.78)
        );
        bubble.setBackground(shape(user ? BLUE : BG, 18));

        line.addView(bubble);
        messages.addView(line);

        if (messages.getParent() instanceof ScrollView) {
            ScrollView scroll = (ScrollView) messages.getParent();
            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        }
    }

    private void setStatus(String message, int color) {
        status.setText("● " + message);
        status.setTextColor(color);
    }

    private void hideKeyboard() {
        try {
            InputMethodManager imm =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
        } catch (Exception ignored) {}
    }

    private void sendMessage() {
        String message = input.getText().toString().trim();
        if (message.isEmpty()) return;

        input.setText("");
        hideKeyboard();
        addMessage(message, true);
        setStatus("در حال دریافت پاسخ هوش مصنوعی...", BLUE);

        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("message", message);

                JSONObject result = request(SERVER + "/chat", body);
                String reply = result.optString("reply", "پاسخی دریافت نشد.");

                handler.post(() -> {
                    addMessage(reply, false);
                    setStatus("سرور آماده است", GREEN);
                });

            } catch (Exception e) {
                handler.post(() -> {
                    addMessage("خطا در ارتباط با سرور:\n" + e.getMessage(), false);
                    setStatus("خطا در ارتباط", Color.RED);
                });
            }
        }).start();
    }

    private void buildProject() {
        if (building) {
            addMessage("ساخت پروژه در حال انجام است؛ لطفاً صبر کن.", false);
            return;
        }

        String message = input.getText().toString().trim();

        if (message.isEmpty()) {
            addMessage("اول توضیح بده چه برنامه‌ای می‌خواهی بسازم.", false);
            return;
        }

        input.setText("");
        hideKeyboard();
        addMessage("درخواست ساخت پروژه:\n" + message, true);

        building = true;
        pollCount = 0;
        downloadUrl = "";

        downloadButton.setVisibility(View.GONE);
        buildButton.setEnabled(false);
        buildButton.setText("در حال ارسال...");

        startBuildTimer();
        setStatus("در حال ارسال پروژه به GitHub...", BLUE);

        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("message", message);

                JSONObject result = request(SERVER + "/build", body);

                if (!result.optBoolean("success", false)) {
                    throw new Exception(result.optString("error", "خطای ساخت"));
                }

                String sha = result.optString("commit", "");

                if (sha.isEmpty()) {
                    throw new Exception("شناسه پروژه دریافت نشد.");
                }

                handler.post(() -> {
                    addMessage(
                        "پروژه به GitHub ارسال شد.\nاکنون ساخت APK شروع می‌شود.",
                        false
                    );

                    updateBuildStage("در حال ساخت فایل APK...");
                    setStatus("در حال ساخت APK...", BLUE);
                    buildButton.setText("در حال ساخت...");

                    pollStatus(sha);
                });

            } catch (Exception e) {
                handler.post(() -> {
                    addMessage("خطای ساخت پروژه:\n" + e.getMessage(), false);
                    finishBuild(false);
                    setStatus("ساخت ناموفق", Color.RED);
                });
            }
        }).start();
    }

    private void pollStatus(String sha) {
        if (pollCount >= 120) {
            addMessage("زمان انتظار تمام شد. وضعیت را در GitHub بررسی کن.", false);
            finishBuild(false);
            setStatus("زمان انتظار تمام شد", Color.RED);
            return;
        }

        pollCount++;

        new Thread(() -> {
            try {
                JSONObject result = request(
                    SERVER + "/status?sha=" + Uri.encode(sha),
                    null
                );

                String state = result.optString("status", "waiting");

                handler.post(() -> {
                    if ("success".equals(state)) {
                        downloadUrl = result.optString("download", "");

                        if (!downloadUrl.isEmpty()) {
                            downloadButton.setVisibility(View.VISIBLE);

                            addMessage(
                                "🎉 ساخت APK با موفقیت انجام شد!\nروی دکمه دانلود بزن.",
                                false
                            );

                            setStatus("ساخت APK موفق بود", GREEN);
                        } else {
                            addMessage("لینک دانلود دریافت نشد.", false);
                            setStatus("لینک دانلود موجود نیست", Color.RED);
                        }

                        finishBuild(true);

                    } else if ("failed".equals(state) || "missing".equals(state)) {
                        addMessage(
                            result.optString("message", "ساخت APK ناموفق بود."),
                            false
                        );

                        finishBuild(false);
                        setStatus("ساخت ناموفق", Color.RED);

                    } else {
                        updateBuildStage(
                            result.optString("message", "در حال ساخت APK...")
                        );

                        setStatus("در حال ساخت APK...", BLUE);
                        handler.postDelayed(() -> pollStatus(sha), 5000);
                    }
                });

            } catch (Exception e) {
                handler.post(() -> {
                    addMessage("خطا در بررسی وضعیت:\n" + e.getMessage(), false);
                    finishBuild(false);
                    setStatus("خطا در بررسی ساخت", Color.RED);
                });
            }
        }).start();
    }

    private void finishBuild(boolean success) {
        building = false;

        stopBuildTimer(success);

        buildButton.setEnabled(true);
        buildButton.setText("⚙ ساخت APK");
    }

    private void checkServer() {
        new Thread(() -> {
            try {
                JSONObject result = request(SERVER + "/", null);

                handler.post(() -> {
                    if ("online".equals(result.optString("status"))) {
                        setStatus(
                            "سرور آنلاین است | نسخه " +
                            result.optString("version", ""),
                            GREEN
                        );
                    } else {
                        setStatus("وضعیت سرور نامشخص", Color.RED);
                    }
                });

            } catch (Exception e) {
                handler.post(() -> setStatus("سرور در دسترس نیست", Color.RED));
            }
        }).start();
    }

    private JSONObject request(String address, JSONObject data) throws Exception {
        HttpURLConnection connection = null;

        try {
            URL url = new URL(address);
            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(data == null ? "GET" : "POST");
            connection.setConnectTimeout(60000);
            connection.setReadTimeout(120000);
            connection.setRequestProperty("Accept", "application/json");

            if (data != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                );

                byte[] bytes = data.toString().getBytes("UTF-8");

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(bytes);
                    output.flush();
                }
            }

            int code = connection.getResponseCode();

            InputStream stream = code >= 200 && code < 400
                ? connection.getInputStream()
                : connection.getErrorStream();

            StringBuilder response = new StringBuilder();

            if (stream != null) {
                try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, "UTF-8"))) {

                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }
            }

            if (code < 200 || code >= 400) {
                throw new Exception("HTTP " + code + ": " + response);
            }

            return new JSONObject(response.toString());

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
