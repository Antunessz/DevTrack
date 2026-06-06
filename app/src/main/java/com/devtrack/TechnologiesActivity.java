package com.devtrack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class TechnologiesActivity extends AppCompatActivity {

    private ListView listView;
    private TextView tvEmpty, tvCount;
    private EditText etSearch;
    private DatabaseHelper db;
    private SessionManager session;
    private List<String[]> allTechs = new ArrayList<>();
    private List<String[]> filteredTechs = new ArrayList<>();

    private final String[] CATEGORIES = {"Linguagem", "Framework", "Banco de Dados", "DevOps", "Mobile", "Frontend", "Backend", "IA/ML", "Outro"};
    private final String[] LEVELS = {"Iniciante", "Básico", "Intermediário", "Avançado", "Expert"};
    private final String[] TECH_EMOJIS = {"☕", "🐍", "🌐", "⚛️", "📱", "🗄️", "🐋", "🔧", "💎", "🦀", "🐘", "🔥"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technologies);

        db = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        listView = findViewById(R.id.listTechnologies);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvCount = findViewById(R.id.tvCount);
        etSearch = findViewById(R.id.etSearch);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAdd).setOnClickListener(v -> showAddDialog());

        etSearch.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { filterList(s.toString()); }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        loadTechnologies();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTechnologies();
    }

    private void loadTechnologies() {
        allTechs = db.getTechnologies(session.getUserId());
        filteredTechs = new ArrayList<>(allTechs);
        tvCount.setText(allTechs.size() + " itens");
        updateList();
    }

    private void filterList(String query) {
        filteredTechs.clear();
        if (query.isEmpty()) {
            filteredTechs.addAll(allTechs);
        } else {
            for (String[] t : allTechs) {
                if (t[1].toLowerCase().contains(query.toLowerCase())) filteredTechs.add(t);
            }
        }
        updateList();
    }

    private void updateList() {
        if (filteredTechs.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }

        ArrayAdapter<String[]> adapter = new ArrayAdapter<String[]>(this, 0, filteredTechs) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                if (convertView == null)
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_technology, parent, false);

                String[] tech = getItem(position);
                if (tech == null) return convertView;

                // Pick emoji based on category
                String emoji = getEmojiForTech(tech[1]);
                ((TextView) convertView.findViewById(R.id.tvEmoji)).setText(emoji);
                ((TextView) convertView.findViewById(R.id.tvName)).setText(tech[1]);
                ((TextView) convertView.findViewById(R.id.tvCategory)).setText(tech[2] != null ? tech[2] : "Outro");
                ((TextView) convertView.findViewById(R.id.tvLevel)).setText(tech[3] != null ? tech[3] : "Iniciante");

                // Hours studied in this tech
                int totalMin = getTechMinutes(tech[1]);
                String timeStr = totalMin >= 60 ? (totalMin / 60) + "h" : totalMin + "min";
                ((TextView) convertView.findViewById(R.id.tvHours)).setText(timeStr);

                int techId = Integer.parseInt(tech[0]);
                convertView.findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete(techId));

                return convertView;
            }
        };
        listView.setAdapter(adapter);
    }

    private int getTechMinutes(String techName) {
        List<String[]> sessions = db.getSessions(session.getUserId());
        int total = 0;
        for (String[] s : sessions) {
            if (s[1] != null && s[1].equalsIgnoreCase(techName)) {
                try { total += Integer.parseInt(s[3]); } catch (Exception ignored) {}
            }
        }
        return total;
    }

    private String getEmojiForTech(String name) {
        String lc = name.toLowerCase();
        if (lc.contains("java")) return "☕";
        if (lc.contains("python")) return "🐍";
        if (lc.contains("kotlin")) return "🎯";
        if (lc.contains("react")) return "⚛️";
        if (lc.contains("android")) return "📱";
        if (lc.contains("sql") || lc.contains("banco")) return "🗄️";
        if (lc.contains("docker")) return "🐋";
        if (lc.contains("js") || lc.contains("javascript")) return "🌐";
        if (lc.contains("swift")) return "🍎";
        if (lc.contains("flutter")) return "💙";
        if (lc.contains("c++") || lc.contains("c#")) return "🔷";
        return "💻";
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.DevDialog);
        View dialogView = LayoutInflater.from(this).inflate(android.R.layout.select_dialog_item, null);

        // Custom dialog layout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 16);
        layout.setBackgroundResource(R.drawable.bg_card);

        TextView title = new TextView(this);
        title.setText("Nova Tecnologia");
        title.setTextSize(20);
        title.setTextColor(getResources().getColor(R.color.text_primary, null));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, 0, 0, 24);
        layout.addView(title);

        EditText etName = new EditText(this);
        etName.setHint("Nome da tecnologia");
        etName.setBackgroundResource(R.drawable.bg_input);
        etName.setTextColor(getResources().getColor(R.color.text_primary, null));
        etName.setHintTextColor(getResources().getColor(R.color.text_hint, null));
        etName.setPadding(40, 30, 40, 30);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 130);
        params.bottomMargin = 16;
        layout.addView(etName, params);

        // Category spinner
        TextView lblCat = new TextView(this);
        lblCat.setText("Categoria");
        lblCat.setTextColor(getResources().getColor(R.color.text_secondary, null));
        lblCat.setTextSize(13);
        lblCat.setPadding(0, 8, 0, 8);
        layout.addView(lblCat);

        Spinner spinnerCat = new Spinner(this);
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CATEGORIES);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCat.setAdapter(catAdapter);
        LinearLayout.LayoutParams spinParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 120);
        spinParams.bottomMargin = 16;
        layout.addView(spinnerCat, spinParams);

        // Level spinner
        TextView lblLevel = new TextView(this);
        lblLevel.setText("Nível");
        lblLevel.setTextColor(getResources().getColor(R.color.text_secondary, null));
        lblLevel.setTextSize(13);
        lblLevel.setPadding(0, 8, 0, 8);
        layout.addView(lblLevel);

        Spinner spinnerLevel = new Spinner(this);
        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, LEVELS);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLevel.setAdapter(levelAdapter);
        layout.addView(spinnerLevel, spinParams);

        builder.setView(layout);
        builder.setPositiveButton("Adicionar", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Nome não pode ser vazio", Toast.LENGTH_SHORT).show();
                return;
            }
            String cat = CATEGORIES[spinnerCat.getSelectedItemPosition()];
            String level = LEVELS[spinnerLevel.getSelectedItemPosition()];
            long result = db.addTechnology(session.getUserId(), name, cat, level);
            if (result > 0) {
                Toast.makeText(this, "Tecnologia adicionada!", Toast.LENGTH_SHORT).show();
                loadTechnologies();
            } else {
                Toast.makeText(this, "Tecnologia já cadastrada!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void confirmDelete(int techId) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir Tecnologia")
                .setMessage("Deseja remover esta tecnologia?")
                .setPositiveButton("Excluir", (d, w) -> {
                    db.deleteTechnology(techId);
                    loadTechnologies();
                    Toast.makeText(this, "Removida!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

}
