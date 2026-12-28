
package com.salman.javakod;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.content.Intent;
import android.net.Uri;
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
import java.net.URLEncoder;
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
    private Button downloadButton;

    private String downloadUrl = "";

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

        LinearLayout.LayoutParams buildParams =
                new LinearLayout.LayoutParams(-1, 55);

        buildParams.setMargins(0, 8, 0, 0);
        root.addView(buildButton, buildParams);

        downloadButton = new Button(this);
        downloadButton.setText("دانلود فایل خروجی APK");
        downloadButton.setVisibility(View.GONE);

        LinearLayout.LayoutParams downloadParams =
                new LinearLayout.LayoutParams(-1, 55);

        downloadParams.setMargins(0, 8, 0, 0);
        root.addView(downloadButton, downloadParams);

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
        output.setText(
                "سلام! درخواست ساخت برنامه یا سؤال خود را بنویسید."
        );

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
                new LinearLayout.LayoutParams(-1, 0, 1);

        scrollParams.setMargins(0, 0, 0, 10);
        root.addView(scroll, scrollParams);

        setContentView(root);

        chatButton.setOnClickListener(v -> sendRequest(false));

        buildButton.setOnClickListener(v -> sendRequest(true));

        downloadButton.setOnClickListener(v -> openDownload());
    }

    private JSONObject requestServer(
            String path,
            JSONObject data
    ) throws Exception {

        HttpURLConnection connection = null;

        try {
            URL url = new URL(SERVER + path);

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(
                    data == null ? "GET" : "POST"
            );

            connection.setConnectTimeout(30000);
            connection.setReadTimeout(180000);

            connection.setRequestProperty(
                    "Accept", "application/json"
            );

            if (data != null) {
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                byte[] bytes = data.toString().getBytes(
                        StandardCharsets.UTF_8
                );

                try (OutputStream stream =
                             connection.getOutputStream()) {
                    stream.write(bytes);
                    stream.flush();
                }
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

            if (status < 200 || status >= 300) {
                throw new Exception(
                        result.optString(
                                "error",
                                "خطای سرور: " + status
                        )
                );
            }

            return result;

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void sendRequest(boolean build) {

        String message = input.getText().toString().trim();

        if (message.isEmpty()) {
            input.setError("ابتدا درخواست خود را بنویسید");
            return;
        }

        chatButton.setEnabled(false);
        buildButton.setEnabled(false);

        downloadUrl = "";
        downloadButton.setVisibility(View.GONE);

        showText(
                build
                ? "در حال ارسال درخواست ساخت پروژه به سرور..."
                : "در حال دریافت پاسخ هوش مصنوعی..."
        );

        executor.execute(() -> {

            try {
                JSONObject request = new JSONObject();
                request.put("message", message);

                JSONObject result = requestServer(
                        build ? "/build" : "/chat",
                        request
                );

                if (!result.optBoolean("success", false)) {
                    throw new Exception(
                            result.optString(
                                    "error",
                                    "عملیات ناموفق بود."
                            )
                    );
                }

                if (build) {
                    processBuild(result);
                } else {
                    showText(
                            result.optString(
                                    "reply",
                                    "پاسخی دریافت نشد."
                            )
                    );
                }

            } catch (Exception e) {
                showText("خطا:\n" + e.getMessage());

            } finally {
                runOnUiThread(() -> {
                    chatButton.setEnabled(true);
                    buildButton.setEnabled(true);
                });
            }
        });
    }

    private void processBuild(JSONObject result)
            throws Exception {

        String sha = result.optString("commit", "");

        if (sha.isEmpty()) {
            throw new Exception(
                    "شناسه کامیت از سرور دریافت نشد."
            );
        }

        StringBuilder message = new StringBuilder();

        message.append("پروژه در GitHub ثبت شد.\n\n");

        message.append("تعداد فایل‌ها: ");
        message.append(result.optInt("files", 0));

        message.append("\n\nدر حال ساخت APK...");

        showText(message.toString());

        String encodedSha = URLEncoder.encode(
                sha, "UTF-8"
        );

        for (int i = 1; i <= 120; i++) {

            Thread.sleep(5000);

            JSONObject status = requestServer(
                    "/status?sha=" + encodedSha,
                    null
            );

            String state = status.optString(
                    "status", ""
            );

            if ("success".equals(state)) {

                String link = status.optString(
                        "download", ""
                );

                if (link.isEmpty()) {
                    throw new Exception(
                            "ساخت موفق بود اما لینک دانلود خالی است."
                    );
                }

                downloadUrl = link;

                String finalText =
                        "ساخت APK با موفقیت انجام شد!\n\n" +
                        "لینک دانلود فایل خروجی:\n" +
                        link +
                        "\n\nفایل ZIP را دانلود و استخراج کن. " +
                        "سپس app-debug.apk را نصب کن.";

                showText(finalText);

                runOnUiThread(() ->
                        downloadButton.setVisibility(View.VISIBLE)
                );

                return;
            }

            if ("failed".equals(state) ||
                    "missing".equals(state)) {

                throw new Exception(
                        status.optString(
                                "message",
                                "ساخت APK ناموفق بود."
                        ) +
                        "\n\n" +
                        status.optString("actions", "")
                );
            }

            showText(
                    "در حال ساخت APK...\n\n" +
                    "وضعیت: " + state +
                    "\n\nلطفاً صبر کنید. بررسی شماره " +
                    i + " از 120"
            );
        }

        throw new Exception(
                "زمان انتظار تمام شد. صفحه GitHub Actions را بررسی کن."
        );
    }

    private void openDownload() {

        if (downloadUrl == null || downloadUrl.isEmpty()) {
            return;
        }

        try {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(downloadUrl)
            );

            startActivity(intent);

        } catch (Exception e) {
            showText(
                    "باز کردن لینک دانلود ناموفق بود:\n" +
                    e.getMessage()
            );
        }
    }

    private void showText(String text) {
        runOnUiThread(() -> {
            output.setText(text);
            output.setAutoLinkMask(Linkify.WEB_URLS);
            output.setMovementMethod(
                    LinkMovementMethod.getInstance()
            );
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
