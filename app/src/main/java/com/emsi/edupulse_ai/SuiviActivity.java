/*
 * Projet : EduPulse AI
 * Fichier : SuiviActivity.java
 * Description : Suivi des sessions d'étude connecté à la base Room
 *               (EditText, Spinner, DatePickerDialog, TimePickerDialog, CheckBox,
 *               ajout/affichage/suppression via SeanceDAO, AlertDialog de suppression)
 * Responsable : MEMBRE 4 (zakia azizi)
 */
package com.emsi.edupulse_ai;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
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
import com.emsi.edupulse_ai.entity.ModuleEntity;
import com.emsi.edupulse_ai.entity.Seance;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SuiviActivity extends AppCompatActivity {

    // Clé de l'Intent envoyée par DashboardActivity.
    private static final String CLE_USERNAME = "username";

    // Valeurs stockées dans la colonne "rappel" (type String dans l'entité Seance).
    private static final String RAPPEL_OUI = "Oui";
    private static final String RAPPEL_NON = "Non";

    // Modules utilisés uniquement si la base ne renvoie aucun module.
    private static final String[] MODULES_PAR_DEFAUT = {
            "Programmation Java",
            "Bases de données",
            "Réseaux",
            "Mathématiques",
            "Anglais",
            "Systèmes d'exploitation"
    };

    // Vues
    private EditText etTitre;
    private Spinner spinnerModule;
    private Button btnDate, btnHeure, btnAjouter, btnRetour;
    private TextView tvDateHeure, tvVide;
    private CheckBox cbRappel;
    private ListView listSessions;

    // Accès à la base Room et identifiant de l'étudiant connecté
    private AppDB database;
    private int etudiantId;

    // Séances lues dans Room (même ordre que les textes affichés dans la ListView)
    private final List<Seance> seances = new ArrayList<>();

    // Textes affichés dans la ListView + adapter
    private final ArrayList<String> sessions = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    // Noms des modules affichés dans le Spinner
    private final ArrayList<String> modules = new ArrayList<>();

    // Date et heure choisies (null tant que l'utilisateur n'a rien choisi)
    private String dateChoisie = null;
    private String heureChoisie = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suivi);

        // 1. Toolbar avec flèche de retour
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.title_suivi);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // 2. Lier les vues (findViewById)
        etTitre = findViewById(R.id.etTitre);
        spinnerModule = findViewById(R.id.spinnerModule);
        btnDate = findViewById(R.id.btnDate);
        btnHeure = findViewById(R.id.btnHeure);
        tvDateHeure = findViewById(R.id.tvDateHeure);
        cbRappel = findViewById(R.id.cbRappel);
        btnAjouter = findViewById(R.id.btnAjouter);
        btnRetour = findViewById(R.id.btnRetour);
        listSessions = findViewById(R.id.listSessions);
        tvVide = findViewById(R.id.tvVide);

        // 3. Récupérer la base Room et identifier l'étudiant connecté
        database = DatabaseClient.getInstance(this);

        if (!identifierEtudiant()) {
            Toast.makeText(this, "Étudiant introuvable dans la base", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 4. Spinner des modules (chargés depuis Room)
        chargerModules();
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, modules);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerModule.setAdapter(spinnerAdapter);

        // 5. ListView + ArrayAdapter, puis affichage des sessions enregistrées
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, sessions);
        listSessions.setAdapter(adapter);
        chargerSessions();

        // 6. Boutons Date / Heure
        btnDate.setOnClickListener(v -> afficherDatePicker());
        btnHeure.setOnClickListener(v -> afficherTimePicker());

        // 7. Bouton Ajouter
        btnAjouter.setOnClickListener(v -> ajouterSession());

        // 8. Clic sur une session -> confirmation de suppression
        listSessions.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                confirmerSuppression(position);
            }
        });

        // 9. Bouton Retour -> revient au Dashboard
        btnRetour.setOnClickListener(v -> finish());
    }

    /**
     * Retrouve l'étudiant connecté dans Room à partir du "username" reçu par Intent
     * et mémorise son identifiant. Retourne false si l'étudiant est introuvable.
     */
    private boolean identifierEtudiant() {
        String username = getIntent().getStringExtra(CLE_USERNAME);

        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        Etudiant etudiant = database.recupEtudiantDAO()
                .rechercherParUsername(username.trim());

        if (etudiant == null) {
            return false;
        }

        etudiantId = etudiant.getId();
        return true;
    }

    /** Charge les noms des modules de l'étudiant depuis Room (liste par défaut si vide). */
    private void chargerModules() {
        modules.clear();

        List<ModuleEntity> liste = database.recupModuleDAO()
                .afficherParEtudiant(etudiantId);

        for (ModuleEntity module : liste) {
            modules.add(module.getNom());
        }

        // Le Spinner ne doit jamais être vide
        if (modules.isEmpty()) {
            for (String nom : MODULES_PAR_DEFAUT) {
                modules.add(nom);
            }
        }
    }

    /** Relit les séances de l'étudiant dans Room et rafraîchit la ListView. */
    private void chargerSessions() {
        seances.clear();
        sessions.clear();

        List<Seance> liste = database.recupSeanceDAO()
                .afficherParEtudiant(etudiantId);

        seances.addAll(liste);

        for (Seance seance : liste) {
            sessions.add(formaterSeance(seance));
        }

        adapter.notifyDataSetChanged();
        mettreAJourVide();
    }

    /** Construit le texte affiché pour une séance dans la ListView. */
    private String formaterSeance(Seance seance) {
        StringBuilder sb = new StringBuilder();
        sb.append(seance.getTitre()).append("\n")
                .append(seance.getModule()).append(" • ")
                .append(seance.getDate()).append(" à ").append(seance.getHeure());

        if (RAPPEL_OUI.equals(seance.getRappel())) {
            sb.append("  🔔");
        }

        return sb.toString();
    }

    /** DatePickerDialog : choix de la date. */
    private void afficherDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    // month commence à 0 -> +1
                    dateChoisie = String.format(Locale.FRANCE, "%02d/%02d/%04d", day, month + 1, year);
                    afficherDateHeure();
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    /** TimePickerDialog : choix de l'heure (format 24h). */
    private void afficherTimePicker() {
        Calendar c = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(this,
                (view, hour, minute) -> {
                    heureChoisie = String.format(Locale.FRANCE, "%02d:%02d", hour, minute);
                    afficherDateHeure();
                },
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
        dialog.show();
    }

    /** Affiche la date/heure choisies sous les boutons. */
    private void afficherDateHeure() {
        String d = (dateChoisie != null) ? dateChoisie : "--/--/----";
        String h = (heureChoisie != null) ? heureChoisie : "--:--";
        tvDateHeure.setText(d + "  à  " + h);
    }

    /** Vérifie les champs, enregistre la session dans Room puis rafraîchit la liste. */
    private void ajouterSession() {
        String titre = etTitre.getText().toString().trim();

        if (titre.isEmpty()) {
            etTitre.setError("Veuillez saisir un titre");
            etTitre.requestFocus();
            return;
        }
        if (dateChoisie == null || heureChoisie == null) {
            Toast.makeText(this, "Choisissez la date et l'heure", Toast.LENGTH_SHORT).show();
            return;
        }

        String module = (String) spinnerModule.getSelectedItem();
        String rappel = cbRappel.isChecked() ? RAPPEL_OUI : RAPPEL_NON;

        Seance seance = new Seance(etudiantId, titre, module, dateChoisie, heureChoisie, rappel);

        try {
            // inserer() retourne l'identifiant généré, ou -1 en cas d'échec
            long idInsere = database.recupSeanceDAO().inserer(seance);

            if (idInsere == -1) {
                Toast.makeText(this, "Échec de l'enregistrement de la session",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (SQLiteException e) {
            Toast.makeText(this, "Erreur lors de l'enregistrement de la session",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Relecture depuis Room : la plus récente apparaît en haut (ORDER BY id DESC)
        chargerSessions();

        Toast.makeText(this, "Session ajoutée", Toast.LENGTH_SHORT).show();
        reinitialiserFormulaire();
    }

    /** AlertDialog de confirmation avant suppression. */
    private void confirmerSuppression(int position) {
        if (position < 0 || position >= seances.size()) {
            return;
        }

        final Seance seance = seances.get(position);
        final String texte = sessions.get(position);

        new AlertDialog.Builder(this)
                .setTitle("Supprimer la session")
                .setMessage(texte + "\n\nVoulez-vous vraiment supprimer cette session ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {

                    // supprimerParId() retourne le nombre de lignes supprimées
                    int lignes = database.recupSeanceDAO().supprimerParId(seance.getId());

                    if (lignes > 0) {
                        chargerSessions();
                        Toast.makeText(SuiviActivity.this, "Session supprimée",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SuiviActivity.this, "Suppression impossible",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    /** Remet le formulaire à zéro après un ajout. */
    private void reinitialiserFormulaire() {
        etTitre.setText("");
        etTitre.setError(null);
        spinnerModule.setSelection(0);
        cbRappel.setChecked(false);
        dateChoisie = null;
        heureChoisie = null;
        tvDateHeure.setText(R.string.suivi_datetime_placeholder);
    }

    /** Affiche le message "aucune session" quand la liste est vide. */
    private void mettreAJourVide() {
        tvVide.setVisibility(sessions.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Flèche de la Toolbar -> retour. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}