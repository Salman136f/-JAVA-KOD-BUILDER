package com.salman.javakod;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvTimer;
    private Button btnStart;
    private int count = 1;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTimer = findViewById(R.id.tvTimer);
        btnStart = findViewById(R.id.btnStart);

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });
    }

    private void startTimer() {
        // Check if already running or finished
        if (count > 10) {
            resetTimer();
        }

        if (count <= 10) {
            tvTimer.setText(String.valueOf(count));
            count++;

            // Schedule next update after 1 second
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    startTimer();
                }
            }, 1000);
        } else {
            btnStart.setText("Restart");
        }
    }

    private void resetTimer() {
        count = 1;
        tvTimer.setText(String.valueOf(count));
        btnStart.setText("Start");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove callbacks to prevent memory leaks
        handler.removeCallbacksAndMessages(null);
    }
}