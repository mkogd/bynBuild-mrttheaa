package com.example.tasbih;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.content.Context;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(17,18,20);
    private final int PANEL = Color.rgb(29,31,35);
    private final int GOLD = Color.rgb(214,181,109);
    private final int MUTED = Color.rgb(157,158,163);
    private SharedPreferences prefs;
    private TextView countView, goalView, dhikrView, progressView, tapButton;
    private Spinner dhikrSpinner, goalSpinner;
    private Switch vibrationSwitch;
    private int count = 0, goal = 33, selected = 0;
    private boolean vibration = true;
    private String customDhikr = "";
    private final String[] adhkar = {"سبحان الله", "الحمد لله", "الله أكبر", "أستغفر الله", "لا إله إلا الله", "ذكر مخصص"};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        prefs = getSharedPreferences("tasbih_settings", MODE_PRIVATE);
        count = prefs.getInt("count", 0);
        goal = prefs.getInt("goal", 33);
        selected = prefs.getInt("selected", 0);
        vibration = prefs.getBoolean("vibration", true);
        customDhikr = prefs.getString("custom", "");
        build();
    }

    private GradientDrawable bg(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if (strokeWidth > 0) d.setStroke(dp(strokeWidth), strokeColor);
        return d;
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = column();
        page.setPadding(dp(22), dp(18), dp(22), dp(20));
        page.setBackgroundColor(BG);
        scroll.addView(page);
        setContentView(scroll);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView menu = label("☰", 22, MUTED, false);
        TextView title = label("تطبيق تسبيح إسلامي", 20, Color.WHITE, true);
        TextView more = label("⋮", 24, MUTED, true);
        top.addView(menu, new LinearLayout.LayoutParams(dp(42), dp(48)));
        top.addView(title, new LinearLayout.LayoutParams(0, dp(48), 1));
        top.addView(more, new LinearLayout.LayoutParams(dp(42), dp(48)));
        page.addView(top);

        TextView intro = label("اذكر الله واطمئن قلبك", 14, MUTED, false);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, dp(34));
        ip.bottomMargin = dp(18); page.addView(intro, ip);

        LinearLayout dhikrCard = column();
        dhikrCard.setGravity(Gravity.CENTER);
        dhikrCard.setPadding(dp(16), dp(12), dp(16), dp(12));
        dhikrCard.setBackground(bg(PANEL, 18, 0, 0));
        TextView dhikrCaption = label("الذِّكر الحالي", 12, MUTED, false);
        dhikrCard.addView(dhikrCaption, new LinearLayout.LayoutParams(-1, dp(24)));
        dhikrView = label(currentDhikr(), 23, GOLD, true);
        dhikrCard.addView(dhikrView, new LinearLayout.LayoutParams(-1, dp(48)));
        LinearLayout.LayoutParams dcp = new LinearLayout.LayoutParams(-1, -2);
        dcp.bottomMargin = dp(18); page.addView(dhikrCard, dcp);

        TextView counterCaption = label("عدد التسبيحات", 14, MUTED, false);
        page.addView(counterCaption, new LinearLayout.LayoutParams(-1, dp(28)));

        LinearLayout counter = column();
        counter.setGravity(Gravity.CENTER);
        counter.setPadding(dp(12), dp(20), dp(12), dp(18));
        counter.setBackground(bg(Color.rgb(23,25,29), 24, Color.rgb(70,64,51), 1));
        countView = label(String.valueOf(count), 62, Color.WHITE, true);
        countView.setContentDescription("عدد التسبيحات " + count);
        counter.addView(countView, new LinearLayout.LayoutParams(-1, dp(90)));
        goalView = label("الهدف: " + goal, 13, MUTED, false);
        counter.addView(goalView, new LinearLayout.LayoutParams(-1, dp(28)));
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(goal); progress.setProgress(Math.min(count, goal));
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(GOLD));
        progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(55,57,62)));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, dp(5));
        pp.setMargins(dp(22), dp(12), dp(22), dp(5)); counter.addView(progress, pp);
        progressView = label(progressText(), 12, MUTED, false);
        counter.addView(progressView, new LinearLayout.LayoutParams(-1, dp(24)));
        LinearLayout.LayoutParams cpar = new LinearLayout.LayoutParams(-1, -2);
        cpar.bottomMargin = dp(20); page.addView(counter, cpar);

        tapButton = label("اضغط للتسبيح", 20, Color.rgb(25,25,25), true);
        tapButton.setBackground(bg(GOLD, 22, 0, 0));
        tapButton.setElevation(dp(3));
        LinearLayout.LayoutParams tbp = new LinearLayout.LayoutParams(-1, dp(72));
        tbp.bottomMargin = dp(12); page.addView(tapButton, tbp);
        tapButton.setOnClickListener(v -> increment(v));

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        Button reset = button("إعادة العداد", PANEL, Color.WHITE);
        Button custom = button("ذكر مخصص", PANEL, Color.WHITE);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, dp(48), 1);
        bp.setMargins(0, 0, dp(6), 0); actions.addView(reset, bp);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0, dp(48), 1);
        bp2.setMargins(dp(6), 0, 0, 0); actions.addView(custom, bp2);
        page.addView(actions);
        reset.setOnClickListener(v -> confirmReset());
        custom.setOnClickListener(v -> customDialog());

        TextView settingsTitle = label("الإعدادات", 16, Color.WHITE, true);
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(-1, dp(48));
        stp.topMargin = dp(12); page.addView(settingsTitle, stp);

        LinearLayout selectors = new LinearLayout(this);
        selectors.setGravity(Gravity.CENTER_VERTICAL);
        selectors.addView(makeSelector("اختيار الذكر", adhkar, true), new LinearLayout.LayoutParams(0, dp(58), 1));
        selectors.addView(makeSelector("الهدف", new String[]{"33","99","100","1000"}, false), new LinearLayout.LayoutParams(0, dp(58), 1));
        page.addView(selectors);

        LinearLayout vibRow = new LinearLayout(this);
        vibRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView vibText = label("اهتزاز عند العد", 14, Color.WHITE, false);
        vibText.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        vibRow.addView(vibText, new LinearLayout.LayoutParams(0, dp(52), 1));
        vibrationSwitch = new Switch(this);
        vibrationSwitch.setChecked(vibration);
        vibrationSwitch.setOnCheckedChangeListener((b, checked) -> { vibration=checked; save(); });
        vibRow.addView(vibrationSwitch);
        page.addView(vibRow);
        refresh();
    }

    private View makeSelector(String caption, String[] values, boolean isDhikr) {
        LinearLayout wrap = column();
        wrap.setPadding(dp(7), 0, dp(7), 0);
        TextView cap = label(caption, 11, MUTED, false);
        wrap.addView(cap, new LinearLayout.LayoutParams(-1, dp(22)));
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, values);
        sp.setAdapter(adapter);
        if (isDhikr) {
            dhikrSpinner = sp;
            sp.setSelection(Math.max(0, Math.min(selected, values.length-1)));
            sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(android.widget.AdapterView<?> p) {}
                public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                    selected=pos; save(); refresh();
                }
            });
        } else {
            goalSpinner = sp;
            int pos = 0;
            for (int i=0;i<values.length;i++) if (Integer.parseInt(values[i]) == goal) pos=i;
            sp.setSelection(pos);
            sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(android.widget.AdapterView<?> p) {}
                public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                    goal=Integer.parseInt(values[pos]); save(); refresh();
                }
            });
        }
        wrap.addView(sp, new LinearLayout.LayoutParams(-1, dp(36)));
        return wrap;
    }

    private Button button(String text, int color, int textColor) {
        Button b = new Button(this);
        b.setText(text); b.setTextSize(13); b.setAllCaps(false);
        b.setTextColor(textColor); b.setBackground(bg(color, 15, 0, 0));
        return b;
    }

    private void increment(View v) {
        count++;
        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        if (vibration) {
            try {
                Vibrator vib = (Vibrator)getSystemService(Context.VIBRATOR_SERVICE);
                if (vib != null && vib.hasVibrator()) {
                    if (android.os.Build.VERSION.SDK_INT >= 26)
                        vib.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE));
                    else vib.vibrate(18);
                }
            } catch (Exception ignored) {}
        }
        save(); refresh();
        if (count == goal) new AlertDialog.Builder(this)
            .setTitle("أحسنت!")
            .setMessage("أكملت هدفك لهذا الذكر. تقبّل الله منك.")
            .setPositiveButton("متابعة", null).show();
    }

    private void confirmReset() {
        new AlertDialog.Builder(this).setTitle("إعادة العداد")
            .setMessage("هل تريد تصفير عدد التسبيحات؟")
            .setNegativeButton("إلغاء", null)
            .setPositiveButton("تصفير", (d,w) -> { count=0; save(); refresh(); }).show();
    }

    private void customDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true); input.setText(customDhikr);
        input.setHint("اكتب الذكر الذي تريده");
        new AlertDialog.Builder(this).setTitle("إضافة ذكر مخصص")
            .setView(input).setNegativeButton("إلغاء", null)
            .setPositiveButton("حفظ", (d,w) -> {
                String value=input.getText().toString().trim();
                if (!value.isEmpty()) {
                    customDhikr=value; selected=5; save();
                    if (dhikrSpinner != null) dhikrSpinner.setSelection(5);
                    refresh();
                }
            }).show();
    }

    private String currentDhikr() {
        if (selected == 5) return customDhikr.isEmpty() ? "ذكر مخصص" : customDhikr;
        return adhkar[Math.max(0, Math.min(selected, 4))];
    }

    private String progressText() {
        return String.format(Locale.getDefault(), "%d%% من الهدف", Math.min(100, (int)(count * 100.0 / goal)));
    }

    private void refresh() {
        if (countView == null) return;
        countView.setText(String.valueOf(count));
        goalView.setText("الهدف: " + goal);
        dhikrView.setText(currentDhikr());
        progressView.setText(progressText());
        // Progress bar is represented by the percentage text; count and goal are always retained.
    }

    private void save() {
        if (prefs != null) prefs.edit().putInt("count", count).putInt("goal", goal)
            .putInt("selected", selected).putBoolean("vibration", vibration)
            .putString("custom", customDhikr).apply();
    }

    private int dp(int x) { return (int)(x * getResources().getDisplayMetrics().density + 0.5f); }
}
