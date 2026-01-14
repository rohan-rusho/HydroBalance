package com.studiophoto.spsgraphy;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextIntake, editTextRecommended;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textHydroBalanceResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextIntake = findViewById(R.id.editTextIntake);
        editTextRecommended = findViewById(R.id.editTextRecommended);
        btnCalculate = findViewById(R.id.btnCalculateHydroBalance);
        btnCopy = findViewById(R.id.btnCopyHydroBalance);
        btnShare = findViewById(R.id.btnShareHydroBalance);
        btnReset = findViewById(R.id.btnResetHydroBalance);
        resultCard = findViewById(R.id.resultCardHydroBalance);
        textHydroBalanceResult = findViewById(R.id.textHydroBalanceResult);

        resultCard.setVisibility(View.VISIBLE);
        textHydroBalanceResult.setText("Hydration balance % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateHydroBalance());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateHydroBalance() {
        String intakeStr = editTextIntake.getText().toString().trim();
        String recommendedStr = editTextRecommended.getText().toString().trim();

        if (intakeStr.isEmpty() || recommendedStr.isEmpty()) {
            Toast.makeText(this, "Enter both intake and recommended amount.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float intake = Float.parseFloat(intakeStr);
            float recommended = Float.parseFloat(recommendedStr);

            if (intake < 0 || recommended <= 0) {
                resultText = "Values must be positive numbers.";
            } else {
                float percentage = (intake / recommended) * 100f;
                if (percentage > 999) percentage = 999;
                resultText = "Hydration Balance: " + String.format("%.1f", percentage) + "%";
            }

            textHydroBalanceResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Hydration Balance:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Hydration Balance:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textHydroBalanceResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Hydration Balance:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("HydroBalance Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Hydration Balance:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextIntake.setText("");
        editTextRecommended.setText("");
        resultText = "";
        textHydroBalanceResult.setText("Hydration balance % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}