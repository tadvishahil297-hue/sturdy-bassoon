package com.shahil.harryai;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.service.voice.VoiceInteractionSession;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * Lightweight purple HARRY assistant surface shown by Android's assistant UI.
 * This is the system-invoked assistant shell; command recognition and AI
 * execution will be connected in a later implementation step.
 */
public class HarryVoiceInteractionSession extends VoiceInteractionSession {
    public HarryVoiceInteractionSession(android.content.Context context) {
        super(context);
    }

    @Override
    public View onCreateContentView() {
        FrameLayout root = new FrameLayout(getContext());
        root.setBackgroundColor(Color.rgb(12, 7, 24));

        TextView orb = new TextView(getContext());
        orb.setText("H");
        orb.setTextColor(Color.WHITE);
        orb.setTextSize(48);
        orb.setTypeface(Typeface.DEFAULT_BOLD);
        orb.setGravity(Gravity.CENTER);

        GradientDrawable glow = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(190, 90, 255), Color.rgb(89, 35, 180), Color.rgb(35, 15, 75)}
        );
        glow.setShape(GradientDrawable.OVAL);
        glow.setStroke(3, Color.rgb(220, 170, 255));
        orb.setBackground(glow);

        FrameLayout.LayoutParams orbParams = new FrameLayout.LayoutParams(220, 220, Gravity.CENTER);
        root.addView(orb, orbParams);

        TextView title = new TextView(getContext());
        title.setText("HARRY  •  READY");
        title.setTextColor(Color.rgb(220, 190, 255));
        title.setTextSize(14);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM
        );
        titleParams.bottomMargin = 48;
        root.addView(title, titleParams);
        return root;
    }
}
