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

import com.emsi.edupulse_ai.database.AppDB;
import com.emsi.edupulse_ai.database.DatabaseClient;
import com.emsi.edupulse_ai.entity.Etudiant;
import com.emsi.edupulse_ai.entity.Module;

import java.util.ArrayList;
import java.util.List;

public class ModulesActivity extends AppCompatActivity {

    private final List<Module> tousLesModules = new ArrayList<>();
    private final List<Module> modulesAffiches = new ArrayList<>();
    private final List<String> nomsAffiches = new ArrayList<>();

    private ArrayAdapter<String> adapter;
    private ListView listModules;
    private Spinner spinnerVigilance;
    private TextView tvDetails;

    private Module moduleSelectionne = null;
    private String username;

    private AppDB database;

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

        // Connexion à la base de données Room
        database = DatabaseClient.getInstance(this);

        // Vérifier l'identification de l'étudiant
        if (username == null || username.trim().isEmpty()) {
            Toast.makeText(this,
                    "Étudiant non identifié",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        username = username.trim();

        // Récupérer les modules de l'étudiant connecté
        chargerModulesDepuisRoom();

        // Configurer la liste
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_single_choice,
                nomsAffiches
        );

        listModules.setAdapter(adapter);
        listModules.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        // Configurer le filtre
        configurerSpinner();

        // Afficher tous les modules au démarrage
        appliquerFiltre("Tous");

        // Afficher les détails du module sélectionné
        listModules.setOnItemClickListener((parent, view, position, id) -> {

            moduleSelectionne = modulesAffiches.get(position);

            tvDetails.setText(
                    "Code : " + moduleSelectionne.getCode()
                            + "\nProgression : " + moduleSelectionne.getProgression() + "%"
                            + "\nActivité : " + moduleSelectionne.getActivite()
                            + "\nVigilance : " + moduleSelectionne.getVigilance()
            );
        });

        // Ouvrir la page Conseils
        btnConseils.setOnClickListener(v -> {

            if (moduleSelectionne == null) {
                Toast.makeText(this,
                        "Choisis d'abord un module",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(
                    ModulesActivity.this,
                    ConseilsActivity.class
            );

            intent.putExtra("module_name", moduleSelectionne.getNom());
            intent.putExtra("vigilance", moduleSelectionne.getVigilance());

            // Important : transmettre le username pour enregistrer la demande
            intent.putExtra("username", username);

            startActivity(intent);
        });

        // Retour au Dashboard
        btnRetour.setOnClickListener(v -> retourDashboard());
    }

    // Charger les modules depuis Room
    private void chargerModulesDepuisRoom() {

        tousLesModules.clear();

        Etudiant etudiant = database
                .recupEtudiantDAO()
                .rechercherParUsername(username);

        if (etudiant == null) {
            Toast.makeText(this,
                    "Étudiant introuvable",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        List<Module> modules = database
                .recupModuleDAO()
                .afficherParEtudiant(etudiant.getId());

        if (modules != null) {
            tousLesModules.addAll(modules);
        }

        if (tousLesModules.isEmpty()) {
            Toast.makeText(this,
                    "Aucun module trouvé pour cet étudiant",
                    Toast.LENGTH_LONG).show();
        }
    }

    // Configurer le Spinner de vigilance
    private void configurerSpinner() {

        String[] niveaux = {"Tous", "Faible", "Moyen", "Élevé"};

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                niveaux
        );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerVigilance.setAdapter(spinnerAdapter);

        spinnerVigilance.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        appliquerFiltre(niveaux[position]);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    // Filtrer les modules selon le niveau de vigilance
    private void appliquerFiltre(String niveau) {

        modulesAffiches.clear();
        nomsAffiches.clear();

        for (Module module : tousLesModules) {

            if (niveau.equals("Tous")
                    || module.getVigilance().equalsIgnoreCase(niveau)) {

                modulesAffiches.add(module);
                nomsAffiches.add(module.getNom());
            }
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        listModules.clearChoices();
        moduleSelectionne = null;

        tvDetails.setText(
                "Sélectionne un module pour voir ses informations."
        );
    }

    // Retour au Dashboard
    private void retourDashboard() {

        Intent intent = new Intent(
                this,
                DashboardActivity.class
        );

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
