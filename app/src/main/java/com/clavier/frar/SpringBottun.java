package com.clavier.frar;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.MotionEvent;
import androidx.appcompat.widget.AppCompatButton;

public class SpringButton extends AppCompatButton {

    private SpringKeyboardService service;

    public SpringButton(Context context) {
        super(context);
        init();
    }

    public SpringButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SpringButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setGravity(Gravity.CENTER);
    }

    public void setKeyboardService(SpringKeyboardService service) {
        this.service = service;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (service != null) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                service.onKeyPressDown(this, getText() != null ? getText().toString() : "");
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                service.onKeyPressUp();
            }
        }
        return super.onTouchEvent(event);
    }
}
