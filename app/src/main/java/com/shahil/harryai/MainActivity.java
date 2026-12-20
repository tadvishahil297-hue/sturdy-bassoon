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
    private final int bg = Color.rgb(5, 3, 13);
    private final int panelColor = Color.rgb(17, 9, 31);
    private final int blue = Color.rgb(157, 82, 255);
    private final int cyan = Color.rgb(205, 164, 255);
    private final int gold = Color.rgb(153, 72, 255);
    private final int muted = Color.rgb(166, 145, 190);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (getSharedPreferences("harry_ui", MODE_PRIVATE).getBoolean("intro_complete", false)) {
            showDashboard();
        } else {
            showEntryScreen();
        }
    }

    private void enterHARRY() {
        getSharedPreferences("harry_ui", MODE_PRIVATE).edit().putBoolean("intro_complete", true).apply();
        showDashboard();
    }

    private void showEntryScreen() {
        getWindow().setStatusBarColor(Color.rgb(7, 3, 17));
        getWindow().setNavigationBarColor(Color.rgb(7, 3, 17));
        getWindow().getDecorView().setSystemUiVisibility(0);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.rgb(13, 5, 31), Color.rgb(8, 4, 20), Color.rgb(24, 7, 39)});
        root.setBackground(bg);
        root.setPadding(dp(26), dp(22), dp(26), dp(24));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text("H", 24, Color.WHITE, true);
        logo.setGravity(Gravity.CENTER);
        GradientDrawable logoBg = round(Color.rgb(65, 24, 103), dp(15), Color.rgb(180, 93, 255));
        logo.setBackground(logoBg);
        top.addView(logo, new LinearLayout.LayoutParams(dp(44), dp(44)));
        LinearLayout name = new LinearLayout(this);
        name.setOrientation(LinearLayout.VERTICAL);
        name.setPadding(dp(10), 0, 0, 0);
        name.addView(text("HARRY", 17, Color.WHITE, true));
        name.addView(text("YOUR PERSONAL AI", 9, Color.rgb(202, 165, 255), true));
        top.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        TextView skip = text("SKIP", 10, Color.rgb(213, 188, 238), true);
        skip.setPadding(dp(12), dp(10), dp(4), dp(10));
        skip.setOnClickListener(v -> enterHARRY());
        top.addView(skip);
        root.addView(top);

        Space spacer = new Space(this);
        root.addView(spacer, new LinearLayout.LayoutParams(1, 0, .55f));
        CoreView orb = new CoreView();
        orb.start();
        root.addView(orb, new LinearLayout.LayoutParams(-1, dp(255)));
        TextView smart = text("✦  SMART VOICE ASSISTANT", 9, Color.rgb(215, 175, 255), true);
        smart.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams smp = new LinearLayout.LayoutParams(-1, -2);
        smp.topMargin = dp(10); root.addView(smart, smp);

        TextView headline = text("Seamless Control,\nPowered by HARRY", 27, Color.WHITE, true);
        headline.setGravity(Gravity.CENTER);
        headline.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(18); root.addView(headline, hp);
        TextView sub = text("Your personal AI companion, ready to simplify\nyour everyday workflow.", 12, Color.rgb(198, 177, 218), false);
        sub.setGravity(Gravity.CENTER);
        sub.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(12); root.addView(sub, sp);

        Space lower = new Space(this);
        root.addView(lower, new LinearLayout.LayoutParams(1, 0, .45f));
        Button create = button("Create account", true);
        create.setTextSize(13);
        create.setBackground(round(Color.rgb(177, 63, 239), dp(28), Color.rgb(218, 142, 255)));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(52));
        root.addView(create, cp);
        create.setOnClickListener(v -> enterHARRY());
        Button login = button("Log in", false);
        login.setTextSize(12);
        login.setBackground(round(Color.rgb(35, 23, 48), dp(28), Color.rgb(100, 72, 125)));
        LinearLayout.LayoutParams lnp = new LinearLayout.LayoutParams(-1, dp(48));
        lnp.topMargin = dp(9); root.addView(login, lnp);
        login.setOnClickListener(v -> showLoginScreen());
        TextView credit = text("DESIGNED BY SHAHIL", 9, Color.rgb(154, 128, 177), true);
        credit.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams crp = new LinearLayout.LayoutParams(-1, -2);
        crp.topMargin = dp(16); root.addView(credit, crp);
        setContentView(root);
        orb.start();
        headline.setAlpha(0f); headline.setTranslationY(dp(12));
        headline.animate().alpha(1f).translationY(0).setStartDelay(180).setDuration(650).start();
        create.setAlpha(0f); create.animate().alpha(1f).setStartDelay(350).setDuration(650).start();
    }


    private void showLoginScreen() {
        getWindow().setStatusBarColor(Color.rgb(8, 3, 18));
        getWindow().setNavigationBarColor(Color.rgb(8, 3, 18));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(25), dp(22), dp(25), dp(24));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.rgb(18, 6, 39), Color.rgb(7, 4, 17), Color.rgb(20, 6, 34)}));

        TextView back = text("‹   BACK", 12, Color.rgb(211, 178, 247), true);
        back.setPadding(0, dp(10), 0, dp(12));
        back.setOnClickListener(v -> showEntryScreen());
        root.addView(back);

        Space topSpace = new Space(this);
        root.addView(topSpace, new LinearLayout.LayoutParams(1, 0, .35f));
        TextView logo = text("H", 34, Color.WHITE, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(round(Color.rgb(73, 27, 112), dp(24), Color.rgb(184, 95, 255)));
        LinearLayout.LayoutParams logoP = new LinearLayout.LayoutParams(dp(76), dp(76));
        logoP.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(logo, logoP);

        TextView title = text("Welcome back", 27, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleP = new LinearLayout.LayoutParams(-1, -2);
        titleP.topMargin = dp(22); root.addView(title, titleP);
        TextView subtitle = text("Log in to continue with HARRY", 13, Color.rgb(190, 169, 211), false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subP = new LinearLayout.LayoutParams(-1, -2);
        subP.topMargin = dp(7); root.addView(subtitle, subP);

        TextView emailLabel = text("EMAIL ADDRESS", 10, Color.rgb(208, 172, 246), true);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2);
        elp.topMargin = dp(35); root.addView(emailLabel, elp);
        EditText email = new EditText(this);
        email.setSingleLine(true);
        email.setInputType( android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        styleAuthField(email, "Enter your email");
        LinearLayout.LayoutParams eip = new LinearLayout.LayoutParams(-1, dp(54));
        eip.topMargin = dp(8); root.addView(email, eip);

        TextView passwordLabel = text("PASSWORD", 10, Color.rgb(208, 172, 246), true);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
        plp.topMargin = dp(18); root.addView(passwordLabel, plp);
        EditText password = new EditText(this);
        password.setSingleLine(true);
        password.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        styleAuthField(password, "Enter your password");
        LinearLayout.LayoutParams pip = new LinearLayout.LayoutParams(-1, dp(54));
        pip.topMargin = dp(8); root.addView(password, pip);

        TextView forgot = text("Forgot password?", 11, Color.rgb(218, 164, 255), true);
        forgot.setGravity(Gravity.RIGHT);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, -2);
        flp.topMargin = dp(12); root.addView(forgot, flp);
        forgot.setOnClickListener(v -> Toast.makeText(this, "Password recovery will be available after account services are connected.", Toast.LENGTH_LONG).show());

        Button signIn = button("Log in", true);
        signIn.setTextSize(14);
        signIn.setBackground(round(Color.rgb(174, 65, 238), dp(28), Color.rgb(220, 145, 255)));
        LinearLayout.LayoutParams sip = new LinearLayout.LayoutParams(-1, dp(53));
        sip.topMargin = dp(24); root.addView(signIn, sip);
        signIn.setOnClickListener(v -> {
            String mail = email.getText().toString().trim();
            String pass = password.getText().toString();
            if (mail.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Login service is not connected yet. No account data was sent.", Toast.LENGTH_LONG).show();
            }
        });

        TextView signup = text("New to HARRY?  Create account", 12, Color.rgb(221, 194, 246), true);
        signup.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sgp = new LinearLayout.LayoutParams(-1, -2);
        sgp.topMargin = dp(22); root.addView(signup, sgp);
        signup.setOnClickListener(v -> Toast.makeText(this, "Account registration will be added with the secure sign-in service.", Toast.LENGTH_LONG).show());

        Space bottomSpace = new Space(this);
        root.addView(bottomSpace, new LinearLayout.LayoutParams(1, 0, .65f));
        TextView credit = text("HARRY AI  •  DESIGNED BY SHAHIL", 9, Color.rgb(145, 119, 170), true);
        credit.setGravity(Gravity.CENTER);
        root.addView(credit);
        setContentView(root);
        title.setAlpha(0f); title.animate().alpha(1f).setDuration(550).start();
        signIn.setAlpha(0f); signIn.animate().alpha(1f).setStartDelay(150).setDuration(550).start();
    }

    private void styleAuthField(EditText field, String hint) {
        field.setTextColor(Color.WHITE);
        field.setHintTextColor(Color.rgb(144, 122, 165));
        field.setHint(hint);
        field.setTextSize(14);
        field.setPadding(dp(15), 0, dp(15), 0);
        field.setBackground(round(Color.rgb(24, 13, 39), dp(15), Color.rgb(112, 66, 153)));
    }

    private void showDashboard() {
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
        TextView emblem = text("H", 31, Color.rgb(210, 171, 255), true);
        emblem.setGravity(Gravity.CENTER);
        header.addView(emblem, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(8), 0, 0, 0);
        brand.addView(text("HARRY", 20, Color.WHITE, true));
        brand.addView(text("VERSION 1.1  |  AI COMPANION", 9, cyan, true));
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout online = panel();
        online.setPadding(dp(10), dp(8), dp(10), dp(8));
        online.setOrientation(LinearLayout.VERTICAL);
        online.addView(text("● ONLINE", 10, Color.rgb(47, 235, 178), true));
        online.addView(text("◉ AI CORE: READY", 9, cyan, true));
        header.addView(online);
        page.addView(header);

        TextView welcome = text("Hello, Shahil.", 22, Color.WHITE, true);
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, -2);
        wp.topMargin = dp(19); page.addView(welcome, wp);
        TextView tagline = text("Your personal AI is ready.", 12, muted, false);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(4); page.addView(tagline, tp);

        FrameLayout coreFrame = new FrameLayout(this);
        LinearLayout.LayoutParams cfp = new LinearLayout.LayoutParams(-1, dp(310));
        cfp.topMargin = dp(5); page.addView(coreFrame, cfp);
        CoreView core = new CoreView();
        coreFrame.addView(core, new FrameLayout.LayoutParams(-1, -1));
        TextView coreCaption = text("HARRY NEURAL CORE  •  ONLINE", 9, cyan, true);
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
        command.setBackground(round(Color.rgb(6, 18, 30), dp(12), Color.rgb(117, 59, 179)));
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
        GradientDrawable d = round(panelColor, dp(13), Color.rgb(95, 48, 145));
        box.setBackground(d); return box;
    }
    private Button button(String label, boolean primary) {
        Button b = new Button(this); b.setText(label); b.setTextSize(11);
        b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD); b.setTextColor(Color.WHITE);
        b.setPadding(dp(8), 0, dp(8), 0);
        b.setBackground(round(primary ? Color.rgb(62, 28, 100) : Color.rgb(28, 15, 47),
                dp(12), primary ? blue : Color.rgb(117, 59, 179)));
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
            p.setColor(Color.argb(110, 153, 72, 255)); c.drawCircle(x,y,r,p);
            c.save(); c.rotate(rotation,x,y);
            p.setStrokeWidth(dp(2)); p.setColor(Color.argb(210,183,112,255));
            c.drawOval(x-r*1.55f,y-r*.42f,x+r*1.55f,y+r*.42f,p);
            p.setStrokeWidth(dp(1)); p.setColor(Color.argb(150,213,174,255));
            c.drawOval(x-r*1.32f,y-r*.28f,x+r*1.32f,y+r*.28f,p);
            c.drawArc(x-r*1.18f,y-r*1.18f,x+r*1.18f,y+r*1.18f,25,100,false,p);
            c.drawArc(x-r*1.18f,y-r*1.18f,x+r*1.18f,y+r*1.18f,205,100,false,p);
            c.restore();
            p.setColor(Color.argb(80,163,91,255)); p.setStrokeWidth(dp(1));
            for (int i=-3;i<=3;i++) {
                float yy = y + i*r*.23f;
                float half = (float)Math.sqrt(Math.max(0, r*r- (yy-y)*(yy-y)));
                c.drawOval(x-half, yy-r*.075f, x+half, yy+r*.075f,p);
            }
            c.save(); c.rotate(rotation*.55f,x,y);
            c.drawOval(x-r*.38f,y-r,x+r*.38f,y+r,p);
            c.drawOval(x-r*.68f,y-r,x+r*.68f,y+r,p);
            c.restore();
            p.setStyle(Paint.Style.FILL); p.setColor(Color.argb(55,145,65,255));
            p.setShadowLayer(dp(26),0,0,gold); c.drawCircle(x,y,r*.73f*pulse,p); p.clearShadowLayer();
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2));
            p.setColor(Color.argb(210,204,157,255)); c.drawCircle(x,y,r*.73f,p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(218,187,255));
            p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.create("sans-serif-light",Typeface.NORMAL));
            p.setTextSize(r*.78f); c.drawText("H",x,y+r*.27f,p);
            p.setTextSize(dp(8)); p.setColor(cyan); c.drawText("HARRY CORE",x,y+r*1.68f,p);
        }
        @Override protected void onDetachedFromWindow() {
            if (spin != null) spin.cancel(); if (breathe != null) breathe.cancel();
            super.onDetachedFromWindow();
        }
    }
}