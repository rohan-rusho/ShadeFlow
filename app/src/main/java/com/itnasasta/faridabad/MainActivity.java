package com.itnasasta.faridabad;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    EditText inputColor;
    View colorPreview;
    Button btnGenerate, btnReset, btnShare;
    LinearLayout gradientPaletteHolder;
    TextView textPaletteCodes;

    String lastBaseColor = "#2196F3";
    List<String[]> lastGradients = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputColor = findViewById(R.id.inputColor);
        colorPreview = findViewById(R.id.colorPreview);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnReset = findViewById(R.id.btnReset);
        btnShare = findViewById(R.id.btnShare);
        gradientPaletteHolder = findViewById(R.id.gradientPaletteHolder);
        textPaletteCodes = findViewById(R.id.textPaletteCodes);

        btnShare.setVisibility(View.GONE);

        // Initial preview
        colorPreview.setBackgroundColor(Color.parseColor(lastBaseColor));

        // Preview color when typing
        inputColor.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) updateColorPreview();
        });

        btnGenerate.setOnClickListener(v -> {
            updateColorPreview();
            String baseColor = inputColor.getText().toString().trim();
            if (!isValidHex(baseColor)) {
                Toast.makeText(this, "Please enter a valid color hex (e.g. #2196F3)", Toast.LENGTH_SHORT).show();
                return;
            }
            lastBaseColor = baseColor;
            showGradients(baseColor);
            btnShare.setVisibility(View.VISIBLE);
        });

        btnReset.setOnClickListener(v -> {
            inputColor.setText("");
            colorPreview.setBackgroundColor(Color.parseColor("#CCCCCC"));
            gradientPaletteHolder.removeAllViews();
            textPaletteCodes.setText("");
            btnShare.setVisibility(View.GONE);
        });

        btnShare.setOnClickListener(v -> sharePalette());
    }

    private void updateColorPreview() {
        String color = inputColor.getText().toString().trim();
        if (isValidHex(color)) {
            colorPreview.setBackgroundColor(Color.parseColor(color));
        } else {
            colorPreview.setBackgroundColor(Color.parseColor("#CCCCCC"));
        }
    }

    private boolean isValidHex(String hex) {
        return !TextUtils.isEmpty(hex) && hex.matches("^#([A-Fa-f0-9]{6})$");
    }

    private void showGradients(String baseColor) {
        gradientPaletteHolder.removeAllViews();
        lastGradients.clear();

        // Example combos: you can expand this logic!
        int base = Color.parseColor(baseColor);
        int lighter = lightenColor(base, 0.4f);
        int darker = darkenColor(base, 0.4f);
        int accent1 = shiftHue(base, 30);
        int accent2 = shiftHue(base, -30);

        String[] combos = {
                baseColor + "," + colorToHex(lighter),
                baseColor + "," + colorToHex(darker),
                baseColor + "," + colorToHex(accent1),
                baseColor + "," + colorToHex(accent2),
                colorToHex(lighter) + "," + colorToHex(darker)
        };

        StringBuilder codes = new StringBuilder();
        for (String combo : combos) {
            String[] colors = combo.split(",");
            lastGradients.add(colors);
            View gradientView = makeGradientView(colors[0], colors[1]);
            gradientPaletteHolder.addView(gradientView);

            codes.append(String.format("Gradient: %s → %s\n", colors[0], colors[1]));
        }
        textPaletteCodes.setText(codes.toString().trim());
    }

    private View makeGradientView(String colorStart, String colorEnd) {
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor(colorStart), Color.parseColor(colorEnd)});
        gd.setCornerRadius(16f);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 60, 1f);
        params.setMargins(8, 0, 8, 0);

        View v = new View(this);
        v.setLayoutParams(params);
        v.setBackground(gd);
        return v;
    }

    private int lightenColor(int color, float amount) {
        int r = (int) ((Color.red(color) * (1 - amount) / 1.0f) + (255 * amount));
        int g = (int) ((Color.green(color) * (1 - amount) / 1.0f) + (255 * amount));
        int b = (int) ((Color.blue(color) * (1 - amount) / 1.0f) + (255 * amount));
        return Color.rgb(r, g, b);
    }

    private int darkenColor(int color, float amount) {
        int r = (int) (Color.red(color) * (1 - amount));
        int g = (int) (Color.green(color) * (1 - amount));
        int b = (int) (Color.blue(color) * (1 - amount));
        return Color.rgb(r, g, b);
    }

    private int shiftHue(int color, float degrees) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[0] = (hsv[0] + degrees) % 360f;
        if (hsv[0] < 0) hsv[0] += 360f;
        return Color.HSVToColor(hsv);
    }

    private String colorToHex(int color) {
        return String.format("#%02X%02X%02X", Color.red(color), Color.green(color), Color.blue(color));
    }

    private void sharePalette() {
        if (lastGradients.isEmpty()) return;
        StringBuilder shareText = new StringBuilder("ShadeFlow Gradient Combos:\n");
        for (String[] combo : lastGradients) {
            shareText.append(combo[0]).append(" → ").append(combo[1]).append("\n");
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText.toString().trim());
        startActivity(Intent.createChooser(shareIntent, "Share Gradient Palette"));
    }
}