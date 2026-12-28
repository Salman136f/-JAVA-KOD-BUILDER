
package com.salman.javakod;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.text.method.LinkMovementMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final String SERVER =
            "https://salman-ai-server.mehrdad-1-hashemi.workers.dev";

    private LinearLayout messages;
    private ScrollView scrollView;
    private EditText input;
    private Button chatButton;
    private Button buildButton;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createInterface();
        addMessage("JAVA KOD",
                "سلام سلمان! من آماده‌ام. می‌توانی سؤال بپرسی یا درخواست ساخت برنامه بدهی.");
    }

    private void createInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(15, 20, 32));
        root.setPadding(dp(14), dp(12), dp(14), dp(10));

        TextView title = new TextView(this);
        title.setText("JAVA KOD");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(12), 0, dp(12));
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("دستیار هوشمند برنامه‌نویسی اندروید");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, dp(12));
        root.addView(subtitle);

        scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(dp(4), dp(8), dp(4), dp(8));

        scrollView.addView(messages);

        root.addView(scrollView,
                new LinearLayout.LayoutParams(
                        -1, 0, 1
                ));

        input = new EditText(this);
        input.setHint("درخواست خود را بنویس...");
        input.setHintTextColor(Color.GRAY);
        input.setTextColor(Color.WHITE);
        input.setTextSize(15);
        input.setPadding(dp(12), dp(12), dp(12), dp(12));
        input.setMinHeight(dp(52));
        input.setBackground(background(
                Color.rgb(35, 43, 60), 12));

        root.addView(input,
                new LinearLayout.LayoutParams(-1, -2));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(0, dp(8), 0, 0);

        chatButton = new Button(this);
        chatButton.setText("ارسال پیام");
        chatButton.setTextSize(13);

        buildButton = new Button(this);
        buildButton.setText("ساخت APK");
        buildButton.setTextSize(13);

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(0, dp(52), 1);

        buttonParams.setMargins(dp(3), 0, dp(3), 0);

        buttons.addView(chatButton, buttonParams);
        buttons.addView(buildButton, buttonParams);

        root.addView(buttons);

        setContentView(root);

        chatButton.setOnClickListener(v -> sendMessage(false));

        buildButton.setOnClickListener(v -> sendMessage(true));
    }

    private void sendMessage(boolean build) {

        String message = input.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this,
                    "اول درخواست خود را بنویس",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        input.setText("");

        hideKeyboard();

        addMessage("شما", message);

        chatButton.setEnabled(false);
        buildButton.setEnabled(false);

        addMessage("JAVA KOD",
                build ? "در حال تولید فایل‌های پروژه و ارسال به GitHub..." :
                        "در حال دریافت پاسخ از هوش مصنوعی...");

        executor.execute(() -> {

            try {

                JSONObject body = new JSONObject();
                body.put("message", message);

                String path = build ? "/build" : "/chat";

                URL url = new URL(SERVER + path);

                HttpURLConnection connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(30000);
                connection.setReadTimeout(180000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                byte[] data =
                        body.toString().getBytes(StandardCharsets.UTF_8);

                try (OutputStream os = connection.getOutputStream()) {
                    os.write(data);
                }

                int status = connection.getResponseCode();

                InputStream stream =
                        status >= 200 && status < 400
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                StringBuilder response = new StringBuilder();

                if (stream != null) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(
                                    stream, StandardCharsets.UTF_8));

                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();
                }

                connection.disconnect();

                JSONObject result =
                        new JSONObject(response.toString());

                if (!result.optBoolean("success", false)) {
                    throw new Exception(
                            result.optString("error",
                                    "خطای نامشخص از سرور")
                    );
                }

                String reply;

                if (build) {

                    reply = "پروژه با موفقیت به GitHub ارسال شد!\n\n";

                    reply += "تعداد فایل‌ها: " +
                            result.optInt("files") + "\n\n";

                    reply += "برای پیگیری ساخت APK این لینک را باز کن:\n";

                    reply += result.optString(
                            "actions",
                            "https://github.com/Salman136f/-JAVA-KOD-BUILDER/actions"
                    );

                } else {

                    reply = result.optString(
                            "reply",
                            "پاسخی دریافت نشد."
                    );
                }

                showResult(reply);

            } catch (Exception e) {

                showResult("خطا: " + e.getMessage());

            }

        });
    }

    private void showResult(String message) {

        runOnUiThread(() -> {

            addMessage("JAVA KOD", message);

            chatButton.setEnabled(true);
            buildButton.setEnabled(true);

        });
    }

    private void addMessage(String sender, String message) {

        TextView text = new TextView(this);

        text.setText(sender + "\n\n" + message);
        text.setTextColor(Color.WHITE);
        text.setTextSize(14);
        text.setPadding(dp(13), dp(12), dp(13), dp(12));
        text.setTextIsSelectable(true);
        text.setMovementMethod(LinkMovementMethod.getInstance());

        text.setBackground(background(
                sender.equals("شما")
                        ? Color.rgb(35, 75, 120)
                        : Color.rgb(38, 48, 65),
                12
        ));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, 0, 0, dp(10));

        messages.addView(text, params);

        scrollView.post(() ->
                scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private GradientDrawable background(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    private void hideKeyboard() {

        InputMethodManager manager =
                (InputMethodManager) getSystemService(
                        Context.INPUT_METHOD_SERVICE);

        if (manager != null) {
            manager.hideSoftInputFromWindow(
                    input.getWindowToken(), 0);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
