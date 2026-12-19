package com.shahil.harryai;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.Manifest;
import android.speech.RecognizerIntent;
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
    private int red = Color.rgb(255, 48, 55);
    private int muted = Color.rgb(145, 153, 169);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7, 9, 14));
        getWindow().setNavigationBarColor(Color.rgb(7, 9, 14));
        getWindow().getDecorView().setSystemUiVisibility(0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(7, 9, 14));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(18), dp(22), dp(28));
        scroll.addView(page);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text("U", 22, Color.WHITE, true);
        logo.setGravity(Gravity.CENTER);
        GradientDrawable logoBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(255,75,70), Color.rgb(120,10,22)});
        logoBg.setCornerRadius(dp(13)); logo.setBackground(logoBg);
        header.addView(logo, new LinearLayout.LayoutParams(dp(46), dp(46)));
        LinearLayout names = new LinearLayout(this); names.setOrientation(LinearLayout.VERTICAL);
        names.setPadding(dp(12), 0, 0, 0);
        names.addView(text("ULTRON", 19, Color.WHITE, true));
        names.addView(text("PERSONAL INTELLIGENCE SYSTEM", 9, muted, true));
        header.addView(names, new LinearLayout.LayoutParams(0, -2, 1));
        TextView live = text("● ONLINE", 10, Color.rgb(255,85,85), true);
        header.addView(live);
        page.addView(header);

        TextView greeting = text("Good evening, Shahil.", 25, Color.WHITE, true);
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, -2);
        gp.topMargin = dp(30); page.addView(greeting, gp);
        TextView sub = text("Systems are standing by. What is the objective?", 13, muted, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(7); page.addView(sub, sp);

        FrameLayout coreFrame = new FrameLayout(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(250));
        cp.topMargin = dp(8); page.addView(coreFrame, cp);
        CoreView core = new CoreView();
        FrameLayout.LayoutParams coreLp = new FrameLayout.LayoutParams(dp(225), dp(225), Gravity.CENTER);
        coreFrame.addView(core, coreLp);
        TextView coreLabel = text("ULTRON CORE  /  V1.2", 10, muted, true);
        coreLabel.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        clp.bottomMargin = dp(2); coreFrame.addView(coreLabel, clp);

        LinearLayout stateCard = panel();
        stateCard.setOrientation(LinearLayout.VERTICAL);
        stateCard.addView(text("SYSTEM STATUS", 10, muted, true));
        status = text("All primary systems operational", 14, Color.WHITE, true);
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(-1, -2);
        stp.topMargin = dp(8); stateCard.addView(status, stp);
        TextView detail = text("Voice interface ready  •  Local UI active", 11, muted, false);
        LinearLayout.LayoutParams dtp = new LinearLayout.LayoutParams(-1, -2);
        dtp.topMargin = dp(5); stateCard.addView(detail, dtp);
        LinearLayout.LayoutParams cardp = new LinearLayout.LayoutParams(-1, -2);
        cardp.topMargin = dp(14); page.addView(stateCard, cardp);

        TextView ask = text("COMMAND INTERFACE", 10, muted, true);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, -2);
        ap.topMargin = dp(23); page.addView(ask, ap);
        command = new EditText(this);
        command.setSingleLine(true);
        command.setTextColor(Color.WHITE);
        command.setHintTextColor(Color.rgb(105,112,126));
        command.setHint("Enter your command...");
        command.setTextSize(14);
        command.setPadding(dp(15), dp(13), dp(15), dp(13));
        command.setBackground(round(Color.rgb(18,22,31), dp(13), Color.rgb(48,52,63)));
        LinearLayout.LayoutParams inp = new LinearLayout.LayoutParams(-1, dp(52));
        inp.topMargin = dp(10); page.addView(command, inp);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actp = new LinearLayout.LayoutParams(-1, dp(49));
        actp.topMargin = dp(10); page.addView(actions, actp);
        Button send = button("EXECUTE  ↗", true);
        actions.addView(send, new LinearLayout.LayoutParams(0, -1, 1));
        Button mic = button("◉  VOICE", false);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(0, -1, 1);
        mp.leftMargin = dp(9); actions.addView(mic, mp);
        send.setOnClickListener(v -> runCommand());
        mic.setOnClickListener(v -> startVoiceInput());

        TextView replyTitle = text("ULTRON RESPONSE", 10, muted, true);
        LinearLayout.LayoutParams rtp = new LinearLayout.LayoutParams(-1, -2);
        rtp.topMargin = dp(22); page.addView(replyTitle, rtp);
        LinearLayout replyCard = panel();
        response = text("Awaiting your instruction, Shahil.", 13, Color.rgb(224,226,233), false);
        replyCard.addView(response);
        LinearLayout.LayoutParams rcp = new LinearLayout.LayoutParams(-1, -2);
        rcp.topMargin = dp(9); page.addView(replyCard, rcp);

        TextView quick = text("QUICK ACCESS", 10, muted, true);
        LinearLayout.LayoutParams qtp = new LinearLayout.LayoutParams(-1, -2);
        qtp.topMargin = dp(22); page.addView(quick, qtp);
        LinearLayout shortcuts = new LinearLayout(this);
        shortcuts.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams sh = new LinearLayout.LayoutParams(-1, dp(58));
        sh.topMargin = dp(10); page.addView(shortcuts, sh);
        addShortcut(shortcuts, "◷", "TIME");
        addShortcut(shortcuts, "⌂", "HOME");
        addShortcut(shortcuts, "⚙", "SYSTEM");

        TextView footer = text("ULTRON AI  •  BUILT FOR SHAHIL", 9, Color.rgb(83,91,106), true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = dp(25); page.addView(footer, fp);

        setContentView(root);
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 202);
        } else {
            startWakeService();
        }
        core.start();
        greeting.setAlpha(0f); greeting.animate().alpha(1f).setDuration(650).start();
        stateCard.setAlpha(0f); stateCard.setTranslationY(dp(12));
        stateCard.animate().alpha(1f).translationY(0).setStartDelay(180).setDuration(550).start();
    }

    private void startWakeService() {
        Intent service = new Intent(this, WakeWordService.class);
        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(service);
        else startService(service);
        status.setText("Wake-word listener starting • Say Hey Ultron");
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 202 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startWakeService();
        else if (requestCode == 202) status.setText("Microphone permission is required for voice activation");
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra("ultron_wake", false)) {
            response.setText("I'm listening, Shahil. What can I do for you?");
            startVoiceInput();
        }
    }

    private void runCommand() {
        String value = command.getText().toString().trim();
        if (value.isEmpty()) { response.setText("Please enter an objective first."); return; }
        response.setText("Command received: “" + value + "”\n\nThe interface is ready. Connect an AI provider to enable intelligent responses and actions.");
        status.setText("Command received • Awaiting AI engine connection");
        command.setText("");
    }

    private void startVoiceInput() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Ultron");
        try { startActivityForResult(i, VOICE_REQUEST); }
        catch (Exception e) { response.setText("Voice recognition is not available on this device."); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST && resultCode == RESULT_OK && data != null) {
            ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (matches != null && !matches.isEmpty()) {
                command.setText(matches.get(0));
                response.setText("Voice command captured. Press EXECUTE to continue.");
            }
        }
    }

    private void addShortcut(LinearLayout row, String symbol, String label) {
        LinearLayout tile = panel();
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(5), dp(5), dp(5), dp(5));
        tile.addView(text(symbol + "  " + label, 10, Color.rgb(220,222,230), true));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
        p.rightMargin = dp(6); row.addView(tile, p);
    }

    private LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(15), dp(14), dp(15), dp(14));
        box.setBackground(round(Color.rgb(15,19,27), dp(15), Color.rgb(38,43,54)));
        return box;
    }

    private Button button(String label, boolean primary) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(11); b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD); b.setTextColor(Color.WHITE);
        b.setPadding(dp(8), 0, dp(8), 0);
        b.setBackground(round(primary ? Color.rgb(177,27,39) : Color.rgb(24,29,40), dp(12),
                primary ? Color.rgb(255,75,78) : Color.rgb(57,64,78)));
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
        t.setTextColor(color); if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private GradientDrawable round(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); d.setStroke(dp(1), stroke); return d;
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private class CoreView extends View {
        private Paint p = new Paint(3);
        private float rotation = 0f, pulse = 0f;
        private ValueAnimator spin, breathe;
        CoreView() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        void start() {
            spin = ValueAnimator.ofFloat(0, 360); spin.setDuration(12000); spin.setRepeatCount(-1);
            spin.setInterpolator(new LinearInterpolator());
            spin.addUpdateListener(a -> { rotation = (float)a.getAnimatedValue(); invalidate(); }); spin.start();
            breathe = ValueAnimator.ofFloat(0.65f, 1f); breathe.setDuration(1300); breathe.setRepeatMode(ValueAnimator.REVERSE);
            breathe.setRepeatCount(-1); breathe.setInterpolator(new AccelerateDecelerateInterpolator());
            breathe.addUpdateListener(a -> { pulse = (float)a.getAnimatedValue(); invalidate(); }); breathe.start();
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float x=getWidth()/2f, y=getHeight()/2f, r=Math.min(x,y)*0.78f;
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.4f));
            p.setColor(Color.argb(55,255,55,65)); c.drawCircle(x,y,r,p);
            p.setStrokeWidth(dp(2)); p.setColor(Color.argb(160,255,55,65));
            c.save(); c.rotate(rotation,x,y); c.drawArc(x-r+dp(7),y-r+dp(7),x+r-dp(7),y+r-dp(7),25,105,false,p);
            c.drawArc(x-r+dp(7),y-r+dp(7),x+r-dp(7),y+r-dp(7),205,65,false,p); c.restore();
            p.setStrokeWidth(dp(1)); p.setColor(Color.argb(90,255,90,95));
            c.save(); c.rotate(-rotation*0.7f,x,y); c.drawOval(x-r*.76f,y-r*.92f,x+r*.76f,y+r*.92f,p); c.restore();
            p.setStyle(Paint.Style.FILL); p.setColor(Color.argb(22,255,35,45)); c.drawCircle(x,y,r*.58f,p);
            p.setColor(Color.argb((int)(75*pulse),255,35,45)); p.setShadowLayer(dp(24),0,0,Color.rgb(255,30,45));
            c.drawCircle(x,y,r*.37f*pulse,p); p.clearShadowLayer();
            p.setColor(Color.rgb(255,75,80)); c.drawCircle(x,y,r*.19f*pulse,p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.2f)); p.setColor(Color.argb(180,255,125,125));
            c.drawCircle(x,y,r*.48f,p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.WHITE); c.drawCircle(x,y,dp(3),p);
        }
        @Override protected void onDetachedFromWindow() {
            if (spin != null) spin.cancel(); if (breathe != null) breathe.cancel(); super.onDetachedFromWindow();
        }
    }
}
