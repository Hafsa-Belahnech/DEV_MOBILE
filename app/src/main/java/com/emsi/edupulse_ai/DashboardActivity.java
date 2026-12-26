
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

import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvVigilance, tvProgression;
    private Button btnModules, btnSuivi, btnConseils;

    private String username = "";
    private String role = "";
    private String vigilance = "Non évalué";

    private AppDB database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // 1. Récupérer les données envoyées par LoginActivity
        Intent intent = getIntent();

        username = intent.getStringExtra("username");
        role = intent.getStringExtra("role");

        if (username == null) {
            username = "";
        }

        if (role == null) {
            role = "";
        }

        // 2. Configurer la Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.title_dashboard);
        }

        // 3. Lier les composants de l'interface XML
        tvWelcome = findViewById(R.id.tvWelcome);
        tvVigilance = findViewById(R.id.tvVigilance);
        tvProgression = findViewById(R.id.tvProgression);

        btnModules = findViewById(R.id.btnModules);
        btnSuivi = findViewById(R.id.btnSuivi);
        btnConseils = findViewById(R.id.btnConseils);

        // 4. Récupérer l'instance de la base Room existante
        database = DatabaseClient.getInstance(this);

        // 5. Navigation vers Mes modules
        btnModules.setOnClickListener(v -> {
            Intent i = new Intent(
                    DashboardActivity.this,
                    ModulesActivity.class
            );

            i.putExtra("username", username);
            startActivity(i);
        });

        // 6. Navigation vers Mon suivi
        btnSuivi.setOnClickListener(v -> {
            Intent i = new Intent(
                    DashboardActivity.this,
                    SuiviActivity.class
            );

            i.putExtra("username", username);
            startActivity(i);
        });

        // 7. Navigation vers Conseils
        btnConseils.setOnClickListener(v -> {
            Intent i = new Intent(
                    DashboardActivity.this,
                    ConseilsActivity.class
            );

            i.putExtra("username", username);
            i.putExtra("vigilance", vigilance);
            startActivity(i);
        });

        // 8. Afficher le PopupMenu au clic sur le message de bienvenue
        tvWelcome.setOnClickListener(this::showPopupMenu);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Actualiser les données à chaque retour sur le Dashboard
        chargerDonneesEtudiant();
    }

    private void chargerDonneesEtudiant() {

        // Affichage par défaut lorsque les données sont indisponibles
        vigilance = "Non évalué";

        String nomAffiche = username.isEmpty()
                ? "Étudiant"
                : username;

        tvWelcome.setText("Bienvenue, " + nomAffiche);
        tvVigilance.setText("Niveau de vigilance : " + vigilance);
        tvProgression.setText("Progression : non disponible");

        if (username.isEmpty()) {
            return;
        }

        // Rechercher l'étudiant connecté dans Room
        Etudiant etudiant = database.recupEtudiantDAO()
                .rechercherParUsername(username);

        if (etudiant == null) {
            Toast.makeText(
                    this,
                    "Étudiant introuvable dans la base",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Récupérer le nom et le rôle depuis la base
        username = etudiant.getUsername();
        role = etudiant.getRole();

        tvWelcome.setText(
                "Bienvenue, " + username + " (" + role + ")"
        );

        // Récupérer uniquement les moduleEntities de l'étudiant connecté
        List<Module> moduleEntities = database.recupModuleDAO()
                .afficherParEtudiant(etudiant.getId());

        if (moduleEntities.isEmpty()) {
            tvProgression.setText(
                    "Progression : —\n0 module suivi"
            );

            return;
        }

        // Calculer la progression moyenne
        int somme = 0;

        for (Module module : moduleEntities) {
            somme += module.getProgression();
        }

        int progression = (int) Math.round(
                (double) somme / moduleEntities.size()
        );

        tvProgression.setText(
                "Progression : " + progression + "% — "
                        + moduleEntities.size() + " moduleEntities suivis"
        );

        // Calculer le niveau de vigilance global
        vigilance = calculerVigilance(moduleEntities);

        tvVigilance.setText(
                "Niveau de vigilance : " + vigilance
        );
    }

    private String calculerVigilance(List<Module> moduleEntities) {

        boolean niveauMoyen = false;
        boolean niveauFaible = false;

        // Retenir le niveau de vigilance le plus élevé
        for (Module module : moduleEntities) {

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

    // Afficher le menu contextuel
    private void showPopupMenu(View anchor) {

        PopupMenu popup = new PopupMenu(this, anchor);

        popup.getMenuInflater().inflate(
                R.menu.menu_dashboard,
                popup.getMenu()
        );

        popup.setOnMenuItemClickListener(this::handleMenuItem);
        popup.show();
    }

    // Créer le menu de la Toolbar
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

    // Gérer les actions du menu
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
