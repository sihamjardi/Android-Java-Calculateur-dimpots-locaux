package com.example.calculateur;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText surfaceInput, piecesInput;
    private CheckBox piscineCheckbox;
    private TextView resultBreakdown;
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");

    // Paramètres du calcul (facile à adapter)
    private final double TARIF_PAR_M2 = 2.0;        // DH / m²
    private final double TARIF_PAR_PIECE = 50.0;    // DH / pièce
    private final double SUPPL_PISCINE = 100.0;     // DH si piscine

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        surfaceInput = findViewById(R.id.input_surface);
        piecesInput = findViewById(R.id.input_pieces);
        piscineCheckbox = findViewById(R.id.checkbox_piscine);
        resultBreakdown = findViewById(R.id.result_breakdown);

        Button calculBtn = findViewById(R.id.button_calcul);
        calculBtn.setOnClickListener(v -> {
            hideKeyboard();
            calculer();
        });
    }

    private void calculer() {
        String surfStr = surfaceInput.getText().toString().trim();
        String piecesStr = piecesInput.getText().toString().trim();

        if (surfStr.isEmpty() || piecesStr.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        double surface;
        int pieces;
        try {
            // accepter les décimales pour la surface
            surface = Double.parseDouble(surfStr.replace(',', '.'));
            pieces = Integer.parseInt(piecesStr);
            if (surface < 0 || pieces < 0) {
                throw new NumberFormatException("Négatif");
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.error_number), Toast.LENGTH_SHORT).show();
            return;
        }

        boolean piscine = piscineCheckbox.isChecked();

        // Calculs
        double impotBase = surface * TARIF_PAR_M2;
        double supplement = pieces * TARIF_PAR_PIECE + (piscine ? SUPPL_PISCINE : 0.0);
        double total = impotBase + supplement;

        // Formatage
        String baseStr = moneyFormat.format(impotBase) + " DH";
        String suppStr = moneyFormat.format(supplement) + " DH";
        String totalStr = moneyFormat.format(total) + " DH";

        // Affichage détaillé (utiliser strings.xml)
        StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.impot_base, baseStr)).append("\n");
        sb.append(getString(R.string.impot_supp, suppStr)).append("\n");
        sb.append(getString(R.string.impot_total, totalStr));

        resultBreakdown.setText(sb.toString());
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager)
                    getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
