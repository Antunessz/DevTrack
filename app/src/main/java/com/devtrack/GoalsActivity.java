package com.devtrack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class GoalsActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;

    private ListView listGoals;
    private TextView tvEmpty;

    private List<String[]> goals;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goals);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        listGoals = findViewById(R.id.listGoals);
        tvEmpty = findViewById(R.id.tvEmpty);

        Button btnAdd = findViewById(R.id.btnAdd);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnAdd.setOnClickListener(v -> showAddGoalDialog());

        loadGoals();

        listGoals.setOnItemLongClickListener((parent, view, position, id) -> {

            int goalId = Integer.parseInt(goals.get(position)[0]);

            new AlertDialog.Builder(this)
                    .setTitle("Excluir Meta")
                    .setMessage("Esta ação não poderá ser desfeita.")
                    .setPositiveButton("Excluir", (dialog, which) -> {

                        db.deleteGoal(goalId);

                        loadGoals();

                        Toast.makeText(
                                this,
                                "Meta removida",
                                Toast.LENGTH_SHORT
                        ).show();

                    })
                    .setNegativeButton("Cancelar", null)
                    .show();

            return true;
        });
    }

    private void loadGoals() {

        goals = db.getGoals(session.getUserId());

        ArrayList<String> list = new ArrayList<>();

        for (String[] goal : goals) {

            String texto =
                    goal[1] +
                            "\nMeta: " +
                            goal[2] +
                            " horas";

            list.add(texto);
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        list
                );

        listGoals.setAdapter(adapter);

        if (goals.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void showAddGoalDialog() {

        EditText etTitle = new EditText(this);
        etTitle.setHint("Nome da Meta");

        EditText etHours = new EditText(this);
        etHours.setHint("Horas");
        etHours.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        android.widget.LinearLayout layout =
                new android.widget.LinearLayout(this);

        layout.setOrientation(
                android.widget.LinearLayout.VERTICAL
        );

        layout.addView(etTitle);
        layout.addView(etHours);

        new AlertDialog.Builder(this)
                .setTitle("Nova Meta")
                .setView(layout)
                .setPositiveButton("Salvar", (dialog, which) -> {

                    String titulo =
                            etTitle.getText().toString().trim();

                    String horasStr =
                            etHours.getText().toString().trim();

                    if (titulo.isEmpty() || horasStr.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Preencha todos os campos",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    int horas =
                            Integer.parseInt(horasStr);

                    db.addGoal(
                            session.getUserId(),
                            titulo,
                            horas
                    );

                    loadGoals();

                    Toast.makeText(
                            this,
                            "Meta criada",
                            Toast.LENGTH_SHORT
                    ).show();

                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}