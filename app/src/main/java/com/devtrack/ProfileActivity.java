package com.devtrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;

    private TextView tvAvatar;
    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvMemberSince;

    private EditText etEditName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        tvAvatar = findViewById(R.id.tvAvatar);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvMemberSince = findViewById(R.id.tvMemberSince);

        etEditName = findViewById(R.id.etEditName);

        Button btnSaveProfile = findViewById(R.id.btnSaveProfile);
        Button btnLogout = findViewById(R.id.btnLogout);

        carregarPerfil();

        btnSaveProfile.setOnClickListener(v -> salvarPerfil());

        btnLogout.setOnClickListener(v -> {
            session.clearSession();

            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void carregarPerfil() {

        int userId = session.getUserId();

        String[] user = db.getUserById(userId);

        if (user == null) return;

        String nome = user[0];
        String email = user[1];
        String dataCadastro = user[2];

        tvProfileName.setText(nome);
        tvProfileEmail.setText(email);
        tvMemberSince.setText("Membro desde: " + dataCadastro);

        etEditName.setText(nome);

        if (!nome.isEmpty()) {
            tvAvatar.setText(
                    String.valueOf(nome.charAt(0)).toUpperCase()
            );
        }
    }

    private void salvarPerfil() {

        String novoNome = etEditName.getText().toString().trim();

        if (novoNome.isEmpty()) {
            Toast.makeText(this,
                    "Digite um nome",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean atualizado =
                db.updateUserName(session.getUserId(), novoNome);

        if (atualizado) {

            session.updateName(novoNome);

            tvProfileName.setText(novoNome);

            tvAvatar.setText(
                    String.valueOf(novoNome.charAt(0)).toUpperCase()
            );

            Toast.makeText(this,
                    "Perfil atualizado com sucesso",
                    Toast.LENGTH_SHORT).show();

        } else {

            Toast.makeText(this,
                    "Erro ao atualizar perfil",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
