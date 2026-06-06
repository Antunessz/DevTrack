package com.devtrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private SessionManager session;
    private DatabaseHelper db;
    private TextView tvGreeting, tvUserInitial, tvHoursToday, tvHoursWeek, tvStreak;
    private LinearLayout llRecentSessions;
    private TextView tvNoSessions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionManager(this);
        db = DatabaseHelper.getInstance(this);

        bindViews();
        setupNavigation();
        setupQuickCards();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void bindViews() {
        tvGreeting = findViewById(R.id.tvGreeting);
        tvUserInitial = findViewById(R.id.tvUserInitial);
        tvHoursToday = findViewById(R.id.tvHoursToday);
        tvHoursWeek = findViewById(R.id.tvHoursWeek);
        tvStreak = findViewById(R.id.tvStreak);
        llRecentSessions = findViewById(R.id.llRecentSessions);
        tvNoSessions = findViewById(R.id.tvNoSessions);
    }

    private void loadData() {
        int userId = session.getUserId();
        String name = session.getUserName();

        String firstName = name.split(" ")[0];
        tvGreeting.setText("Olá, " + firstName + " 👋");

        String initial = name.isEmpty() ? "?" : String.valueOf(name.charAt(0)).toUpperCase();
        tvUserInitial.setText(initial);

        // Load stats
        int minutesToday = db.getMinutesToday(userId);
        int minutesWeek = db.getMinutesThisWeek(userId);

        tvHoursToday.setText(formatTime(minutesToday));
        tvHoursWeek.setText(formatTime(minutesWeek));

        // Streak: count consecutive days
        int streak = calculateStreak(userId);
        tvStreak.setText(streak + "🔥");

        // Recent sessions
        loadRecentSessions(userId);
    }

    private String formatTime(int minutes) {
        if (minutes < 60) return minutes + "min";
        int h = minutes / 60;
        int m = minutes % 60;
        return m > 0 ? h + "h" + m + "m" : h + "h";
    }

    private int calculateStreak(int userId) {
        // Simplified: count distinct days studied in the last 30 days
        List<String[]> sessions = db.getSessions(userId);
        if (sessions.isEmpty()) return 0;
        java.util.Set<String> days = new java.util.HashSet<>();
        for (String[] s : sessions) days.add(s[2]);
        return Math.min(days.size(), 30);
    }

    private void loadRecentSessions(int userId) {
        llRecentSessions.removeAllViews();
        List<String[]> sessions = db.getSessions(userId);

        if (sessions.isEmpty()) {
            tvNoSessions.setVisibility(View.VISIBLE);
            return;
        }
        tvNoSessions.setVisibility(View.GONE);

        int count = Math.min(3, sessions.size());
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < count; i++) {
            String[] s = sessions.get(i);
            View v = inflater.inflate(R.layout.item_session_home, llRecentSessions, false);
            ((TextView) v.findViewById(R.id.tvTech)).setText(s[1]);
            ((TextView) v.findViewById(R.id.tvDate)).setText(s[2]);
            ((TextView) v.findViewById(R.id.tvMinutes)).setText(s[3] + "min");
            llRecentSessions.addView(v);
        }
    }

    private void setupNavigation() {
        findViewById(R.id.navHome).setOnClickListener(v -> {/* already here */});
        findViewById(R.id.navTechs).setOnClickListener(v ->
                startActivity(new Intent(this, TechnologiesActivity.class)));
        findViewById(R.id.navProgress).setOnClickListener(v ->
                startActivity(new Intent(this, ProgressActivity.class)));
        findViewById(R.id.navGoals).setOnClickListener(v ->
                startActivity(new Intent(this, GoalsActivity.class)));
        findViewById(R.id.navProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        findViewById(R.id.tvViewAll).setOnClickListener(v ->
                startActivity(new Intent(this, StudySessionActivity.class)));
        findViewById(R.id.tvUserInitial).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
    }

    private void setupQuickCards() {
        findViewById(R.id.cardTechs).setOnClickListener(v ->
                startActivity(new Intent(this, TechnologiesActivity.class)));
        findViewById(R.id.cardSessions).setOnClickListener(v ->
                startActivity(new Intent(this, StudySessionActivity.class)));
        findViewById(R.id.cardProjects).setOnClickListener(v ->
                startActivity(new Intent(this, ProjectsActivity.class)));
        findViewById(R.id.cardTimer).setOnClickListener(v ->
                startActivity(new Intent(this, TimerActivity.class)));
    }
}