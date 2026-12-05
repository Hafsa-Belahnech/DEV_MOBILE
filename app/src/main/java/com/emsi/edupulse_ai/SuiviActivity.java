/*
 * Projet : EduPulse AI
 * Fichier : SuiviActivity.java
 * Description : Suivi des sessions d'étude (EditText, Spinner, DatePickerDialog,
 *               TimePickerDialog, CheckBox, ajout/suppression avec notifyDataSetChanged,
 *               AlertDialog de suppression)
 * Responsable : MEMBRE 4 (zakia azizi)
 */
package com.emsi.edupulse_ai;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class SuiviActivity extends AppCompatActivity {

    // Vues
    private EditText etTitre;
    private Spinner spinnerModule;
    private Button btnDate, btnHeure, btnAjouter, btnRetour;
    private TextView tvDateHeure, tvVide;
    private CheckBox cbRappel;
    private ListView listSessions;

    // Données (liste des sessions affichées) + adapter
    private final ArrayList<String> sessions = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    // Date et heure choisies (null tant que l'utilisateur n'a rien choisi)
    private String dateChoisie = null;
    private String heureChoisie = null;

    // Modules : mêmes noms que dans ModulesActivity
    private final String[] modules = {
            "Programmation Java",
            "Bases de données",
            "Réseaux",
            "Mathématiques",
            "Anglais",
            "Systèmes d'exploitation"
    };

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

        // 3. Spinner des modules
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, modules);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerModule.setAdapter(spinnerAdapter);

        // 4. ListView + ArrayAdapter
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, sessions);
        listSessions.setAdapter(adapter);
        mettreAJourVide();

        // 5. Boutons Date / Heure
        btnDate.setOnClickListener(v -> afficherDatePicker());
        btnHeure.setOnClickListener(v -> afficherTimePicker());

        // 6. Bouton Ajouter
        btnAjouter.setOnClickListener(v -> ajouterSession());

        // 7. Clic sur une session -> confirmation de suppression
        listSessions.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                confirmerSuppression(position);
            }
        });

        // 8. Bouton Retour -> revient au Dashboard
        btnRetour.setOnClickListener(v -> finish());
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

    /** Vérifie les champs puis ajoute la session à la liste. */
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
        StringBuilder sb = new StringBuilder();
        sb.append(titre).append("\n")
                .append(module).append(" • ")
                .append(dateChoisie).append(" à ").append(heureChoisie);
        if (cbRappel.isChecked()) {
            sb.append("  🔔");
        }

        sessions.add(0, sb.toString());     // la plus récente en haut
        adapter.notifyDataSetChanged();     // rafraîchir la ListView
        mettreAJourVide();

        Toast.makeText(this, "Session ajoutée", Toast.LENGTH_SHORT).show();
        reinitialiserFormulaire();
    }

    /** AlertDialog de confirmation avant suppression. */
    private void confirmerSuppression(int position) {
        final String session = sessions.get(position);
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la session")
                .setMessage(session + "\n\nVoulez-vous vraiment supprimer cette session ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    sessions.remove(position);
                    adapter.notifyDataSetChanged();
                    mettreAJourVide();
                    Toast.makeText(SuiviActivity.this, "Session supprimée", Toast.LENGTH_SHORT).show();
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
