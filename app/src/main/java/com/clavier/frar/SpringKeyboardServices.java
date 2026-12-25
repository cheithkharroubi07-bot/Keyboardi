package com.clavier.frar;

import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.view.Gravity;
import android.view.View;
import android.widget.PopupWindow;
import android.widget.TextView;

public class SpringKeyboardService extends InputMethodService {

    private PopupWindow keyPopup;
    private TextView popupText;
    private AudioManager audioManager;

    public void initFeedback(View keyboardRoot) {
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);

        popupText = new TextView(this);
        popupText.setTextSize(26f);
        popupText.setTextColor(Color.parseColor("#111827"));
        popupText.setGravity(Gravity.CENTER);
        popupText.setBackgroundResource(R.drawable.bg_key_popup);

        keyPopup = new PopupWindow(popupText, 140, 170, false);
        keyPopup.setTouchable(false);
    }

    public void onKeyPressDown(View keyView, String label) {
        if (audioManager != null) {
            audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD);
        }
        if (keyPopup != null && keyView != null && keyView.getWindowToken() != null && label != null && !label.isEmpty()) {
            popupText.setText(label);
            int xOffset = (keyView.getWidth() - 140) / 2;
            int yOffset = -keyView.getHeight() - 180;
            keyPopup.showAsDropDown(keyView, xOffset, yOffset);
        }
    }

    public void onKeyPressUp() {
        if (keyPopup != null && keyPopup.isShowing()) {
            keyPopup.dismiss();
        }
    }

    @Override
    public void onDestroy() {
        onKeyPressUp();
        super.onDestroy();
    }
}
