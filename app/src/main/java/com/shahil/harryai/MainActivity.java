package com.shahil.harryai;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.Manifest;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.media.MediaRecorder;
import java.io.File;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int VOICE_REQUEST = 101;
    private EditText command;
    private TextView response, status;
    private TextToSpeech speaker;
    private MediaRecorder recorder;
    private boolean recording = false;
    private String recordingPath = null;
    private final int bg = Color.rgb(3, 8, 16);
    private final int panelColor = Color.rgb(7, 17, 29);
    private final int blue = Color.rgb(52, 205, 255);
    private final int cyan = Color.rgb(119, 226, 255);
    private final int gold = Color.rgb(255, 174, 48);
    private final int muted = Color.rgb(139, 169, 190);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(2, 6, 12));
        getWindow().setNavigationBarColor(Color.rgb(2, 6, 12));
        getWindow().getDecorView().setSystemUiVisibility(0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(13), dp(16), dp(22));
        scroll.addView(page);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView emblem = text("A", 31, Color.rgb(255, 72, 54), true);
        emblem.setGravity(Gravity.CENTER);
        header.addView(emblem, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(8), 0, 0, 0);
        brand.addView(text("HARRY AI", 20, Color.WHITE, true));
        brand.addView(text("v3.2  |  PERSONAL ASSISTANT", 9, cyan, true));
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout online = panel();
        online.setPadding(dp(10), dp(8), dp(10), dp(8));
        online.setOrientation(LinearLayout.VERTICAL);
        online.addView(text("● ONLINE", 10, Color.rgb(47, 235, 178), true));
        online.addView(text("◉ AI CORE: READY", 9, cyan, true));
        header.addView(online);
        page.addView(header);

        TextView welcome = text("Good evening, Shahil.", 22, Color.WHITE, true);
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, -2);
        wp.topMargin = dp(19); page.addView(welcome, wp);
        TextView tagline = text("Your personal intelligence system is standing by.", 12, muted, false);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(4); page.addView(tagline, tp);

        FrameLayout coreFrame = new FrameLayout(this);
        LinearLayout.LayoutParams cfp = new LinearLayout.LayoutParams(-1, dp(310));
        cfp.topMargin = dp(5); page.addView(coreFrame, cfp);
        CoreView core = new CoreView();
        coreFrame.addView(core, new FrameLayout.LayoutParams(-1, -1));
        TextView coreCaption = text("HOLOGRAPHIC CORE  •  SYSTEM ACTIVE", 9, cyan, true);
        coreCaption.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams ccp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        ccp.bottomMargin = dp(2); coreFrame.addView(coreCaption, ccp);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, dp(70));
        np.topMargin = dp(10); page.addView(nav, np);
        addNav(nav, "▦", "Apps", () -> openApps());
        addNav(nav, "▣", "Calendar", () -> openCalendar());
        addNav(nav, "☎", "Phone", () -> openDialer());
        addNav(nav, "▤", "Messages", () -> openMessages());
        addNav(nav, "♫", "Music", () -> openMusic());

        LinearLayout voiceCard = panel();
        voiceCard.setOrientation(LinearLayout.VERTICAL);
        voiceCard.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams vcp = new LinearLayout.LayoutParams(-1, -2);
        vcp.topMargin = dp(12); page.addView(voiceCard, vcp);
        voiceCard.addView(text("Hello Shahil…", 20, Color.WHITE, true));
        TextView prompt = text("How can I help you today?", 13, cyan, false);
        LinearLayout.LayoutParams prp = new LinearLayout.LayoutParams(-2, -2);
        prp.topMargin = dp(4); voiceCard.addView(prompt, prp);
        Button listen = button("◉   HARRY  •  VOICE", true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(49));
        lp.topMargin = dp(14); voiceCard.addView(listen, lp);
        listen.setOnClickListener(v -> startVoiceInput());
        status = text("VOICE SYSTEM READY  •  SAY “HARRY”", 10, cyan, true);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(-1, -2);
        stp.topMargin = dp(9); voiceCard.addView(status, stp);

        TextView cmdTitle = text("COMMAND CONSOLE", 10, cyan, true);
        LinearLayout.LayoutParams ctp = new LinearLayout.LayoutParams(-1, -2);
        ctp.topMargin = dp(18); page.addView(cmdTitle, ctp);
        command = new EditText(this);
        command.setSingleLine(true);
        command.setTextColor(Color.WHITE);
        command.setHintTextColor(muted);
        command.setHint("Type a command…");
        command.setTextSize(13);
        command.setPadding(dp(13), dp(10), dp(13), dp(10));
        command.setBackground(round(Color.rgb(6, 18, 30), dp(12), Color.rgb(30, 126, 160)));
        LinearLayout.LayoutParams inp = new LinearLayout.LayoutParams(-1, dp(48));
        inp.topMargin = dp(8); page.addView(command, inp);
        Button execute = button("EXECUTE COMMAND", false);
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, dp(43));
        ep.topMargin = dp(7); page.addView(execute, ep);
        execute.setOnClickListener(v -> runCommand());

        LinearLayout panels = new LinearLayout(this);
        panels.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, -2);
        pp.topMargin = dp(15); page.addView(panels, pp);
        LinearLayout briefing = panel();
        briefing.setOrientation(LinearLayout.VERTICAL);
        briefing.addView(text("TODAY’S BRIEFING", 10, cyan, true));
        addInfo(briefing, "▣", "No upcoming events");
        addInfo(briefing, "☀", "Weather needs connection");
        addInfo(briefing, "⌖", "Vadodara");
        LinearLayout quick = panel();
        quick.setOrientation(LinearLayout.VERTICAL);
        quick.addView(text("QUICK ACTIONS", 10, cyan, true));
        addQuick(quick, "▶", "Open YouTube", () -> openUrl("https://www.youtube.com"));
        addQuick(quick, "♫", "Play Music", () -> openMusic());
        addQuick(quick, "⚙", "Settings", () -> openSettings());
        addQuick(quick, "✦", "Set HARRY as assistant", () -> openAssistantSettings());
        addQuick(quick, "⌂", "Home screen", () -> moveTaskToBack(true));
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, -2, 1);
        half.rightMargin = dp(5); panels.addView(briefing, half);
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0, -2, 1);
        half2.leftMargin = dp(5); panels.addView(quick, half2);

        TextView replyTitle = text("HARRY RESPONSE", 10, cyan, true);
        LinearLayout.LayoutParams rtp = new LinearLayout.LayoutParams(-1, -2);
        rtp.topMargin = dp(16); page.addView(replyTitle, rtp);
        LinearLayout reply = panel();
        response = text("Awaiting your instruction, Shahil.", 12, Color.WHITE, false);
        reply.addView(response);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.topMargin = dp(7); page.addView(reply, rp);

        TextView footer = text("HARRY AI  •  DESIGNED BY SHAHIL", 9, muted, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = dp(20); page.addView(footer, fp);

        setContentView(root);
        speaker = new TextToSpeech(this, result -> { if (result == TextToSpeech.SUCCESS) speaker.setLanguage(Locale.getDefault()); });
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 202);
        } else startWakeService();
        core.start();
        welcome.setAlpha(0f); welcome.animate().alpha(1f).setDuration(650).start();
        voiceCard.setAlpha(0f); voiceCard.setTranslationY(dp(10));
        voiceCard.animate().alpha(1f).translationY(0).setStartDelay(180).setDuration(600).start();
    }

    private void addNav(LinearLayout row, String icon, String label, Runnable action) {
        LinearLayout tile = panel(); tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(2), dp(7), dp(2), dp(7));
        TextView glyph = text(icon, 22, cyan, true); glyph.setGravity(Gravity.CENTER);
        tile.addView(glyph);
        TextView caption = text(label, 9, Color.WHITE, true); caption.setGravity(Gravity.CENTER);
        tile.addView(caption);
        tile.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
        p.rightMargin = dp(4); row.addView(tile, p);
    }
    private void addInfo(LinearLayout box, String icon, String value) {
        TextView t = text(icon + "  " + value, 10, Color.WHITE, false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(10); box.addView(t, p);
    }
    private void addQuick(LinearLayout box, String icon, String value, Runnable action) {
        TextView t = text(icon + "  " + value, 10, Color.WHITE, false);
        t.setPadding(0, dp(8), 0, dp(2)); t.setOnClickListener(v -> action.run()); box.addView(t);
    }

    private void startWakeService() {
        try {
            Intent service = new Intent(this, WakeWordService.class);
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(service);
            else startService(service);
            if (status != null) status.setText("VOICE SERVICE STARTING  •  SAY “HARRY”");
        } catch (Exception e) {
            if (status != null) status.setText("VOICE SERVICE NEEDS PERMISSION");
        }
    }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 202 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startWakeService();
        else if (requestCode == 202 && status != null) status.setText("Microphone permission is required");
    }
    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent); setIntent(intent);
        if (intent != null && intent.getBooleanExtra("ultron_wake", false)) {
            if (response != null) response.setText("I'm listening, Shahil. What can I do for you?");
            startVoiceInput();
        }
    }
    private void openAssistantSettings() {
        try {
            Intent intent = new Intent("android.settings.MANAGE_DEFAULT_APPS_SETTINGS");
            startActivity(intent);
        } catch (Exception e) {
            try {
                startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
            } catch (Exception ignored) {
                if (response != null) response.setText("Open Settings > Apps > Default apps > Digital assistant app.");
            }
        }
    }

    private void runCommand() {
        String value = command.getText().toString().trim();
        if (value.isEmpty()) { response.setText("Please speak or enter a command first."); return; }
        String q = value.toLowerCase(Locale.ROOT).trim();
        String reply;
        if (q.contains("start voice recording") || q.equals("record my voice") || q.equals("start recording")) { startVoiceRecording(); reply = recording ? "Voice recording started. Say Harry, stop recording when finished." : "I could not start the recording. Check microphone permission."; }
        else if (q.contains("stop recording") || q.contains("stop voice recording")) { stopVoiceRecording(); reply = "Voice recording stopped and saved inside ULTRON app storage."; }
        else if (q.contains("open whatsapp")) { launch(Intent.ACTION_MAIN, "com.whatsapp"); reply = "Opening WhatsApp."; }
        else if (q.contains("open youtube")) { openUrl("https://www.youtube.com"); reply = "Opening YouTube."; }
        else if (q.contains("open spotify") || q.contains("play music")) { openMusic(); reply = "Opening your music app."; }
        else if (q.contains("open calendar")) { openCalendar(); reply = "Opening Calendar."; }
        else if (q.contains("open settings")) { openSettings(); reply = "Opening Settings."; }
        else if (q.contains("open phone") || q.equals("call") || q.startsWith("call ")) { openDialer(); reply = "Opening the phone dialer. Please review the number and place the call."; }
        else if (q.contains("open messages")) { openMessages(); reply = "Opening Messages."; }
        else if (q.contains("open clash of clans") || q.contains("play clash of clans")) { launch(Intent.ACTION_MAIN, "com.supercell.clashofclans"); reply = "Opening Clash of Clans."; }
        else if (q.equals("go home") || q.equals("home screen")) { moveTaskToBack(true); reply = "Returning to your home screen."; }
        else { reply = "I heard: " + value + ". Basic phone actions are available. Connect a secure AI provider for general questions and more commands."; }
        response.setText(reply);
        if (status != null) status.setText("COMMAND RECEIVED  •  " + (q.startsWith("open ") ? "APP ACTION" : "READY"));
        speak(reply);
        command.setText("");
    }
    private void startVoiceInput() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Harry");
        try { startActivityForResult(i, VOICE_REQUEST); }
        catch (Exception e) { response.setText("Voice recognition is unavailable on this device."); }
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST && resultCode == RESULT_OK && data != null) {
            ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (matches != null && !matches.isEmpty()) {
                command.setText(matches.get(0));
                runCommand();
            }
        }
    }
    private void startVoiceRecording() {
        if (recording) return;
        try {
            File out = new File(getFilesDir(), "ultron_voice_" + System.currentTimeMillis() + ".m4a");
            if (android.os.Build.VERSION.SDK_INT >= 31) recorder = new MediaRecorder(this);
            else recorder = new MediaRecorder();
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setOutputFile(out.getAbsolutePath());
            recorder.prepare();
            recorder.start();
            recording = true;
            recordingPath = out.getAbsolutePath();
            if (status != null) status.setText("MIC RECORDING ACTIVE  •  SAY “HARRY, STOP RECORDING”");
        } catch (Exception e) {
            recording = false;
            if (recorder != null) { try { recorder.release(); } catch (Exception ignored) {} recorder = null; }
        }
    }
    private void stopVoiceRecording() {
        if (!recording || recorder == null) return;
        try { recorder.stop(); } catch (Exception ignored) {}
        recorder.release(); recorder = null; recording = false;
        if (status != null) status.setText("VOICE RECORDING SAVED IN APP STORAGE");
    }
    private void speak(String message) { if (speaker != null) speaker.speak(message, TextToSpeech.QUEUE_FLUSH, null, "ultron_reply"); }
    @Override protected void onDestroy() { if (recording) stopVoiceRecording(); if (speaker != null) { speaker.stop(); speaker.shutdown(); } super.onDestroy(); }
    private void openApps() { startActivity(new Intent(Intent.ACTION_ALL_APPS)); }
    private void openCalendar() { launch(Intent.ACTION_MAIN, "com.google.android.calendar"); }
    private void openDialer() { startActivity(new Intent(Intent.ACTION_DIAL)); }
    private void openMessages() { launch(Intent.ACTION_MAIN, "com.google.android.apps.messaging"); }
    private void openMusic() {
        try { startActivity(getPackageManager().getLaunchIntentForPackage("com.spotify.music")); }
        catch (Exception e) { openUrl("https://music.youtube.com"); }
    }
    private void launch(String action, String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i != null) startActivity(i); else response.setText("That app is not installed. Please install it first.");
    }
    private void openSettings() { startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS)); }
    private void openUrl(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))); }
        catch (Exception e) { response.setText("Unable to open this destination."); }
    }
    private LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(11), dp(11), dp(11), dp(11));
        GradientDrawable d = round(panelColor, dp(13), Color.rgb(24, 111, 145));
        box.setBackground(d); return box;
    }
    private Button button(String label, boolean primary) {
        Button b = new Button(this); b.setText(label); b.setTextSize(11);
        b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD); b.setTextColor(Color.WHITE);
        b.setPadding(dp(8), 0, dp(8), 0);
        b.setBackground(round(primary ? Color.rgb(8, 67, 94) : Color.rgb(8, 27, 42),
                dp(12), primary ? blue : Color.rgb(32, 130, 165)));
        return b;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
        t.setTextColor(color); if (bold) t.setTypeface(null, Typeface.BOLD); return t;
    }
    private GradientDrawable round(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color);
        d.setCornerRadius(radius); d.setStroke(dp(1), stroke); return d;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private class CoreView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float rotation = 0, pulse = 0.8f;
        private ValueAnimator spin, breathe;
        CoreView() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        void start() {
            spin = ValueAnimator.ofFloat(0, 360); spin.setDuration(18000);
            spin.setRepeatCount(ValueAnimator.INFINITE); spin.setInterpolator(new LinearInterpolator());
            spin.addUpdateListener(a -> { rotation = (float)a.getAnimatedValue(); invalidate(); }); spin.start();
            breathe = ValueAnimator.ofFloat(.72f, 1f); breathe.setDuration(1500);
            breathe.setRepeatMode(ValueAnimator.REVERSE); breathe.setRepeatCount(ValueAnimator.INFINITE);
            breathe.setInterpolator(new AccelerateDecelerateInterpolator());
            breathe.addUpdateListener(a -> { pulse = (float)a.getAnimatedValue(); invalidate(); }); breathe.start();
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float x = getWidth()/2f, y = getHeight()/2f - dp(4);
            float r = Math.min(getWidth()*.34f, getHeight()*.39f);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1));
            p.setColor(Color.argb(50, 45, 190, 255)); c.drawCircle(x,y,r*1.42f,p);
            p.setColor(Color.argb(110, 255, 172, 40)); c.drawCircle(x,y,r,p);
            c.save(); c.rotate(rotation,x,y);
            p.setStrokeWidth(dp(2)); p.setColor(Color.argb(210,255,181,65));
            c.drawOval(x-r*1.55f,y-r*.42f,x+r*1.55f,y+r*.42f,p);
            p.setStrokeWidth(dp(1)); p.setColor(Color.argb(150,255,205,100));
            c.drawOval(x-r*1.32f,y-r*.28f,x+r*1.32f,y+r*.28f,p);
            c.drawArc(x-r*1.18f,y-r*1.18f,x+r*1.18f,y+r*1.18f,25,100,false,p);
            c.drawArc(x-r*1.18f,y-r*1.18f,x+r*1.18f,y+r*1.18f,205,100,false,p);
            c.restore();
            p.setColor(Color.argb(80,255,177,45)); p.setStrokeWidth(dp(1));
            for (int i=-3;i<=3;i++) {
                float yy = y + i*r*.23f;
                float half = (float)Math.sqrt(Math.max(0, r*r- (yy-y)*(yy-y)));
                c.drawOval(x-half, yy-r*.075f, x+half, yy+r*.075f,p);
            }
            c.save(); c.rotate(rotation*.55f,x,y);
            c.drawOval(x-r*.38f,y-r,x+r*.38f,y+r,p);
            c.drawOval(x-r*.68f,y-r,x+r*.68f,y+r,p);
            c.restore();
            p.setStyle(Paint.Style.FILL); p.setColor(Color.argb(35,255,166,40));
            p.setShadowLayer(dp(26),0,0,gold); c.drawCircle(x,y,r*.73f*pulse,p); p.clearShadowLayer();
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2));
            p.setColor(Color.argb(210,255,198,91)); c.drawCircle(x,y,r*.73f,p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(255,196,85));
            p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.create("sans-serif-light",Typeface.NORMAL));
            p.setTextSize(r*.78f); c.drawText("A",x,y+r*.27f,p);
            p.setTextSize(dp(8)); p.setColor(cyan); c.drawText("HARRY CORE",x,y+r*1.68f,p);
        }
        @Override protected void onDetachedFromWindow() {
            if (spin != null) spin.cancel(); if (breathe != null) breathe.cancel();
            super.onDetachedFromWindow();
        }
    }
}