package com.devtrack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ProjectsActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;

    private ListView listProjects;
    private TextView tvEmpty;

    private List<String[]> projects;
    private ArrayList<String> projectNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_projects);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        listProjects = findViewById(R.id.listProjects);
        tvEmpty = findViewById(R.id.tvEmpty);

        Button btnAdd = findViewById(R.id.btnAdd);

        carregarProjetos();

        btnAdd.setOnClickListener(v -> mostrarDialogAdicionar());

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        listProjects.setOnItemLongClickListener((parent, view, position, id) -> {

            int projectId = Integer.parseInt(projects.get(position)[0]);

            new AlertDialog.Builder(this)
                    .setTitle("Excluir Projeto")
                    .setMessage("Deseja excluir este projeto?")
                    .setPositiveButton("Sim", (dialog, which) -> {

                        db.deleteProject(projectId);

                        carregarProjetos();

                        Toast.makeText(this,
                                "Projeto removido",
                                Toast.LENGTH_SHORT).show();

                    })
                    .setNegativeButton("Cancelar", null)
                    .show();

            return true;
        });
    }

    private void carregarProjetos() {

        projects = db.getProjects(session.getUserId());

        projectNames = new ArrayList<>();

        for (String[] p : projects) {

            String texto =
                    p[1] + "\n" +
                            "Tecnologia: " + p[2] + "\n" +
                            "Conclusão: " + p[4];

            projectNames.add(texto);
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        projectNames
                );

        listProjects.setAdapter(adapter);

        if (projects.isEmpty()) {
            tvEmpty.setVisibility(TextView.VISIBLE);
        } else {
            tvEmpty.setVisibility(TextView.GONE);
        }
    }

    private void mostrarDialogAdicionar() {

        android.widget.LinearLayout layout =
                new android.widget.LinearLayout(this);

        layout.setOrientation(android.widget.LinearLayout.VERTICAL);

        EditText etNome = new EditText(this);
        etNome.setHint("Nome do Projeto");

        EditText etTech = new EditText(this);
        etTech.setHint("Tecnologia");

        EditText etDescricao = new EditText(this);
        etDescricao.setHint("Descrição");

        EditText etData = new EditText(this);
        etData.setHint("Data de Conclusão");

        layout.addView(etNome);
        layout.addView(etTech);
        layout.addView(etDescricao);
        layout.addView(etData);

        new AlertDialog.Builder(this)
                .setTitle("Novo Projeto")
                .setView(layout)
                .setPositiveButton("Salvar", (dialog, which) -> {

                    String nome = etNome.getText().toString().trim();
                    String tech = etTech.getText().toString().trim();
                    String descricao = etDescricao.getText().toString().trim();
                    String data = etData.getText().toString().trim();

                    if (nome.isEmpty()) {

                        Toast.makeText(this,
                                "Informe o nome do projeto",
                                Toast.LENGTH_SHORT).show();

                        return;
                    }

                    db.addProject(
                            session.getUserId(),
                            nome,
                            tech,
                            descricao,
                            data
                    );

                    carregarProjetos();

                    Toast.makeText(this,
                            "Projeto salvo",
                            Toast.LENGTH_SHORT).show();

                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}