/*
 * Projet : EduPulse AI
 * Fichier : ModulesActivity.java
 * Description : Consultation des modules (ListView + ArrayAdapter, filtre Spinner par vigilance)
 * Responsable : assiya daoufa
 */



package com.emsi.edupulse_ai;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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

    private Button btnAjouterModule;
    private Button btnModifierModule;
    private Button btnSupprimerModule;
    private Button btnConseils;
    private Button btnRetour;

    private Module moduleSelectionne;
    private String username;
    private String niveauFiltre = "Tous";

    private int etudiantId;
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

        btnAjouterModule = findViewById(R.id.btnAjouterModule);
        btnModifierModule = findViewById(R.id.btnModifierModule);
        btnSupprimerModule = findViewById(R.id.btnSupprimerModule);
        btnConseils = findViewById(R.id.btnConseils);
        btnRetour = findViewById(R.id.btnRetour);

        database = DatabaseClient.getInstance(this);

        if (username == null || username.trim().isEmpty()) {
            Toast.makeText(this,
                    "Étudiant non identifié",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        username = username.trim();

        // Récupérer l'étudiant connecté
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

        etudiantId = etudiant.getId();

        // Configurer la liste
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_single_choice,
                nomsAffiches
        );

        listModules.setAdapter(adapter);
        listModules.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        configurerSpinner();

        // Charger les modules de cet étudiant uniquement
        chargerModulesDepuisRoom();

        listModules.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < modulesAffiches.size()) {
                moduleSelectionne = modulesAffiches.get(position);
                afficherDetails(moduleSelectionne);
            }
        });

        // Ajouter un module
        btnAjouterModule.setOnClickListener(v -> afficherDialogueModule(null));

        // Modifier le module sélectionné
        btnModifierModule.setOnClickListener(v -> {
            if (!verifierSelection()) return;
            afficherDialogueModule(moduleSelectionne);
        });

        // Supprimer le module sélectionné
        btnSupprimerModule.setOnClickListener(v -> {
            if (!verifierSelection()) return;
            confirmerSuppression();
        });

        // Ouvrir ConseilsActivity
        btnConseils.setOnClickListener(v -> {
            if (!verifierSelection()) return;

            Intent intent = new Intent(
                    ModulesActivity.this,
                    ConseilsActivity.class
            );

            intent.putExtra("module_name", moduleSelectionne.getNom());
            intent.putExtra("vigilance", moduleSelectionne.getVigilance());
            intent.putExtra("username", username);

            startActivity(intent);
        });

        // Retour Dashboard
        btnRetour.setOnClickListener(v -> retourDashboard());
    }

    // Charger uniquement les modules de l'étudiant connecté
    private void chargerModulesDepuisRoom() {

        tousLesModules.clear();

        List<Module> modules = database
                .recupModuleDAO()
                .afficherParEtudiant(etudiantId);

        if (modules != null) {
            tousLesModules.addAll(modules);
        }

        appliquerFiltre(niveauFiltre);
    }

    // Configurer le filtre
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
                        niveauFiltre = niveaux[position];
                        appliquerFiltre(niveauFiltre);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    // Appliquer le filtre de vigilance
    private void appliquerFiltre(String niveau) {

        modulesAffiches.clear();
        nomsAffiches.clear();

        for (Module module : tousLesModules) {

            if (niveau.equals("Tous")
                    || (module.getVigilance() != null
                    && module.getVigilance().equalsIgnoreCase(niveau))) {

                modulesAffiches.add(module);
                nomsAffiches.add(module.getNom());
            }
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        moduleSelectionne = null;
        listModules.clearChoices();

        tvDetails.setText(
                "Sélectionne un module pour voir ses informations."
        );
    }

    // Afficher les détails
    private void afficherDetails(Module module) {

        tvDetails.setText(
                "Nom : " + module.getNom()
                        + "\nCode : " + module.getCode()
                        + "\nProgression : " + module.getProgression() + "%"
                        + "\nActivité : " + module.getActivite()
                        + "\nVigilance : " + module.getVigilance()
        );
    }

    // Vérifier qu'un module est sélectionné
    private boolean verifierSelection() {

        if (moduleSelectionne == null) {
            Toast.makeText(this,
                    "Choisis d'abord un module",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    // Dialogue d'ajout ou de modification
    private void afficherDialogueModule(Module moduleAModifier) {

        boolean modification = moduleAModifier != null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        EditText inputNom = creerChamp("Nom du module");
        EditText inputCode = creerChamp("Code du module");
        EditText inputActivite = creerChamp("Activité");
        EditText inputProgression = creerChamp("Progression (0 à 100)");

        inputProgression.setInputType(InputType.TYPE_CLASS_NUMBER);

        Spinner spinnerNiveau = new Spinner(this);

        String[] niveaux = {"Faible", "Moyen", "Élevé"};

        ArrayAdapter<String> niveauAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                niveaux
        );

        niveauAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerNiveau.setAdapter(niveauAdapter);

        layout.addView(inputNom);
        layout.addView(inputCode);
        layout.addView(inputActivite);
        layout.addView(inputProgression);
        layout.addView(spinnerNiveau);

        // Préremplir les champs en cas de modification
        if (modification) {

            inputNom.setText(moduleAModifier.getNom());
            inputCode.setText(moduleAModifier.getCode());
            inputActivite.setText(moduleAModifier.getActivite());
            inputProgression.setText(
                    String.valueOf(moduleAModifier.getProgression())
            );

            int position = 0;

            for (int i = 0; i < niveaux.length; i++) {
                if (niveaux[i].equalsIgnoreCase(
                        moduleAModifier.getVigilance())) {
                    position = i;
                    break;
                }
            }

            spinnerNiveau.setSelection(position);
        }

        AlertDialog dialogue = new AlertDialog.Builder(this)
                .setTitle(modification ? "Modifier le module" : "Ajouter un module")
                .setView(layout)
                .setNegativeButton("Annuler", null)
                .setPositiveButton(modification ? "Enregistrer" : "Ajouter", null)
                .create();

        dialogue.setOnShowListener(dialog -> {

            dialogue.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String nom = inputNom.getText().toString().trim();
                        String code = inputCode.getText().toString().trim();
                        String activite = inputActivite.getText().toString().trim();
                        String progressionTexte =
                                inputProgression.getText().toString().trim();

                        if (nom.isEmpty() || code.isEmpty()
                                || activite.isEmpty()
                                || progressionTexte.isEmpty()) {

                            Toast.makeText(this,
                                    "Remplis tous les champs",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int progression;

                        try {
                            progression = Integer.parseInt(progressionTexte);
                        } catch (NumberFormatException e) {
                            Toast.makeText(this,
                                    "Progression invalide",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (progression < 0 || progression > 100) {
                            Toast.makeText(this,
                                    "La progression doit être entre 0 et 100",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String vigilance =
                                spinnerNiveau.getSelectedItem().toString();

                        if (modification) {

                            moduleAModifier.setNom(nom);
                            moduleAModifier.setCode(code);
                            moduleAModifier.setActivite(activite);
                            moduleAModifier.setProgression(progression);
                            moduleAModifier.setVigilance(vigilance);

                            int resultat = database
                                    .recupModuleDAO()
                                    .modifier(moduleAModifier);

                            if (resultat > 0) {
                                Toast.makeText(this,
                                        "Module modifié avec succès",
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this,
                                        "Modification non effectuée",
                                        Toast.LENGTH_SHORT).show();
                            }

                        } else {

                            // Le module appartient à l'étudiant connecté
                            Module nouveauModule = new Module(
                                    etudiantId,
                                    nom,
                                    code,
                                    progression,
                                    activite,
                                    vigilance
                            );

                            long resultat = database
                                    .recupModuleDAO()
                                    .inserer(nouveauModule);

                            if (resultat != -1) {
                                Toast.makeText(this,
                                        "Module ajouté avec succès",
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this,
                                        "Ajout impossible",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }

                        chargerModulesDepuisRoom();
                        dialogue.dismiss();
                    });
        });

        dialogue.show();
    }

    // Créer un champ de saisie
    private EditText creerChamp(String hint) {

        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setSingleLine(true);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = (int) (
                8 * getResources().getDisplayMetrics().density
        );

        editText.setLayoutParams(params);

        return editText;
    }

    // Confirmation avant suppression
    private void confirmerSuppression() {

        new AlertDialog.Builder(this)
                .setTitle("Supprimer le module")
                .setMessage(
                        "Voulez-vous vraiment supprimer le module "
                                + moduleSelectionne.getNom() + " ?"
                )
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {

                    int resultat = database
                            .recupModuleDAO()
                            .supprimer(moduleSelectionne);

                    if (resultat > 0) {
                        Toast.makeText(this,
                                "Module supprimé",
                                Toast.LENGTH_SHORT).show();

                        chargerModulesDepuisRoom();
                    } else {
                        Toast.makeText(this,
                                "Suppression impossible",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    // Retour Dashboard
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
