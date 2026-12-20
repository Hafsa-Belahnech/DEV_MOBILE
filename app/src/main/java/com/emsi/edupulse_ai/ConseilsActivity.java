 /*
  * Projet : EduPulse AI
  * Fichier : ConseilsActivity.java
  * Description : Affichage des conseils selon le niveau de vigilance et
  *               envoi d'une demande de soutien (enregistrée dans Room).
  */
 package com.emsi.edupulse_ai;

 import android.content.Intent;
 import android.os.Bundle;
 import android.widget.Button;
 import android.widget.CheckBox;
 import android.widget.LinearLayout;
 import android.widget.RadioGroup;
 import android.widget.TextView;
 import android.widget.Toast;

 import androidx.appcompat.app.AlertDialog;
 import androidx.appcompat.app.AppCompatActivity;
 import androidx.appcompat.widget.Toolbar;

 import com.emsi.edupulse_ai.database.AppDB;
 import com.emsi.edupulse_ai.database.DatabaseClient;
 import com.emsi.edupulse_ai.entity.DemandeSoutien;
 import com.emsi.edupulse_ai.entity.Etudiant;

 import java.util.ArrayList;

 public class ConseilsActivity extends AppCompatActivity {

     // Clé de l'Intent contenant le nom d'utilisateur (envoyée par DashboardActivity).
     private static final String EXTRA_USERNAME = "username";

     private TextView tvModule, tvVigilance;
     private LinearLayout containerConseils;
     private RadioGroup rgRessenti;
     private CheckBox cbComprehension, cbTemps, cbMotivation, cbOrganisation;
     private Button btnEnvoyer, btnRetour;

     private String moduleName;
     private String vigilance;

     // Nom de l'étudiant connecté (peut être null si l'écran précédent ne l'a pas transmis).
     private String username;

     // Accès à la base Room (même instance unique que le reste de l'application).
     private AppDB database;

     @Override
     protected void onCreate(Bundle savedInstanceState) {
         super.onCreate(savedInstanceState);
         setContentView(R.layout.activity_conseils);

         // Toolbar avec flèche de retour
         Toolbar toolbar = findViewById(R.id.toolbar);
         setSupportActionBar(toolbar);
         if (getSupportActionBar() != null) {
             getSupportActionBar().setDisplayHomeAsUpEnabled(true);
         }

         // findViewById : relier le Java au XML
         tvModule = findViewById(R.id.tvModule);
         tvVigilance = findViewById(R.id.tvVigilance);
         containerConseils = findViewById(R.id.containerConseils);
         rgRessenti = findViewById(R.id.rgRessenti);
         cbComprehension = findViewById(R.id.cbComprehension);
         cbTemps = findViewById(R.id.cbTemps);
         cbMotivation = findViewById(R.id.cbMotivation);
         cbOrganisation = findViewById(R.id.cbOrganisation);
         btnEnvoyer = findViewById(R.id.btnEnvoyer);
         btnRetour = findViewById(R.id.btnRetour);

         // Récupérer l'instance de la base Room existante
         database = DatabaseClient.getInstance(this);

         // 1) Récupérer les données envoyées par l'activité précédente (Intent)
         Intent intent = getIntent();
         moduleName = intent.getStringExtra("module_name");
         vigilance = intent.getStringExtra("vigilance");
         username = intent.getStringExtra(EXTRA_USERNAME);
         if (moduleName == null) moduleName = "Général";
         if (vigilance == null) vigilance = "moyen";

         tvModule.setText("Module : " + moduleName);
         tvVigilance.setText("Vigilance : " + vigilance);

         // 2) Afficher les conseils dynamiquement dans containerConseils
         afficherConseils(getConseils(vigilance));

         // 3) Bouton Envoyer : vérifier le ressenti puis demander confirmation
         btnEnvoyer.setOnClickListener(v -> {
             if (rgRessenti.getCheckedRadioButtonId() == -1) {
                 Toast.makeText(ConseilsActivity.this,
                         "Veuillez indiquer votre ressenti", Toast.LENGTH_SHORT).show();
             } else {
                 afficherConfirmation();
             }
         });

         // 4) Bouton Retour -> revient à l'écran précédent
         btnRetour.setOnClickListener(v -> finish());
     }

     /** Ajoute chaque conseil sous forme de bloc lisible et complet. */
     private void afficherConseils(ArrayList<String> conseils) {
         containerConseils.removeAllViews();

         float density = getResources().getDisplayMetrics().density;
         int pad = (int) (12 * density);
         int marginTop = (int) (8 * density);
         int textColor = getResources().getColor(R.color.text_primary, getTheme());

         for (int i = 0; i < conseils.size(); i++) {
             String conseil = conseils.get(i);

             TextView tvConseil = new TextView(this);
             tvConseil.setText("• " + conseil);
             tvConseil.setTextColor(textColor);
             tvConseil.setTextSize(14f);
             tvConseil.setBackgroundResource(R.drawable.bg_tile);
             tvConseil.setPadding(pad, pad, pad, pad);

             LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                     LinearLayout.LayoutParams.MATCH_PARENT,
                     LinearLayout.LayoutParams.WRAP_CONTENT
             );
             if (i > 0) {
                 params.topMargin = marginTop;
             }
             tvConseil.setLayoutParams(params);

             tvConseil.setOnClickListener(v ->
                     Toast.makeText(ConseilsActivity.this, conseil, Toast.LENGTH_SHORT).show()
             );

             containerConseils.addView(tvConseil);
         }
     }

     /** Liste de conseils selon le niveau de vigilance. */
     private ArrayList<String> getConseils(String niveau) {
         ArrayList<String> liste = new ArrayList<>();
         if (niveau.equalsIgnoreCase("faible")) {
             liste.add("Continuez sur cette bonne lancée");
             liste.add("Révisez régulièrement pour consolider vos acquis");
             liste.add("Aidez vos camarades : expliquer renforce la compréhension");
         } else if (niveau.equalsIgnoreCase("élevé") || niveau.equalsIgnoreCase("eleve")) {
             liste.add("Contactez votre enseignant dès que possible");
             liste.add("Planifiez des sessions courtes mais quotidiennes");
             liste.add("Reprenez les bases du module avant les exercices");
             liste.add("Demandez un soutien personnalisé ci-dessous");
         } else { // moyen
             liste.add("Planifiez vos révisions chaque semaine");
             liste.add("Faites les exercices corrigés du module");
             liste.add("Posez vos questions en cours ou en TD");
         }
         return liste;
     }

     /** Retourne le texte du ressenti choisi (utilisé pour le résumé et pour Room). */
     private String getRessentiTexte() {
         int id = rgRessenti.getCheckedRadioButtonId();
         if (id == R.id.rbBien) {
             return "bien";
         } else if (id == R.id.rbMoyen) {
             return "un peu perdu(e)";
         } else if (id == R.id.rbDifficile) {
             return "grande difficulté";
         }
         return "";
     }

     /** Retourne la liste des difficultés cochées, séparées par des virgules. */
     private String getDifficultesTexte() {
         ArrayList<String> difficultes = new ArrayList<>();
         if (cbComprehension.isChecked()) difficultes.add("compréhension");
         if (cbTemps.isChecked()) difficultes.add("temps");
         if (cbMotivation.isChecked()) difficultes.add("motivation");
         if (cbOrganisation.isChecked()) difficultes.add("organisation");

         if (difficultes.isEmpty()) {
             return "aucune";
         }
         // Concaténation manuelle (String.join exige l'API 26, le minSdk est 24)
         StringBuilder sb = new StringBuilder();
         for (int i = 0; i < difficultes.size(); i++) {
             if (i > 0) sb.append(", ");
             sb.append(difficultes.get(i));
         }
         return sb.toString();
     }

     /** Construit le résumé de la demande. */
     private String construireResume() {
         StringBuilder sb = new StringBuilder();
         sb.append("Module : ").append(moduleName).append("\n");

         String ressenti = getRessentiTexte();
         if (!ressenti.isEmpty()) {
             sb.append("Ressenti : ").append(ressenti).append("\n");
         }

         sb.append("Difficultés :");
         if (cbComprehension.isChecked()) sb.append(" compréhension");
         if (cbTemps.isChecked()) sb.append(" temps");
         if (cbMotivation.isChecked()) sb.append(" motivation");
         if (cbOrganisation.isChecked()) sb.append(" organisation");
         if (!cbComprehension.isChecked() && !cbTemps.isChecked()
                 && !cbMotivation.isChecked() && !cbOrganisation.isChecked()) {
             sb.append(" aucune");
         }
         return sb.toString();
     }

     /** AlertDialog de confirmation avant l'envoi. */
     private void afficherConfirmation() {
         new AlertDialog.Builder(this)
                 .setTitle("Confirmer la demande")
                 .setMessage(construireResume() + "\n\nEnvoyer la demande de soutien ?")
                 .setPositiveButton("Envoyer", (dialog, which) -> {
                     // On ferme l'écran uniquement si l'enregistrement a réussi.
                     if (enregistrerDemande()) {
                         Toast.makeText(ConseilsActivity.this,
                                 "Demande de soutien envoyée !", Toast.LENGTH_LONG).show();
                         finish();
                     }
                 })
                 .setNegativeButton("Annuler", null)
                 .show();
     }

     /**
      * Enregistre la demande de soutien dans Room (table demandes_soutien).
      * Utilise uniquement EtudiantDAO (pour retrouver l'étudiant connecté)
      * et DemandeSoutienDAO (pour l'insertion).
      *
      * @return true si la demande a bien été enregistrée, false sinon
      */
     private boolean enregistrerDemande() {
         // Sans nom d'utilisateur, impossible de rattacher la demande à un étudiant
         // (clé étrangère etudiantId obligatoire dans la table).
         if (username == null || username.trim().isEmpty()) {
             Toast.makeText(this,
                     "Étudiant non identifié : demande non enregistrée",
                     Toast.LENGTH_LONG).show();
             return false;
         }

         try {
             // Retrouver l'étudiant connecté dans la base
             Etudiant etudiant = database.recupEtudiantDAO()
                     .rechercherParUsername(username);

             if (etudiant == null) {
                 Toast.makeText(this,
                         "Étudiant introuvable dans la base",
                         Toast.LENGTH_LONG).show();
                 return false;
             }

             // Créer la demande avec les informations saisies
             DemandeSoutien demande = new DemandeSoutien(
                     etudiant.getId(),
                     moduleName,
                     vigilance,
                     getRessentiTexte(),
                     getDifficultesTexte(),
                     System.currentTimeMillis()
             );

             // Insérer dans Room : renvoie l'identifiant généré (-1 en cas d'échec)
             long idInsere = database.recupDemandeSoutienDAO().inserer(demande);

             if (idInsere <= 0) {
                 Toast.makeText(this,
                         "Échec de l'enregistrement de la demande",
                         Toast.LENGTH_LONG).show();
                 return false;
             }
             return true;

         } catch (Exception e) {
             // Sécurité : une erreur Room ne doit pas faire planter l'application
             Toast.makeText(this,
                     "Erreur lors de l'enregistrement de la demande",
                     Toast.LENGTH_LONG).show();
             return false;
         }
     }

     /** Flèche de la Toolbar -> retour. */
     @Override
     public boolean onSupportNavigateUp() {
         finish();
         return true;
     }
 }
