package com.devtrack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudySessionActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;

    private ListView listSessions;
    private TextView tvEmpty;

    private List<String[]> sessions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_session);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        listSessions = findViewById(R.id.listSessions);
        tvEmpty = findViewById(R.id.tvEmpty);

        Button btnAdd = findViewById(R.id.btnAdd);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnAdd.setOnClickListener(v -> showAddSessionDialog());

        loadSessions();

        listSessions.setOnItemLongClickListener((parent, view, position, id) -> {

            int sessionId = Integer.parseInt(sessions.get(position)[0]);

            new AlertDialog.Builder(this)
                    .setTitle("Excluir Sessão")
                    .setMessage("Esta ação não poderá ser desfeita.")
                    .setPositiveButton("Excluir", (dialog, which) -> {

                        db.deleteSession(sessionId);

                        loadSessions();

                        Toast.makeText(
                                this,
                                "Sessão removida",
                                Toast.LENGTH_SHORT
                        ).show();

                    })
                    .setNegativeButton("Cancelar", null)
                    .show();

            return true;
        });
    }

    private void loadSessions() {

        sessions = db.getSessions(session.getUserId());

        ArrayList<String> lista = new ArrayList<>();

        for (String[] s : sessions) {

            String texto =
                    "Tecnologia: " + s[1] +
                            "\nData: " + s[2] +
                            "\nTempo: " + s[3] + " min" +
                            "\nObs: " + s[4];

            lista.add(texto);
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        lista
                );

        listSessions.setAdapter(adapter);

        if (sessions.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void showAddSessionDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        EditText etTech = new EditText(this);
        etTech.setHint("Tecnologia");

        EditText etMinutes = new EditText(this);
        etMinutes.setHint("Minutos estudados");
        etMinutes.setInputType(InputType.TYPE_CLASS_NUMBER);

        EditText etObs = new EditText(this);
        etObs.setHint("Observações");

        layout.addView(etTech);
        layout.addView(etMinutes);
        layout.addView(etObs);

        new AlertDialog.Builder(this)
                .setTitle("Nova Sessão")
                .setView(layout)
                .setPositiveButton("Salvar", (dialog, which) -> {

                    String tech =
                            etTech.getText().toString().trim();

                    String minutesStr =
                            etMinutes.getText().toString().trim();

                    String obs =
                            etObs.getText().toString().trim();

                    if (tech.isEmpty() || minutesStr.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Preencha os campos obrigatórios",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    int minutes =
                            Integer.parseInt(minutesStr);

                    String dataAtual =
                            new SimpleDateFormat(
                                    "dd/MM/yyyy",
                                    Locale.getDefault()
                            ).format(new Date());

                    db.addSession(
                            session.getUserId(),
                            tech,
                            dataAtual,
                            minutes,
                            obs
                    );

                    loadSessions();

                    Toast.makeText(
                            this,
                            "Sessão salva",
                            Toast.LENGTH_SHORT
                    ).show();

                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}