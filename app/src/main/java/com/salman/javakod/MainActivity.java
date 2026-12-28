
package com.salman.javakod;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.text.method.LinkMovementMethod;
import android.text.util.Linkify;

import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final String SERVER =
            "https://salman-ai-server.mehrdad-1-hashemi.workers.dev";

    private EditText input;
    private TextView output;
    private Button chatButton;
    private Button buildButton;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 20, 20, 20);
        root.setBackgroundColor(Color.rgb(15, 20, 35));

        TextView title = new TextView(this);
        title.setText("JAVA KOD");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                -1, 65
        ));

        TextView subtitle = new TextView(this);
        subtitle.setText("دستیار هوشمند ساخت برنامه اندروید");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        input = new EditText(this);
        input.setHint("درخواست خود را بنویسید...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setTextSize(16);
        input.setGravity(Gravity.TOP | Gravity.RIGHT);
        input.setMinLines(3);
        input.setPadding(15, 15, 15, 15);
        input.setBackgroundColor(Color.rgb(35, 43, 62));

        LinearLayout.LayoutParams inputParams =
                new LinearLayout.LayoutParams(-1, 120);
        inputParams.setMargins(0, 20, 0, 12);
        root.addView(input, inputParams);

        chatButton = new Button(this);
        chatButton.setText("ارسال پیام");
        root.addView(chatButton, new LinearLayout.LayoutParams(
                -1, 55
        ));

        buildButton = new Button(this);
        buildButton.setText("ساخت APK");
        root.addView(buildButton, new LinearLayout.LayoutParams(
                -1, 55
        ));

        TextView resultTitle = new TextView(this);
        resultTitle.setText("پاسخ JAVA KOD:");
        resultTitle.setTextColor(Color.WHITE);
        resultTitle.setTextSize(17);
        resultTitle.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams resultTitleParams =
                new LinearLayout.LayoutParams(-1, -2);
        resultTitleParams.setMargins(0, 20, 0, 8);
        root.addView(resultTitle, resultTitleParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        output = new TextView(this);
        output.setText("سلام! درخواست ساخت برنامه یا سؤال خود را بنویسید.");
        output.setTextColor(Color.WHITE);
        output.setTextSize(15);
        output.setPadding(15, 15, 15, 15);
        output.setTextIsSelectable(true);
        output.setAutoLinkMask(Linkify.WEB_URLS);
        output.setLinkTextColor(Color.rgb(90, 190, 255));
        output.setMovementMethod(LinkMovementMethod.getInstance());
        output.setBackgroundColor(Color.rgb(35, 43, 62));

        scroll.addView(output);

        LinearLayout.LayoutParams scrollParams =
                new LinearLayout.LayoutParams(
                        -1, 0, 1
                );
        scrollParams.setMargins(0, 0, 0, 10);
        root.addView(scroll, scrollParams);

        setContentView(root);

        chatButton.setOnClickListener(v -> sendRequest(false));
        buildButton.setOnClickListener(v -> sendRequest(true));
    }

    private void sendRequest(boolean build) {

        String message = input.getText().toString().trim();

        if (message.isEmpty()) {
            input.setError("ابتدا درخواست خود را بنویسید");
            return;
        }

        chatButton.setEnabled(false);
        buildButton.setEnabled(false);

        output.setText(
                build
                ? "در حال تولید فایل‌های پروژه و ارسال به GitHub...\nلطفاً صبر کنید."
                : "در حال دریافت پاسخ هوش مصنوعی..."
        );

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        SERVER + (build ? "/build" : "/chat")
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(30000);
                connection.setReadTimeout(180000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                JSONObject request = new JSONObject();
                request.put("message", message);

                byte[] data = request.toString().getBytes(
                        StandardCharsets.UTF_8
                );

                try (OutputStream stream =
                             connection.getOutputStream()) {
                    stream.write(data);
                    stream.flush();
                }

                int status = connection.getResponseCode();

                InputStream stream = status >= 200 && status < 300
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                StringBuilder response = new StringBuilder();

                if (stream != null) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(
                                    stream,
                                    StandardCharsets.UTF_8
                            )
                    );

                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                }

                JSONObject result = new JSONObject(
                        response.toString()
                );

                boolean success = result.optBoolean(
                        "success", false
                );

                String display;

                if (!success || status < 200 || status >= 300) {
                    display = "خطا:\n" +
                            result.optString(
                                    "error",
                                    "پاسخ سرور نامعتبر است."
                            );
                } else if (build) {

                    display = result.optString(
                            "message",
                            "درخواست ساخت به سرور ارسال شد."
                    );

                    display += "\n\nتعداد فایل‌ها: " +
                            result.optInt("files", 0);

                    display += "\n\nمخزن GitHub:\n" +
                            result.optString("repository", "");

                    display += "\n\nصفحه پیگیری ساخت APK:\n" +
                            result.optString("actions", "");

                    display += "\n\nبرای بررسی نتیجه ساخت، صفحه Actions را باز کنید.";
                } else {

                    display = result.optString(
                            "reply",
                            "پاسخی دریافت نشد."
                    );
                }

                final String finalDisplay = display;

                runOnUiThread(() -> output.setText(finalDisplay));

            } catch (Exception e) {

                String error = "ارتباط با سرور ناموفق بود:\n" +
                        e.getMessage();

                runOnUiThread(() -> output.setText(error));

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }

                runOnUiThread(() -> {
                    chatButton.setEnabled(true);
                    buildButton.setEnabled(true);
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
