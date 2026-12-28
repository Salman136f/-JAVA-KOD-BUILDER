
package com.salman.javakod;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {

    private final String SERVER =
        "https://salman-ai-server.mehrdad-1-hashemi.workers.dev";

    private final int BG = Color.rgb(13, 17, 28);
    private final int PANEL = Color.rgb(24, 31, 47);
    private final int BLUE = Color.rgb(67, 117, 255);
    private final int GREEN = Color.rgb(35, 190, 130);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(160, 173, 195);

    private LinearLayout root;
    private LinearLayout messages;
    private EditText input;
    private TextView status;
    private Button buildButton;
    private Button downloadButton;

    private final Handler handler =
        new Handler(Looper.getMainLooper());

    private boolean building = false;
    private int pollCount = 0;
    private String downloadUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);

        createInterface();

        addMessage(
            "سلام! من JAVA KOD هستم. 🤖\n\n" +
            "درخواستت رو بنویس. می‌تونم در کدنویسی و ساخت پروژه‌های اندروید کمکت کنم.",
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
        b.setPadding(16, 8, 16, 8);
        return b;
    }

    private void createInterface() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(16, 12, 16, 10);

        setContentView(root);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(15, 12, 15, 12);
        header.setBackground(shape(PANEL, 20));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);

        TextView title = text("JAVA KOD", 22, WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);

        TextView subtitle = text(
            "دستیار هوشمند برنامه‌نویسی",
            12,
            MUTED
        );

        titleBox.addView(title);
        titleBox.addView(subtitle);

        header.addView(titleBox,
            new LinearLayout.LayoutParams(0, -2, 1));

        TextView logo = text("✦", 30, BLUE);
        logo.setGravity(Gravity.CENTER);
        header.addView(logo,
            new LinearLayout.LayoutParams(45, 45));

        root.addView(header);

        // Server status
        status = text("● در حال اتصال به سرور...", 12, MUTED);
        status.setPadding(8, 10, 8, 10);
        root.addView(status);

        // Chat area
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackground(shape(PANEL, 20));
        scroll.setClipToOutline(true);

        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(12, 15, 12, 15);

        scroll.addView(messages);

        root.addView(scroll,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            ));

        // Download button
        downloadButton = makeButton(
            "⬇ دانلود فایل خروجی APK",
            GREEN
        );

        downloadButton.setVisibility(View.GONE);

        downloadButton.setOnClickListener(v -> {
            if (!downloadUrl.isEmpty()) {
                try {
                    Intent intent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(downloadUrl)
                    );
                    startActivity(intent);
                } catch (Exception e) {
                    addMessage("باز کردن لینک دانلود ناموفق بود.", false);
                }
            }
        });

        LinearLayout.LayoutParams downloadParams =
            new LinearLayout.LayoutParams(-1, -2);

        downloadParams.setMargins(0, 10, 0, 5);
        root.addView(downloadButton, downloadParams);

        // Input panel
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

        inputPanel.addView(input,
            new LinearLayout.LayoutParams(-1, -2));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        buttons.setOrientation(LinearLayout.HORIZONTAL);

        Button sendButton = makeButton("ارسال پیام", BLUE);
        buildButton = makeButton("⚙ ساخت APK", GREEN);

        buttons.addView(sendButton,
            new LinearLayout.LayoutParams(0, -2, 1));

        View space = new View(this);
        buttons.addView(space,
            new LinearLayout.LayoutParams(10, 1));

        buttons.addView(buildButton,
            new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout.LayoutParams buttonsParams =
            new LinearLayout.LayoutParams(-1, -2);

        buttonsParams.setMargins(0, 9, 0, 0);
        inputPanel.addView(buttons, buttonsParams);

        root.addView(inputPanel);

        sendButton.setOnClickListener(v -> sendMessage());
        buildButton.setOnClickListener(v -> buildProject());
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

        bubble.setBackground(
            shape(user ? BLUE : BG, 18)
        );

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
                (InputMethodManager) getSystemService(
                    Context.INPUT_METHOD_SERVICE
                );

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

                JSONObject result = request(
                    SERVER + "/chat",
                    body
                );

                String reply = result.optString(
                    "reply",
                    "پاسخی دریافت نشد."
                );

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
        setStatus("در حال ارسال پروژه به GitHub...", BLUE);

        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("message", message);

                JSONObject result = request(
                    SERVER + "/build",
                    body
                );

                if (!result.optBoolean("success", false)) {
                    throw new Exception(result.optString("error", "خطای ساخت"));
                }

                String sha = result.optString("commit", "");

                if (sha.isEmpty()) {
                    throw new Exception("شناسه پروژه از سرور دریافت نشد.");
                }

                handler.post(() -> {
                    addMessage(
                        "پروژه به GitHub ارسال شد.\nاکنون ساخت APK شروع می‌شود.",
                        false
                    );

                    setStatus("در حال ساخت APK...", BLUE);
                    buildButton.setText("در حال ساخت...");
                    pollStatus(sha);
                });

            } catch (Exception e) {
                handler.post(() -> {
                    addMessage("خطای ساخت پروژه:\n" + e.getMessage(), false);
                    finishBuild();
                    setStatus("ساخت ناموفق", Color.RED);
                });
            }
        }).start();
    }

    private void pollStatus(String sha) {

        if (pollCount >= 120) {
            addMessage("زمان انتظار ساخت تمام شد. وضعیت را در GitHub بررسی کن.", false);
            finishBuild();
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
                            addMessage("ساخت موفق بود، اما لینک دانلود دریافت نشد.", false);
                            setStatus("لینک دانلود موجود نیست", Color.RED);
                        }

                        finishBuild();

                    } else if ("failed".equals(state) ||
                               "missing".equals(state)) {

                        addMessage(
                            result.optString("message", "ساخت APK ناموفق بود."),
                            false
                        );

                        finishBuild();
                        setStatus("ساخت ناموفق", Color.RED);

                    } else {

                        String message = result.optString(
                            "message",
                            "در حال ساخت APK..."
                        );

                        setStatus(message, BLUE);

                        handler.postDelayed(
                            () -> pollStatus(sha),
                            5000
                        );
                    }
                });

            } catch (Exception e) {
                handler.post(() -> {
                    addMessage("خطا در بررسی وضعیت:\n" + e.getMessage(), false);
                    finishBuild();
                    setStatus("خطا در بررسی ساخت", Color.RED);
                });
            }
        }).start();
    }

    private void finishBuild() {
        building = false;
        buildButton.setEnabled(true);
        buildButton.setText("⚙ ساخت APK");
    }

    private void checkServer() {
        new Thread(() -> {
            try {
                JSONObject result = request(SERVER + "/", null);

                handler.post(() -> {
                    if ("online".equals(result.optString("status"))) {
                        setStatus("سرور آنلاین است | نسخه " +
                            result.optString("version", ""), GREEN);
                    } else {
                        setStatus("وضعیت سرور نامشخص", Color.RED);
                    }
                });

            } catch (Exception e) {
                handler.post(() ->
                    setStatus("سرور در دسترس نیست", Color.RED)
                );
            }
        }).start();
    }

    private JSONObject request(String address, JSONObject data)
        throws Exception {

        HttpURLConnection connection = null;

        try {
            URL url = new URL(address);

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(data == null ? "GET" : "POST");
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(60000);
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
                throw new Exception(
                    "HTTP " + code + ": " + response.toString()
                );
            }

            return new JSONObject(response.toString());

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
