package com.clavier.frar;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.parseColor("#EAEEF3"));
        layout.setPadding(dp(24), dp(24), dp(24), dp(24));

        TextView title = new TextView(this);
        title.setText("Clavier FR / AR");
        title.setTextSize(26f);
        title.setTextColor(Color.parseColor("#1C1C1E"));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(32));
        layout.addView(title);

        SpringButton enableBtn = new SpringButton(this, "1. Activer le clavier", "ENABLE", false, true);
        enableBtn.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        enableBtn.setOnKeyPressListener(code -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        layout.addView(enableBtn);

        TextView space = new TextView(this);
        space.setHeight(dp(16));
        layout.addView(space);

        SpringButton selectBtn = new SpringButton(this, "2. Choisir le clavier", "SELECT", false, true);
        selectBtn.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        selectBtn.setOnKeyPressListener(code -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        layout.addView(selectBtn);

        setContentView(layout);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
