/*
 * Projet : EduPulse AI
 * Fichier : LoginActivity.java
 * Description : Interface d'authentification de l'étudiant (identifiant, mot de passe)
 * Responsable :
 *  - HAFSA BELAHNECH
 */

package com.emsi.edupulse_ai;

import android.content.Intent; //Intent est une classe Android utilisée pour demander une action au système Android.
import android.os.Bundle; //Bundle est un objet qui permet de stocker et transmettre des données sous forme de paires clé-valeur
//Android utilise ce paramètre pour transmettre les informations de restauration de l'Activity, notamment lors de certaines recréations de l'écran.
import android.view.inputmethod.EditorInfo; //Cette classe contient des constantes relatives aux actions du clavier virtuel. Cette constante permet de reconnaître l'action « Done » lorsque l'étudiant termine de saisir son mot de passe. Cela permet de lancer la connexion depuis le clavier, sans obliger l'utilisateur à cliquer sur le bouton.
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast; //Toast permet d'afficher un petit message temporaire à l'écran, pour informer l'utilisateur lorsque les identifiants sont incorrects..

import androidx.appcompat.app.AppCompatActivity; //Activity b compatibilité AndroidX.


//imports de Room
import com.emsi.edupulse_ai.dao.EtudiantDAO;
import com.emsi.edupulse_ai.database.AppDB;
import com.emsi.edupulse_ai.database.DatabaseClient;
import com.emsi.edupulse_ai.entity.Etudiant;

//imports de Java
import java.util.Locale; //permet de convertir le username en minuscules de manière indépendante de la langue configurée sur le téléphone.
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*
 * LoginActivity représente l'écran de connexion de l'application EduPulse AI.
 * Cette classe permet à l'étudiant de saisir ses identifiants,
 * de vérifier ses informations dans la base Room et d'accéder au Dashboard.
 */
public class LoginActivity extends AppCompatActivity {
//AppCompatActivity est une classe AndroidX qui permet de créer une Activity avec des fonctionnalités de compatibilité.
    /*
     * Constantes utilisées pour transmettre les informations
     * de l'étudiant à la prochaine Activity avec un Intent.
     *
     * EXTRA_USERNAME conserve la clé "username" déjà utilisée
     * dans les autres parties du projet.
     */

    //Clés constants bach nssifto données f Intent l'Activity jaya.
    public static final String EXTRA_USERNAME = "username"; //Elles permettent de transmettre des informations entre deux Activities en utilisant des clés connues.
    public static final String EXTRA_ETUDIANT_ID = "etudiant_id";
    public static final String EXTRA_ROLE = "role";

    // Déclaration des composants graphiques de l'écran de connexion.
    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;

    // DAO permettant d'effectuer les opérations sur la table Etudiant.
    private EtudiantDAO etudiantDAO;

    /*
     * Création d'un thread secondaire pour exécuter les requêtes
     * de la base de données sans bloquer l'interface utilisateur.
     */
    private final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    /*
     * Méthode appelée automatiquement lors de la création de l'Activity.
     * Elle initialise l'interface graphique et prépare l'accès à Room.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); //Le paramètre savedInstanceState peut contenir les informations précédemment sauvegardées lorsque l'Activity est recréée.

        // Association de cette Activity avec son fichier XML.
        setContentView(R.layout.activity_login);

        // Récupération des composants graphiques à partir de leurs IDs XML.
        etUsername = findViewById(R.id.etUsername); //- findViewById() recherche un composant dans le layout affiché., - R.id.etUsername correspond à l'identifiant déclaré dans le XML, - Le résultat est affecté à la variable etUsername.
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        /*
         * Récupération de l'instance unique de la base de données.
         * DatabaseClient assure la gestion de cette instance.
         */
        AppDB database =
                DatabaseClient.getInstance(getApplicationContext());

        /*
         * Récupération du DAO des étudiants.
         * Ce DAO permet notamment de vérifier les identifiants
         * saisis par l'utilisateur.
         */
        etudiantDAO = database.recupEtudiantDAO();

        // Déclenchement de la connexion lorsque l'utilisateur clique sur le bouton.
        btnLogin.setOnClickListener(v -> tenterConnexion());


        /*
         * Permet également de lancer la connexion lorsque l'utilisateur
         * appuie sur le bouton "Done" du clavier après avoir saisi son mot de passe.
         */
        etPassword.setOnEditorActionListener((v, actionId, event) -> {

            if (actionId == EditorInfo.IME_ACTION_DONE) {

                // Appel de la méthode de vérification des identifiants.
                tenterConnexion();

                return true;
            }

            return false;
        });
    }

    /*
     * Cette méthode vérifie les informations saisies par l'étudiant.
     * Elle interroge la base de données Room pour vérifier
     * si le nom d'utilisateur et le mot de passe correspondent.
     */
    private void tenterConnexion() {

        // Récupération du nom d'utilisateur et suppression des espaces inutiles.
        String user = etUsername.getText().toString()
                .trim() //kay7ayyad spaces
                .toLowerCase(Locale.ROOT);

        // Récupération du mot de passe saisi.
        String pwd = etPassword.getText().toString();

        // Vérification que le nom d'utilisateur n'est pas vide.
        if (user.isEmpty()) {

            etUsername.setError("Veuillez saisir votre identifiant");
            etUsername.requestFocus();

            return;
        }

        // Vérification que le mot de passe n'est pas vide.
        if (pwd.isEmpty()) {

            etPassword.setError("Veuillez saisir votre mot de passe");
            etPassword.requestFocus();

            return;
        }

        // Désactivation temporaire du bouton pour éviter plusieurs clics.
        btnLogin.setEnabled(false);

        /*
         * Exécution de la requête Room dans un thread secondaire.
         * La méthode verifierConnexion() recherche un étudiant
         * correspondant au nom d'utilisateur et au mot de passe.
         */
        databaseExecutor.execute(() -> {

            Etudiant etudiant =
                    etudiantDAO.verifierConnexion(user, pwd); //Requête f background thread.

            /*
             * Retour au thread principal pour mettre à jour l'interface
             * et afficher le résultat de la connexion.
             */
            runOnUiThread(() -> {

                // Réactivation du bouton après la fin de la requête.
                btnLogin.setEnabled(true);

                // Si aucun étudiant ne correspond aux identifiants saisis.
                if (etudiant == null) {

                    Toast.makeText(
                            LoginActivity.this,
                            "Identifiant ou mot de passe incorrect",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                /*
                 * Si les identifiants sont corrects, création d'un Intent
                 * pour ouvrir DashboardActivity.
                 */
                Intent intent = new Intent(
                        LoginActivity.this,
                        DashboardActivity.class
                );

                /*
                 * Transmission des informations de l'étudiant.
                 * La clé "username" reste identique à celle utilisée
                 * précédemment dans le projet.
                 */
                intent.putExtra(EXTRA_USERNAME, etudiant.getUsername());

                // Transmission de l'identifiant unique de l'étudiant.
                intent.putExtra(EXTRA_ETUDIANT_ID, etudiant.getId());

                // Transmission du rôle de l'étudiant.
                intent.putExtra(EXTRA_ROLE, etudiant.getRole());

                // Ouverture de l'écran Dashboard.
                startActivity(intent);

                // Fermeture de l'écran Login après une connexion réussie.
                finish();
            });
        });
    }

    /*
     * Méthode appelée lorsque l'Activity est détruite.
     * Elle arrête l'ExecutorService pour libérer ses ressources.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();

        databaseExecutor.shutdown();
    }
}
