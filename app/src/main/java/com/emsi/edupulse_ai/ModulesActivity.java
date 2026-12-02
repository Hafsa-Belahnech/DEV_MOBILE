/*
 * Projet : EduPulse AI
 * Fichier : ModulesActivity.java
 * Description : Consultation des modules (ListView + ArrayAdapter, filtre Spinner par vigilance)
 * Responsable : assiya daoufa
 */
package com.emsi.edupulse_ai;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

public class ModulesActivity extends AppCompatActivity {

    // Classe interne pour représenter un module (données fictives)
    private static class Module {
        String nom, code, activite, vigilance;
        int progression;

        Module(String nom, String code, int progression, String activite, String vigilance) {
            this.nom = nom;
            this.code = code;
            this.progression = progression;
            this.activite = activite;
            this.vigilance = vigilance;
        }
    }

    private final List<Module> tousLesModules = new ArrayList<>();
    private final List<Module> modulesAffiches = new ArrayList<>();
    private final List<String> nomsAffiches = new ArrayList<>();

    private ArrayAdapter<String> adapter;
    private ListView listModules;
    private Spinner spinnerVigilance;
    private TextView tvDetails;
    private Module moduleSelectionne = null;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modules);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Modules");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        username = getIntent().getStringExtra("username");

        listModules = findViewById(R.id.listModules);
        spinnerVigilance = findViewById(R.id.spinnerVigilance);
        tvDetails = findViewById(R.id.tvDetails);
        Button btnConseils = findViewById(R.id.btnConseils);
        Button btnRetour = findViewById(R.id.btnRetour);

        chargerDonneesFictives();
        configurerSpinner();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_single_choice, nomsAffiches);
        listModules.setAdapter(adapter);
        listModules.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        appliquerFiltre("Tous");

        listModules.setOnItemClickListener((parent, view, position, id) -> {
            moduleSelectionne = modulesAffiches.get(position);
            tvDetails.setText("Code : " + moduleSelectionne.code
                    + "\nProgression : " + moduleSelectionne.progression + "%"
                    + "\nActivité : " + moduleSelectionne.activite
                    + "\nVigilance : " + moduleSelectionne.vigilance);
        });

        btnConseils.setOnClickListener(v -> {
            if (moduleSelectionne == null) {
                Toast.makeText(this, "Choisis d'abord un module", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(ModulesActivity.this, ConseilsActivity.class);
            intent.putExtra("module_name", moduleSelectionne.nom);
            intent.putExtra("vigilance", moduleSelectionne.vigilance);
            startActivity(intent);
        });

        btnRetour.setOnClickListener(v -> retourDashboard());
    }

    private void chargerDonneesFictives() {
        tousLesModules.add(new Module("Programmation Java", "INF101", 85, "Très active", "Faible"));
        tousLesModules.add(new Module("Bases de données", "INF102", 60, "Moyenne", "Moyen"));
        tousLesModules.add(new Module("Réseaux", "INF103", 40, "Faible", "Élevé"));
        tousLesModules.add(new Module("Mathématiques", "MAT101", 55, "Moyenne", "Moyen"));
        tousLesModules.add(new Module("Anglais", "LNG101", 90, "Très active", "Faible"));
        tousLesModules.add(new Module("Systèmes d'exploitation", "INF104", 30, "Faible", "Élevé"));
    }

    private void configurerSpinner() {
        String[] niveaux = {"Tous", "Faible", "Moyen", "Élevé"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, niveaux);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVigilance.setAdapter(spinnerAdapter);

        spinnerVigilance.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                appliquerFiltre(niveaux[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void appliquerFiltre(String niveau) {
        modulesAffiches.clear();
        nomsAffiches.clear();
        for (Module m : tousLesModules) {
            if (niveau.equals("Tous") || m.vigilance.equals(niveau)) {
                modulesAffiches.add(m);
                nomsAffiches.add(m.nom);
            }
        }
        adapter.notifyDataSetChanged();
        listModules.clearChoices();
        moduleSelectionne = null;
        tvDetails.setText("Sélectionne un module pour voir ses informations.");
    }

    private void retourDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra("username", username);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            retourDashboard();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}