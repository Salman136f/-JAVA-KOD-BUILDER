package com.salman.javakod;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private EditText input;
    private TextView output;
    private Button sendButton;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final String SERVER =
        "https://salman-ai-server.mehrdad-1-hashemi.workers.dev/chat";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 20, 20, 20);
        root.setBackgroundColor(Color.rgb(13, 17, 23));

        TextView title = new TextView(this);
        title.setText("JAVA KOD");
        title.setTextColor(Color.rgb(0, 220, 130));
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        title.setPadding(10, 15, 10, 20);
        root.addView(title);

        ScrollView scroll = new ScrollView(this);
        output = new TextView(this);
        output.setText("سلام! من دستیار هوشمند JAVA KOD هستم.\nدرخواستت را بنویس.");
        output.setTextColor(Color.WHITE);
        output.setTextSize(16);
        output.setPadding(12, 12, 12, 12);
        scroll.addView(output);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        input = new EditText(this);
        input.setHint("چه برنامه‌ای بسازم؟");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setTextSize(16);
        input.setPadding(15, 12, 15, 12);
        input.setBackgroundColor(Color.rgb(35, 40, 48));
        root.addView(input);

        sendButton = new Button(this);
        sendButton.setText("ارسال درخواست");
        sendButton.setTextColor(Color.BLACK);
        sendButton.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(0, 220, 130)
            )
        );
        root.addView(sendButton);

        setContentView(root);

        sendButton.setOnClickListener(v -> sendRequest());
    }

    private void sendRequest() {
        String message = input.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this, "درخواستت را بنویس", Toast.LENGTH_SHORT).show();
            return;
        }

        input.setText("");
        output.append("\n\nشما: " + message + "\n\nJAVA KOD: در حال فکر کردن...");

        sendButton.setEnabled(false);

        executor.execute(() -> {
            String result;

            try {
                URL url = new URL(SERVER);
                HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(30000);
                connection.setReadTimeout(60000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                    "Content-Type", "application/json; charset=UTF-8"
                );

                JSONObject data = new JSONObject();
                data.put("message", message);

                byte[] body = data.toString().getBytes("UTF-8");

                try (OutputStream os = connection.getOutputStream()) {
                    os.write(body);
                }

                int status = connection.getResponseCode();

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                        status >= 200 && status < 300
                            ? connection.getInputStream()
                            : connection.getErrorStream(),
                        "UTF-8"
                    )
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject json = new JSONObject(response.toString());

                if (json.optBoolean("success", false)) {
                    result = json.optString("reply", "پاسخی دریافت نشد.");
                } else {
                    result = "خطای سرور: " + response;
                }

                connection.disconnect();

            } catch (Exception e) {
                result = "خطا در اتصال: " + e.getMessage();
            }

            String finalResult = result;

            runOnUiThread(() -> {
                output.append("\n\n" + finalResult + "\n");
                sendButton.setEnabled(true);
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
