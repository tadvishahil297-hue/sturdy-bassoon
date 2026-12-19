package com.shahil.harryai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int VOICE_REQUEST = 101;
    private TextView response;
    private EditText command;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(8, 12, 22));
        getWindow().setNavigationBarColor(Color.BLACK);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 36, 24, 24);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setBackgroundColor(Color.rgb(8, 12, 22));

        TextView brand = new TextView(this);
        brand.setText("HARRY AI"); brand.setTextColor(Color.WHITE);
        brand.setTextSize(30); brand.setTypeface(null, Typeface.BOLD);
        brand.setGravity(Gravity.CENTER); page.addView(brand);

        TextView version = new TextView(this);
        version.setText("PERSONAL AI ASSISTANT  •  VERSION 1.1");
        version.setTextColor(Color.rgb(125, 170, 220)); version.setTextSize(11);
        version.setGravity(Gravity.CENTER); version.setPadding(0, 8, 0, 36); page.addView(version);

        TextView hello = new TextView(this);
        hello.setText("Hello, Shahil."); hello.setTextColor(Color.WHITE);
        hello.setTextSize(24); hello.setTypeface(null, Typeface.BOLD);
        hello.setGravity(Gravity.CENTER); page.addView(hello);

        response = new TextView(this);
        response.setText("I'm ready. Type a command or tap the microphone.");
        response.setTextColor(Color.LTGRAY); response.setTextSize(15);
        response.setGravity(Gravity.CENTER); response.setPadding(12, 18, 12, 28);
        page.addView(response);

        command = new EditText(this);
        command.setSingleLine(true); command.setHint("Ask HARRY something...");
        command.setHintTextColor(Color.GRAY); command.setTextColor(Color.WHITE);
        command.setPadding(16, 14, 16, 14);
        page.addView(command, new LinearLayout.LayoutParams(-1, -2));

        Button send = new Button(this); send.setText("SEND COMMAND");
        page.addView(send, new LinearLayout.LayoutParams(-1, -2));
        send.setOnClickListener(v -> {
            String text = command.getText().toString().trim();
            if (text.isEmpty()) { Toast.makeText(this, "Type a command first", Toast.LENGTH_SHORT).show(); return; }
            response.setText("Command received: " + text + "\n\nAI connection will be added in the next development phase.");
        });

        Button mic = new Button(this); mic.setText("🎙  VOICE INPUT");
        page.addView(mic, new LinearLayout.LayoutParams(-1, -2));
        mic.setOnClickListener(v -> startVoiceInput());

        TextView footer = new TextView(this);
        footer.setText("ONLINE + OFFLINE AI  •  COMING IN NEXT PHASE");
        footer.setTextColor(Color.rgb(105, 125, 150)); footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER); footer.setPadding(0, 36, 0, 0);
        page.addView(footer);
        setContentView(page);
    }

    private void startVoiceInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to HARRY AI");
        try { startActivityForResult(intent, VOICE_REQUEST); }
        catch (Exception e) { Toast.makeText(this, "Voice input is not available on this phone", Toast.LENGTH_LONG).show(); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST && resultCode == RESULT_OK && data != null) {
            ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (matches != null && !matches.isEmpty()) { command.setText(matches.get(0)); response.setText("Voice command captured. Tap SEND COMMAND."); }
        }
    }
}
