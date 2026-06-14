package com.devtrack;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class ProgressActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;

    private TextView tvTotalHours;
    private TextView tvTotalSessions;
    private TextView tvTotalTechs;
    private TextView tvTotalProjects;
    private TextView tvWeeklyGoalLabel;

    private ProgressBar progressWeekly;
    private LinearLayout llTopTechs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tvTotalHours = findViewById(R.id.tvTotalHours);
        tvTotalSessions = findViewById(R.id.tvTotalSessions);
        tvTotalTechs = findViewById(R.id.tvTotalTechs);
        tvTotalProjects = findViewById(R.id.tvTotalProjects);
        tvWeeklyGoalLabel = findViewById(R.id.tvWeeklyGoalLabel);

        progressWeekly = findViewById(R.id.progressWeekly);
        llTopTechs = findViewById(R.id.llTopTechs);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProgress();
    }

    private void loadProgress() {
        int userId = session.getUserId();

        int totalMinutes = db.getTotalMinutes(userId);
        int totalHours = totalMinutes / 60;

        tvTotalHours.setText(String.valueOf(totalHours));
        tvTotalSessions.setText(String.valueOf(db.getSessions(userId).size()));
        tvTotalTechs.setText(String.valueOf(db.getTechnologies(userId).size()));
        tvTotalProjects.setText(String.valueOf(db.getProjects(userId).size()));

        int weeklyMinutes = db.getMinutesThisWeek(userId);

        int percent = (weeklyMinutes * 100) / 600;
        if (percent > 100) percent = 100;

        progressWeekly.setProgress(percent);
        tvWeeklyGoalLabel.setText((weeklyMinutes / 60) + "h / 10h");

        llTopTechs.removeAllViews();

        for (String[] tech : db.getTopTechnologies(userId)) {
            TextView tv = new TextView(this);
            tv.setText(tech[0] + " - " + (Integer.parseInt(tech[1]) / 60) + "h");
            llTopTechs.addView(tv);
        }
    }
}