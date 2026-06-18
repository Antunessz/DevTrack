package com.devtrack;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TimerActivity extends AppCompatActivity {

    // --- Views (mesmos IDs do XML original) ---
    private TextView tvTimer;
    private Button btnStart;
    private Button btnStop;       // agora funciona como Reiniciar
    private Button btnPause;
    private Button btnResume;
    private TextView tvTimerLabel;
    private TextView tvSessionsToday;
    private TextView tvTimeToday;
    private TextView tvTimeWeek;
    private TextView btnBack;

    private TextView btnPomodoro;
    private TextView btnFreeTimer;
    private Spinner spinnerTech;
    private EditText etTitle;
    private LinearLayout llSessionHistory;
    private TextView tvNoSessions;

    // --- DB / Session ---
    private DatabaseHelper db;
    private SessionManager session;
    private int userId;

    // --- Timer ---
    private static final long FOCUS_TIME = 25 * 60 * 1000L;
    private static final long BREAK_TIME =  5 * 60 * 1000L;

    private CountDownTimer countDownTimer;
    private long timeLeftMillis  = FOCUS_TIME;
    private long totalTimeMillis = FOCUS_TIME;
    private boolean isRunning = false;
    private boolean isPaused  = false;
    private boolean isBreak   = false;
    private boolean freeMode  = false;

    // --- Free mode stopwatch ---
    private long freeElapsed = 0L;
    private long freeStart   = 0L;
    private Handler freeHandler;
    private Runnable freeTick;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        // Bind views
        tvTimer         = findViewById(R.id.tvTimer);
        btnStart        = findViewById(R.id.btnStart);
        btnStop         = findViewById(R.id.btnStop);
        btnPause        = findViewById(R.id.btnPause);
        btnResume       = findViewById(R.id.btnResume);
        tvTimerLabel    = findViewById(R.id.tvTimerLabel);
        tvSessionsToday = findViewById(R.id.tvSessionsToday);
        tvTimeToday     = findViewById(R.id.tvTimeToday);
        tvTimeWeek      = findViewById(R.id.tvTimeWeek);
        btnBack         = findViewById(R.id.btnBack);
        btnPomodoro     = findViewById(R.id.btnPomodoro);
        btnFreeTimer    = findViewById(R.id.btnFreeTimer);
        spinnerTech     = findViewById(R.id.spinnerTech);
        etTitle         = findViewById(R.id.etTitle);
        llSessionHistory = findViewById(R.id.llSessionHistory);
        tvNoSessions    = findViewById(R.id.tvNoSessions);







        db      = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);
        userId  = session.getUserId();

        createNotificationChannel();
        loadTechnologies();
        loadStats();
        loadSessionHistory();
        updateTimerDisplay();
        setButtonState(false, false);

        // Listeners
        btnBack.setOnClickListener(v -> finish());

        btnPomodoro.setOnClickListener(v -> switchMode(false));
        btnFreeTimer.setOnClickListener(v -> switchMode(true));

        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseTimer());
        btnResume.setOnClickListener(v -> resumeTimer());
        btnStop.setOnClickListener(v -> restartTimer());


    }

    // ─── Troca de modo ───────────────────────────────────────────────────────

    private void switchMode(boolean free) {
        if (isRunning || isPaused) restartTimer();
        freeMode = free;
        isBreak  = false;

        if (!free) {
            timeLeftMillis  = FOCUS_TIME;
            totalTimeMillis = FOCUS_TIME;
            tvTimerLabel.setText("Foco");
            btnPomodoro.setBackgroundResource(R.drawable.bg_button_primary);
            btnPomodoro.setTextColor(getResources().getColor(R.color.white, getTheme()));
            btnFreeTimer.setBackground(null);
            btnFreeTimer.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));
        } else {
            freeElapsed = 0L;
            tvTimerLabel.setText("Livre");
            btnFreeTimer.setBackgroundResource(R.drawable.bg_button_primary);
            btnFreeTimer.setTextColor(getResources().getColor(R.color.white, getTheme()));
            btnPomodoro.setBackground(null);
            btnPomodoro.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));
        }
        updateTimerDisplay();
        setButtonState(false, false);
    }

    // ─── Controles ───────────────────────────────────────────────────────────

    private void startTimer() {
        if (freeMode) {
            startFree();
        } else {
            startPomodoro();
        }
        isRunning = true;
        isPaused  = false;
        setButtonState(true, false);
    }

    private void startPomodoro() {
        countDownTimer = new CountDownTimer(timeLeftMillis, 1000) {
            @Override
            public void onTick(long ms) {
                timeLeftMillis = ms;
                updateTimerDisplay();
            }
            @Override
            public void onFinish() {
                isRunning = false;
                isPaused  = false;
                onPomodoroFinished();
            }
        };
        countDownTimer.start();
    }

    private void startFree() {
        freeStart   = System.currentTimeMillis() - freeElapsed;
        freeHandler = new Handler(Looper.getMainLooper());
        freeTick    = new Runnable() {
            @Override
            public void run() {
                if (!isRunning) return;
                freeElapsed = System.currentTimeMillis() - freeStart;
                updateTimerDisplay();
                freeHandler.postDelayed(this, 1000);
            }
        };
        freeHandler.post(freeTick);
    }

    private void pauseTimer() {
        if (freeMode) {
            freeElapsed = System.currentTimeMillis() - freeStart;
            if (freeHandler != null) freeHandler.removeCallbacks(freeTick);
        } else {
            if (countDownTimer != null) countDownTimer.cancel();
        }
        isRunning = false;
        isPaused  = true;
        setButtonState(false, true);
    }

    private void resumeTimer() {
        startTimer();
    }

    private void restartTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        if (freeHandler    != null) freeHandler.removeCallbacks(freeTick);
        isRunning   = false;
        isPaused    = false;
        isBreak     = false;
        freeElapsed = 0L;

        timeLeftMillis  = FOCUS_TIME;
        totalTimeMillis = FOCUS_TIME;
        tvTimerLabel.setText(freeMode ? "Livre" : "Foco");
        updateTimerDisplay();
        setButtonState(false, false);
    }

    // ─── Pomodoro finalizado ─────────────────────────────────────────────────

    private void onPomodoroFinished() {
        playBeep();

        if (!isBreak) {
            // Sessão de foco concluída
            saveSession(25);
            sendNotification("✅ Pomodoro concluído!", "Hora de descansar 5 minutos.");
            Toast.makeText(this, "🍅 Pomodoro concluído! Descanse.", Toast.LENGTH_LONG).show();

            isBreak         = true;
            timeLeftMillis  = BREAK_TIME;
            totalTimeMillis = BREAK_TIME;
            tvTimerLabel.setText("Pausa ☕");
            loadStats();
            loadSessionHistory();
        } else {
            // Pausa concluída
            isBreak         = false;
            timeLeftMillis  = FOCUS_TIME;
            totalTimeMillis = FOCUS_TIME;
            tvTimerLabel.setText("Foco");
            sendNotification("☕ Pausa encerrada!", "Vamos focar mais 25 minutos?");
            Toast.makeText(this, "💪 Hora de focar!", Toast.LENGTH_SHORT).show();
        }
        updateTimerDisplay();
        setButtonState(false, false);
    }

    private void saveSession(int minutes) {
        String tech  = (spinnerTech.getSelectedItem() != null
                && spinnerTech.getSelectedItemPosition() > 0)
                ? spinnerTech.getSelectedItem().toString() : "";
        String title = etTitle.getText().toString().trim();
        String date  = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String obs   = title.isEmpty() ? (freeMode ? "Timer livre" : "Pomodoro") : title;
        db.addSession(userId, tech, date, minutes, obs);
    }

    // ─── Display ─────────────────────────────────────────────────────────────

    private void updateTimerDisplay() {
        long millis = freeMode ? freeElapsed : timeLeftMillis;
        int m = (int) (millis / 1000) / 60;
        int s = (int) (millis / 1000) % 60;
        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", m, s));
    }

    private void setButtonState(boolean running, boolean paused) {
        btnStart.setVisibility( (!running && !paused) ? View.VISIBLE : View.GONE);
        btnPause.setVisibility(  running              ? View.VISIBLE : View.GONE);
        btnResume.setVisibility( paused               ? View.VISIBLE : View.GONE);
        // btnStop (Reiniciar) aparece quando em andamento ou pausado
        btnStop.setVisibility( (running || paused)    ? View.VISIBLE : View.GONE);
    }

    // ─── Dados ───────────────────────────────────────────────────────────────

    private void loadTechnologies() {
        List<String[]> techs = db.getTechnologies(userId);
        List<String> names   = new ArrayList<>();
        names.add("Selecionar tecnologia");
        for (String[] t : techs) names.add(t[1]);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTech.setAdapter(adapter);
    }

    private void loadStats() {
        int today = db.getMinutesToday(userId);
        int week  = db.getMinutesThisWeek(userId);
        int count = countTodaySessions();

        tvSessionsToday.setText(String.valueOf(count));
        tvTimeToday.setText(today >= 60
                ? String.format(Locale.getDefault(), "%.1fh", today / 60f)
                : today + "min");
        tvTimeWeek.setText(week >= 60
                ? String.format(Locale.getDefault(), "%.1fh", week / 60f)
                : week + "min");
    }

    private int countTodaySessions() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        int count = 0;
        for (String[] s : db.getSessions(userId)) {
            if (s[2] != null && s[2].startsWith(today)) count++;
        }
        return count;
    }

    private void loadSessionHistory() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        llSessionHistory.removeAllViews();
        int shown = 0;

        for (String[] s : db.getSessions(userId)) {
            if (s[2] == null || !s[2].startsWith(today) || shown >= 6) continue;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 8, 0, 8);

            TextView dot = new TextView(this);
            dot.setText("● ");
            dot.setTextColor(getResources().getColor(R.color.primary, getTheme()));
            dot.setTextSize(10f);
            dot.setGravity(Gravity.CENTER_VERTICAL);

            TextView info = new TextView(this);
            String tech = (s[1] != null && !s[1].isEmpty()) ? s[1] : "—";
            String mins = s[3] != null ? s[3] : "0";
            String obs  = (s[4] != null && !s[4].isEmpty()) ? " · " + s[4] : "";
            info.setText(tech + " · " + mins + "min" + obs);
            info.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));
            info.setTextSize(13f);

            row.addView(dot);
            row.addView(info);
            llSessionHistory.addView(row);
            shown++;
        }
        tvNoSessions.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }

    // ─── Som ─────────────────────────────────────────────────────────────────

    private void playBeep() {
        try {
            ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80);
            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 800);
        } catch (Exception ignored) {}
    }

    // ─── Notificação ─────────────────────────────────────────────────────────

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                NotificationChannel ch = new NotificationChannel(
                        "devtrack_timer", "DevTrack Timer",
                        NotificationManager.IMPORTANCE_HIGH);
                NotificationManager nm =
                        (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                if (nm != null) nm.createNotificationChannel(ch);
            } catch (Exception ignored) {}
        }
    }

    private void sendNotification(String title, String text) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                android.app.Notification n = new android.app.Notification.Builder(
                        this, "devtrack_timer")
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle(title)
                        .setContentText(text)
                        .setAutoCancel(true)
                        .build();
                NotificationManager nm =
                        (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                if (nm != null) nm.notify(1001, n);
            }
        } catch (Exception ignored) {}
    }

    // ─── Lifecycle ───────────────────────────────────────────────────────────

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
        if (freeHandler    != null) freeHandler.removeCallbacks(freeTick);
        // Salva timer livre se rodou pelo menos 1 minuto
        if (freeMode && freeElapsed >= 60_000L) {
            saveSession((int) (freeElapsed / 60_000L));
        }
    }
}
