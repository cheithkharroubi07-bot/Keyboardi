package com.clavier.frar;

import android.content.Intent;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;

public class SpringKeyboardService extends InputMethodService {
    private boolean isArabic = false;
    private boolean isSymbols = false;
    private boolean isShift = false;
    private LinearLayout rootLayout;

    private final String[][] frRows = {
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
            {"A", "Z", "E", "R", "T", "Y", "U", "I", "O", "P"},
            {"Q", "S", "D", "F", "G", "H", "J", "K", "L", "M"},
            {"SHIFT", "W", "X", "C", "V", "B", "N", "’", "DEL"}
    };

    private final String[][] arRows = {
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
            {"ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"},
            {"ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"},
            {"ذ", "ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "DEL"}
    };

    private final String[][] symRows = {
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
            {"@", "#", "$", "_", "&", "-", "+", "(", ")", "/"},
            {"*", "\"", "'", ":", ";", "!", "?", "%", "=", "\\"},
            {"<", ">", "[", "]", "{", "}", ",", ".", "DEL"}
    };

    @Override
    public View onCreateInputView() {
        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor("#EAEEF3"));
        int pad = dp(6);
        rootLayout.setPadding(pad, pad, pad, dp(12));
        buildKeyboard();
        return rootLayout;
    }

    private void buildKeyboard() {
        rootLayout.removeAllViews();

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)));
        toolbar.setGravity(Gravity.CENTER_VERTICAL);

        String[] tools = {"✨", "☺", "🌐", "📋", "⚙", "⋯"};
        String[] toolCodes = {"AI", "EMOJI", "LANG", "CLIP", "SETTINGS", "MORE"};
        for (int i = 0; i < tools.length; i++) {
            SpringButton btn = new SpringButton(this, tools[i], toolCodes[i], true, false);
            btn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            btn.setOnKeyPressListener(this::handleKey);
            toolbar.addView(btn);
        }
        rootLayout.addView(toolbar);

        String[][] rows = isSymbols ? symRows : (isArabic ? arRows : frRows);
        for (String[] row : rows) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

            for (String key : row) {
                boolean isSpecial = key.equals("SHIFT") || key.equals("DEL");
                String label = key;
                if (key.equals("SHIFT")) label = "⇧";
                if (key.equals("DEL")) label = "⌫";
                if (!isArabic && !isSymbols && !isSpecial && !isShift) {
                    label = key.toLowerCase();
                }

                SpringButton btn = new SpringButton(this, label, key, isSpecial, false);
                float weight = isSpecial ? 1.4f : 1f;
                btn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight));
                btn.setOnKeyPressListener(this::handleKey);
                rowLayout.addView(btn);
            }
            rootLayout.addView(rowLayout);
        }

        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        addBottomBtn(bottomRow, isSymbols ? "ABC" : "!#1", "SYM", true, 1.3f);
        addBottomBtn(bottomRow, "☺", "EMOJI", true, 1f);
        addBottomBtn(bottomRow, isArabic ? "< العربية >" : "< Français (FR) >", "SPACE", false, 4.2f);
        addBottomBtn(bottomRow, isArabic ? "،" : ".", isArabic ? "،" : ".", false, 1f);
        addBottomBtn(bottomRow, "↵", "ENTER", true, 1.5f);

        rootLayout.addView(bottomRow);
    }

    private void addBottomBtn(LinearLayout parent, String label, String code, boolean special, float weight) {
        SpringButton btn = new SpringButton(this, label, code, special, false);
        btn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight));
        btn.setOnKeyPressListener(this::handleKey);
        parent.addView(btn);
    }

    private void handleKey(String code) {
        InputConnection ic = getCurrentInputConnection();
        if (code.equals("LANG")) {
            isArabic = !isArabic;
            isSymbols = false;
            buildKeyboard();
            return;
        }
        if (code.equals("SYM")) {
            isSymbols = !isSymbols;
            buildKeyboard();
            return;
        }
        if (code.equals("SHIFT")) {
            isShift = !isShift;
            buildKeyboard();
            return;
        }
        if (code.equals("SETTINGS")) {
            Intent intent = new Intent(this, SettingsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            return;
        }
        if (ic == null) return;

        switch (code) {
            case "DEL":
                ic.deleteSurroundingText(1, 0);
                break;
            case "SPACE":
                ic.commitText(" ", 1);
                break;
            case "ENTER":
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
                break;
            case "EMOJI":
                ic.commitText("😊", 1);
                break;
            case "AI":
            case "CLIP":
            case "MORE":
                break;
            default:
                String text = (!isArabic && !isSymbols && !isShift) ? code.toLowerCase() : code;
                ic.commitText(text, 1);
                break;
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
