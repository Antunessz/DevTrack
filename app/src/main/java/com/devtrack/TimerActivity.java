package com.devtrack;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class TimerActivity extends AppCompatActivity {

    private TextView tvTimer;
    private Button btnStart;
    private Button btnStop;

    private CountDownTimer countDownTimer;

    private long timeLeftMillis = 25 * 60 * 1000; // 25 minutos

    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        tvTimer = findViewById(R.id.tvTimer);
        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);

        updateTimer();

        btnStart.setOnClickListener(v -> startTimer());

        btnStop.setOnClickListener(v -> stopTimer());
    }

    private void startTimer() {

        if (isRunning) {
            return;
        }

        countDownTimer = new CountDownTimer(timeLeftMillis, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {

                timeLeftMillis = millisUntilFinished;

                updateTimer();
            }

            @Override
            public void onFinish() {

                isRunning = false;

                tvTimer.setText("00:00");
            }
        };

        countDownTimer.start();

        isRunning = true;
    }

    private void stopTimer() {

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        isRunning = false;

        timeLeftMillis = 25 * 60 * 1000;

        updateTimer();
    }

    private void updateTimer() {

        int minutes = (int) (timeLeftMillis / 1000) / 60;
        int seconds = (int) (timeLeftMillis / 1000) % 60;

        String timeFormatted = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutes,
                seconds
        );

        tvTimer.setText(timeFormatted);
    }
}