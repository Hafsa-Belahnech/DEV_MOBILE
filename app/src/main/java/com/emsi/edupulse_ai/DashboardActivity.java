
/*
 * Projet : EduPulse AI
 * Fichier : DashboardActivity.java
 * Description : Tableau de bord connecté à la base Room
 * Responsable : HAFSA AJABBOUNE
 */

package com.emsi.edupulse_ai;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.edupulse_ai.database.AppDB;
import com.emsi.edupulse_ai.database.DatabaseClient;
import com.emsi.edupulse_ai.entity.Etudiant;
import com.emsi.edupulse_ai.entity.Module;
import com.emsi.edupulse_ai.entity.Seance;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome;
    private TextView tvVigilance;
    private TextView tvProgression;
    private TextView tvNextSession;

    private Button btnModules;
    private Button btnSuivi;
    private Button btnConseils;

    private String username = "";
    private String role = "";
    private String vigilance = "Non évalué";

    private AppDB database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Intent intent = getIntent();

        username = intent.getStringExtra("username");
        role = intent.getStringExtra("role");

        if (username == null) {
            username = "";
        }

        if (role == null) {
            role = "";
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.title_dashboard);
        }

        tvWelcome = findViewById(R.id.tvWelcome);
        tvVigilance = findViewById(R.id.tvVigilance);
        tvProgression = findViewById(R.id.tvProgression);
        tvNextSession = findViewById(R.id.tvNextSession);

        btnModules = findViewById(R.id.btnModules);
        btnSuivi = findViewById(R.id.btnSuivi);
        btnConseils = findViewById(R.id.btnConseils);

        database = DatabaseClient.getInstance(this);

        btnModules.setOnClickListener(v -> {
            Intent i = new Intent(
                    DashboardActivity.this,
                    ModulesActivity.class
            );
            i.putExtra("username", username);
            startActivity(i);
        });

        btnSuivi.setOnClickListener(v -> {
            Intent i = new Intent(
                    DashboardActivity.this,
                    SuiviActivity.class
            );
            i.putExtra("username", username);
            startActivity(i);
        });

        btnConseils.setOnClickListener(v -> {
            Intent i = new Intent(
                    DashboardActivity.this,
                    ConseilsActivity.class
            );
            i.putExtra("username", username);
            i.putExtra("vigilance", vigilance);
            startActivity(i);
        });

        tvWelcome.setOnClickListener(this::showPopupMenu);
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerDonneesEtudiant();
    }

    private void chargerDonneesEtudiant() {

        vigilance = "Non évalué";

        tvWelcome.setText("Bienvenue 👋");
        tvVigilance.setText("Niveau de vigilance : " + vigilance);
        tvProgression.setText("Progression : non disponible");
        tvNextSession.setText("Aucune session planifiée");

        if (username == null || username.trim().isEmpty()) {
            return;
        }

        Etudiant etudiant = database.recupEtudiantDAO()
                .rechercherParUsername(username.trim());

        if (etudiant == null) {
            Toast.makeText(
                    this,
                    "Étudiant introuvable dans la base",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        username = etudiant.getUsername();
        role = etudiant.getRole();

        String nomAffiche = username;

        if (!nomAffiche.isEmpty()) {
            nomAffiche = nomAffiche.substring(0, 1).toUpperCase()
                    + nomAffiche.substring(1);
        }

        tvWelcome.setText("Bienvenue, " + nomAffiche + " 👋");

        List<Module> modules = database.recupModuleDAO()
                .afficherParEtudiant(etudiant.getId());

        if (modules == null || modules.isEmpty()) {
            tvProgression.setText("Progression : —\n0 module suivi");
            tvVigilance.setText("Niveau de vigilance : Non évalué");
            vigilance = "Non évalué";
        } else {

            int somme = 0;

            for (Module module : modules) {
                somme += module.getProgression();
            }

            int progression = Math.round(
                    (float) somme / modules.size()
            );

            tvProgression.setText(
                    "Progression : " + progression + "% — "
                            + modules.size() + " modules suivis"
            );

            vigilance = calculerVigilance(modules);

            tvVigilance.setText(
                    "Niveau de vigilance : " + vigilance
            );
        }

        chargerProchaineSession(etudiant.getId());
    }

    private String calculerVigilance(List<Module> modules) {

        boolean niveauMoyen = false;
        boolean niveauFaible = false;

        for (Module module : modules) {

            String niveau = module.getVigilance();

            if ("Élevé".equalsIgnoreCase(niveau)
                    || "Eleve".equalsIgnoreCase(niveau)) {
                return "Élevé";
            }

            if ("Moyen".equalsIgnoreCase(niveau)) {
                niveauMoyen = true;
            }

            if ("Faible".equalsIgnoreCase(niveau)) {
                niveauFaible = true;
            }
        }

        if (niveauMoyen) {
            return "Moyen";
        }

        if (niveauFaible) {
            return "Faible";
        }

        return "Non évalué";
    }

    private void chargerProchaineSession(int etudiantId) {

        List<Seance> seances = database.recupSeanceDAO()
                .afficherParEtudiant(etudiantId);

        if (seances == null || seances.isEmpty()) {
            tvNextSession.setText("Aucune session planifiée");
            return;
        }

        Seance prochaine = null;
        Date dateProchaine = null;
        Date maintenant = new Date();

        for (Seance seance : seances) {

            Date dateSeance = convertirDate(
                    seance.getDate(),
                    seance.getHeure()
            );

            if (dateSeance == null || dateSeance.before(maintenant)) {
                continue;
            }

            if (dateProchaine == null || dateSeance.before(dateProchaine)) {
                dateProchaine = dateSeance;
                prochaine = seance;
            }
        }

        if (prochaine == null) {
            tvNextSession.setText("Aucune session future planifiée");
            return;
        }

        String titre = prochaine.getTitre();

        if (titre == null || titre.trim().isEmpty()) {
            titre = "Session d'étude";
        }

        String dateAffichee = prochaine.getDate();
        String heureAffichee = prochaine.getHeure();

        tvNextSession.setText(
                titre + "\n" + dateAffichee + " à " + heureAffichee
        );
    }

    private Date convertirDate(String date, String heure) {

        if (date == null || date.trim().isEmpty()) {
            return null;
        }

        if (heure == null || heure.trim().isEmpty()) {
            heure = "00:00";
        }

        String[] formats = {
                "dd/MM/yyyy HH:mm",
                "d/M/yyyy HH:mm",
                "yyyy-MM-dd HH:mm",
                "dd-MM-yyyy HH:mm",
                "yyyy/MM/dd HH:mm"
        };

        String valeur = date.trim() + " " + heure.trim();

        for (String format : formats) {

            try {
                SimpleDateFormat sdf = new SimpleDateFormat(
                        format,
                        Locale.getDefault()
                );

                sdf.setLenient(false);
                return sdf.parse(valeur);

            } catch (ParseException ignored) {
                // Essayer le format suivant
            }
        }

        return null;
    }

    private void showPopupMenu(View anchor) {

        PopupMenu popup = new PopupMenu(this, anchor);

        popup.getMenuInflater().inflate(
                R.menu.menu_dashboard,
                popup.getMenu()
        );

        popup.setOnMenuItemClickListener(this::handleMenuItem);
        popup.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(
                R.menu.menu_dashboard,
                menu
        );

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (handleMenuItem(item)) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private boolean handleMenuItem(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.action_profil) {

            Toast.makeText(
                    this,
                    "Profil de " + username,
                    Toast.LENGTH_SHORT
            ).show();

            return true;

        } else if (id == R.id.action_apropos) {

            new AlertDialog.Builder(this)
                    .setTitle("À propos")
                    .setMessage(
                            "EduPulse AI\n"
                                    + "Assistant mobile d'aide à la réussite des étudiants.\n"
                                    + "Version 1.0"
                    )
                    .setPositiveButton("OK", null)
                    .show();

            return true;

        } else if (id == R.id.action_deconnexion) {

            new AlertDialog.Builder(this)
                    .setTitle("Déconnexion")
                    .setMessage(
                            "Voulez-vous vraiment vous déconnecter ?"
                    )
                    .setPositiveButton("Oui", (dialog, which) -> {

                        Intent i = new Intent(
                                DashboardActivity.this,
                                LoginActivity.class
                        );

                        i.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK
                                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(i);
                        finish();

                    })
                    .setNegativeButton("Non", null)
                    .show();

            return true;
        }

        return false;
    }
}
