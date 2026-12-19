
/*
 * Projet : EduPulse AI
 * Fichier : LoginActivity.java
 * Description : Interface d'authentification de l'étudiant
 * Responsable : HAFSA BELAHNECH
 */

package com.emsi.edupulse_ai;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.emsi.edupulse_ai.database.AppDB;
import com.emsi.edupulse_ai.database.DatabaseClient;
import com.emsi.edupulse_ai.entity.Etudiant;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    // Clés utilisées pour transmettre les informations vers les autres Activities.
    public static final String EXTRA_USERNAME = "username";
    public static final String EXTRA_ETUDIANT_ID = "etudiantId";
    public static final String EXTRA_ROLE = "role";

    private EditText etUsername, etPassword;
    private Button btnLogin;

    // Référence vers la base de données Room.
    private AppDB db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Récupération des composants de l'interface.
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Initialisation de la base de données.
        db = DatabaseClient.getInstance(this);

        // Action du bouton de connexion.
        btnLogin.setOnClickListener(v -> tenterConnexion());

        // Valider depuis la touche "Terminé" du clavier.
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                tenterConnexion();
                return true;
            }
            return false;
        });
    }

    private void tenterConnexion() {

        String user = etUsername.getText().toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        String pwd = etPassword.getText().toString();

        // 1) Vérification des champs non vides.
        if (user.isEmpty()) {
            etUsername.setError(getString(R.string.error_username_empty));
            etUsername.requestFocus();
            return;
        }

        if (pwd.isEmpty()) {
            etPassword.setError(getString(R.string.error_password_empty));
            etPassword.requestFocus();
            return;
        }

        // 2) Vérification des identifiants dans la base de données Room.
        Etudiant etudiant = db.recupEtudiantDAO()
                .verifierConnexion(user, pwd);

        if (etudiant == null) {
            Toast.makeText(
                    this,
                    R.string.error_credentials,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // 3) Connexion réussie : ouverture du tableau de bord.
        Intent intent = new Intent(
                LoginActivity.this,
                DashboardActivity.class
        );

        // Transmission des informations de l'étudiant connecté.
        intent.putExtra(EXTRA_USERNAME, etudiant.getUsername());
        intent.putExtra(EXTRA_ETUDIANT_ID, etudiant.getId());
        intent.putExtra(EXTRA_ROLE, etudiant.getRole());

        startActivity(intent);

        // Empêche le retour vers l'écran de connexion.
        finish();
    }
}
