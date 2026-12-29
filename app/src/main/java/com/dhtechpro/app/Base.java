package com.dhtechpro.app;
import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.*;
import android.graphics.drawable.*;
import android.animation.*;
import android.content.res.ColorStateList;
import android.text.InputType;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.net.*;

public class Base extends Activity {
    static final String API = "https://enmzowojwvxqaqhqcbkl.supabase.co", KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVubXpvd29qd3Z4cWFxaHFjYmtsIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzAzMTcwODUsImV4cCI6MjA4NTg5MzA4NX0._mufqy2L6Heti74oE6xxmPF3hbBeYBDXMYMLZwVWtlA", SITE = "https://dahmanytechpro.kesug.com/";
    interface Job { String run() throws Exception; }
    interface Done { void ok(String s) throws Exception; }
    LinearLayout page; Runnable back; String token; ValueAnimator glow; long born;

    SharedPreferences prefs() { return getSharedPreferences("s", MODE_PRIVATE); }

    Runnable menu; java.util.Map<String, String[]> words;
    int lang() { return getSharedPreferences("ui", MODE_PRIVATE).getInt("lang", 0); }
    void nextLang(int count) { getSharedPreferences("ui", MODE_PRIVATE).edit().putInt("lang", (lang() + 1) % count).apply(); restart(); }
    String tr(String s) {
        if (lang() == 0 || s == null) return s;
        if (words == null) {
            words = new java.util.HashMap<>();
            try (java.util.Scanner in = new java.util.Scanner(getAssets().open("lang.txt"), "UTF-8")) {
                while (in.hasNextLine()) { String[] w = in.nextLine().split("\\|"); if (w.length == 3) words.put(w[0].toLowerCase(), w); }
            } catch (Exception e) { }
        }
        StringBuilder out = new StringBuilder();
        for (String row : s.split("\n", -1)) {
            String[] parts = row.split("  \u2022  ");
            for (int i = 0; i < parts.length; i++) {
                String p = parts[i]; String[] w = words.get(p.toLowerCase()); int c = p.indexOf(": ");
                if (w != null) p = w[lang()];
                else if (c > 0 && words.containsKey(p.substring(0, c).toLowerCase())) p = words.get(p.substring(0, c).toLowerCase())[lang()] + p.substring(c);
                out.append(i > 0 ? "  \u2022  " : "").append(p);
            }
            out.append('\n');
        }
        return out.substring(0, out.length() - 1);
    }
    static String keptToken, keptScreen;
    void restart() { keptToken = token; keptScreen = current; recreate(); }
    // popups drawn with the app's own colors, in dark and bright
    void popup(String title, String[] options, Runnable[] actions) {
        android.app.Dialog d = new android.app.Dialog(this);
        d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(22), dp(20), dp(22), dp(22));
        box.setBackground(box(panel() | 0xff000000, 0xff8a05ff));
        box.setLayoutDirection(lang() == 2 ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        TextView t = new TextView(this); t.setText(tr(title)); t.setTextColor(fg()); t.setTextSize(20); t.setTypeface(font("head.ttf", 700)); box.addView(t);
        for (int i = 0; i < options.length; i++) {
            final int n = i; Button b = new Button(this); b.setText(tr(options[i])); b.setAllCaps(false); b.setStateListAnimator(null);
            b.setTextColor(fg()); b.setTypeface(font("mono.ttf", 500)); b.setBackground(box(panel() | 0xff000000, line()));
            b.setOnClickListener(v -> { d.dismiss(); actions[n].run(); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(10); box.addView(b, p);
        }
        d.setContentView(box, new ViewGroup.LayoutParams(dp(300), -2));
        d.getWindow().setBackgroundDrawable(new ColorDrawable(0)); d.show();
    }
    void chooseLang(String... names) {
        Runnable[] actions = new Runnable[names.length];
        for (int i = 0; i < names.length; i++) { final int n = i; actions[i] = () -> {
            getSharedPreferences("ui", MODE_PRIVATE).edit().putInt("lang", n).apply(); restart(); }; }
        popup("Language", names, actions);
    }
    ArrayAdapter<String> adapter(String[] items) {
        return new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, items) {
            @Override public View getView(int i, View v, ViewGroup p) { TextView t = (TextView) super.getView(i, v, p); t.setText(tr(getItem(i))); return t; }
            @Override public View getDropDownView(int i, View v, ViewGroup p) { TextView t = (TextView) super.getDropDownView(i, v, p); t.setText(tr(getItem(i))); return t; }
        };
    }
    void share() {
        startActivity(android.content.Intent.createChooser(new android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
            .putExtra(android.content.Intent.EXTRA_TEXT, "https://github.com/" + BuildConfig.REPO + "/releases"), tr("Share this app")));
    }
    static boolean checked;
    void update(boolean asked) {
        new Thread(() -> {
            try {
                String raw = Notify.get("https://api.github.com/repos/" + BuildConfig.REPO + "/releases?per_page=20");
                org.json.JSONArray all = new org.json.JSONArray(raw);
                for (int i = 0; i < all.length(); i++) {
                    org.json.JSONObject r = all.getJSONObject(i); String tag = r.getString("tag_name"), start = BuildConfig.TAG_PREFIX;
                    if (!tag.startsWith(start)) continue;
                    String[] v = tag.substring(start.length()).split("\\.");
                    if (Integer.parseInt(v[0]) * 10000 + Integer.parseInt(v[1]) * 100 + Integer.parseInt(v[2]) <= BuildConfig.VERSION_CODE) break;
                    org.json.JSONArray files = r.getJSONArray("assets");
                    for (int k = 0; k < files.length(); k++) {
                        String url = files.getJSONObject(k).getString("browser_download_url");
                        if (url.endsWith(".apk")) { runOnUiThread(() -> popup("Update available", new String[]{"Update", "Later"}, new Runnable[]{() -> download(url), () -> {}})); return; }
                    }
                }
                if (asked) runOnUiThread(() -> toast("You have the latest version"));
            } catch (Exception e) { if (asked) runOnUiThread(() -> toast("Could not check for updates")); }
        }).start();
    }
    void download(String url) {
        android.app.DownloadManager dm = (android.app.DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        long id = dm.enqueue(new android.app.DownloadManager.Request(android.net.Uri.parse(url)).setMimeType("application/vnd.android.package-archive")
            .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(this, null, "update-" + System.currentTimeMillis() + ".apk"));
        toast("Downloading the update...");
        android.content.BroadcastReceiver done = new android.content.BroadcastReceiver() {
            @Override public void onReceive(android.content.Context c, android.content.Intent i) {
                if (i.getLongExtra(android.app.DownloadManager.EXTRA_DOWNLOAD_ID, -1) != id) return;
                unregisterReceiver(this);
                android.net.Uri file = dm.getUriForDownloadedFile(id);
                if (file == null) { toast("Download failed"); return; }
                startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW).setDataAndType(file, "application/vnd.android.package-archive")
                    .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION));
            }
        };
        android.content.IntentFilter f = new android.content.IntentFilter(android.app.DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (android.os.Build.VERSION.SDK_INT >= 33) registerReceiver(done, f, RECEIVER_EXPORTED); else registerReceiver(done, f);
    }
    static String friendly(Exception e) {
        String m = String.valueOf(e.getMessage());
        if (e instanceof java.io.IOException) return "No internet connection. Please try again.";
        try { org.json.JSONObject j = new org.json.JSONObject(m.substring(m.indexOf('{')));
            return j.optString("msg", j.optString("error_description", j.optString("message", "Something went wrong"))); }
        catch (Exception x) { return m; }
    }
    boolean refresh() {
      synchronized (Notify.class) {
        String r = prefs().getString("refresh", null);
        if (r == null) return false;
        try {
            token = null;
            org.json.JSONObject o = new org.json.JSONObject(http("POST", "/auth/v1/token?grant_type=refresh_token", new org.json.JSONObject().put("refresh_token", r).toString()));
            token = o.getString("access_token"); prefs().edit().putString("refresh", o.getString("refresh_token")).apply(); return true;
        } catch (Exception e) { return false; }
      }
    }
    String http(String method, String path, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API + path).openConnection();
        c.setRequestMethod(method); c.setConnectTimeout(15000); c.setReadTimeout(15000);
        c.setRequestProperty("apikey", KEY);
        c.setRequestProperty("Authorization", "Bearer " + (token == null || (path.startsWith("/auth") && !path.startsWith("/auth/v1/user")) ? KEY : token));
        c.setRequestProperty("Content-Type", "application/json");
        if (body != null) { c.setDoOutput(true); c.getOutputStream().write(body.getBytes("UTF-8")); }
        int code = c.getResponseCode();
        InputStream in = code < 400 ? c.getInputStream() : c.getErrorStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] b = new byte[4096]; int n;
        while (in != null && (n = in.read(b)) > 0) out.write(b, 0, n);
        if (code == 401 && !path.startsWith("/auth/v1/token") && refresh()) return http(method, path, body);
        if (code >= 400) throw new Exception("Request failed (" + code + "): " + out.toString("UTF-8"));
        return out.toString("UTF-8");
    }
    void run(Job job, Done done) {
        final ProgressBar current = bar; busy++;
        if (current != null) current.setVisibility(View.VISIBLE);
        new Thread(() -> {
            runOnUiThreadDelayedHide(current);
            try { String s = job.run(); runOnUiThread(() -> { try { done.ok(s); } catch (Exception e) { toast(friendly(e)); } }); }
            catch (Exception e) { runOnUiThread(() -> toast(friendly(e))); }
        }).start();
    }
    void runOnUiThreadDelayedHide(ProgressBar p) {
        if (p != null) p.postDelayed(() -> { if (--busy <= 0) p.setVisibility(View.INVISIBLE); }, 900);
    }
    void toast(String s) { Toast.makeText(this, tr(s), Toast.LENGTH_LONG).show(); }

    boolean light() { return getSharedPreferences("ui", MODE_PRIVATE).getBoolean("light", false); }
    int fg() { return light() ? 0xff14101c : 0xffffffff; }
    int panel() { return light() ? 0xffffffff : 0xf2211b2e; }
    int line() { return light() ? 0xffddd6ee : 0xff453862; }
    void toggleTheme() { getSharedPreferences("ui", MODE_PRIVATE).edit().putBoolean("light", !light()).apply(); restart(); }
    @Override protected void onCreate(android.os.Bundle b) {
        setTheme(light() ? android.R.style.Theme_Material_Light_NoActionBar : android.R.style.Theme_Material_NoActionBar);
        super.onCreate(b);
        if (b == null) announce = true;
        Notify.setup(this);
        getWindow().getDecorView().setLayoutDirection(lang() == 2 ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        if (!checked) { checked = true; update(false); }
    }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    String[] tabs; Runnable[] tabRuns; ProgressBar bar; int busy; static boolean splashed;

    Typeface font(String file, int weight) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 26)
                return new Typeface.Builder(getAssets(), file).setFontVariationSettings("'wght' " + weight).build();
            return Typeface.createFromAsset(getAssets(), file);
        } catch (Exception e) { return Typeface.DEFAULT; }
    }
    class Grid extends Drawable {
        float glow = .6f; final Paint p = new Paint();
        public void draw(Canvas c) {
            int w = getBounds().width(), h = getBounds().height();
            c.drawColor(light() ? 0xfff7f6fb : 0xff16121f);
            p.setShader(new RadialGradient(w * .85f, h * .08f, w, Color.argb((int) (110 * glow), 138, 5, 255), 0, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, p);
            p.setShader(new RadialGradient(0, h * .75f, w * 1.2f, light() ? 0x228a05ff : Color.argb((int) (70 * glow), 214, 196, 255), 0, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, p); p.setShader(null); p.setColor(light() ? 0x164b0090 : 0x24d9ccff);
            for (int x = 0; x < w; x += dp(48)) c.drawLine(x, 0, x, h, p);
            for (int y = 0; y < h; y += dp(48)) c.drawLine(0, y, w, y, p);
        }
        public void setAlpha(int a) {}
        public void setColorFilter(ColorFilter f) {}
        public int getOpacity() { return PixelFormat.OPAQUE; }
    }
    ScrollView scroller; String current; int pending;
    Runnable reload; TextView heading; FrameLayout frame; static boolean announce = true; long splashUntil;

    // swipe down at the top of a screen to reload it
    class PullScroll extends ScrollView {
        float x0, y0; boolean armed, pulling; ProgressBar spin;
        PullScroll() { super(Base.this); }
        @Override public boolean dispatchTouchEvent(MotionEvent e) {
            float dy = e.getRawY() - y0;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    x0 = e.getRawX(); y0 = e.getRawY(); pulling = false; armed = reload != null && getScrollY() == 0;
                    boolean used = super.dispatchTouchEvent(e); return used || armed;
                case MotionEvent.ACTION_MOVE:
                    if (armed && !pulling && dy > dp(16) && dy > 2 * Math.abs(e.getRawX() - x0)) {
                        pulling = true;
                        MotionEvent stop = MotionEvent.obtain(e); stop.setAction(MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(stop); stop.recycle();
                        spin = new ProgressBar(Base.this); spin.setIndeterminateTintList(ColorStateList.valueOf(0xff8a05ff));
                        frame.addView(spin, new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.TOP | Gravity.CENTER_HORIZONTAL));
                    }
                    if (pulling) { float p = Math.max(0, Math.min(dy / 2, dp(80))); spin.setTranslationY(p); spin.setAlpha(p / dp(60)); return true; }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (pulling) {
                        pulling = false; final View s = spin;
                        boolean go = e.getActionMasked() == MotionEvent.ACTION_UP && dy > dp(120);
                        s.postDelayed(() -> frame.removeView(s), go ? 700 : 0);
                        if (go && reload != null) { performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); announce = true; reload.run(); }
                        return true;
                    }
            }
            return super.dispatchTouchEvent(e);
        }
    }

    // small card that slides in beside the screen title, stays 5 seconds
    void notice(int count) {
        if (!announce) return;
        announce = false;
        if (count < 1) return;
        final FrameLayout host = frame; final View title = heading;
        host.postDelayed(() -> {
            if (frame != host || isFinishing()) return;
            LinearLayout card = new LinearLayout(this); card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), 0, 0, 0); card.setElevation(dp(8)); card.setBackground(box(panel() | 0xff000000, 0xff8a05ff));
            TextView t = new TextView(this); t.setText(count + " " + tr(count == 1 ? "request not delivered" : "requests not delivered"));
            t.setTextColor(fg()); t.setTextSize(12); t.setTypeface(font("mono.ttf", 500)); t.setMaxWidth(dp(170)); card.addView(t);
            TextView x = new TextView(this); x.setText("\u2715"); x.setTextColor(0xff9d4dff); x.setTextSize(16); x.setGravity(Gravity.CENTER);
            x.setContentDescription("Close"); card.addView(x, new LinearLayout.LayoutParams(dp(40), dp(44)));
            int[] a = new int[2], b = new int[2]; title.getLocationInWindow(a); host.getLocationInWindow(b);
            FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
            p.topMargin = Math.max(0, a[1] - b[1] - host.getPaddingTop() + (title.getHeight() - dp(44)) / 2);
            p.setMarginEnd(dp(12)); host.addView(card, p);
            float away = lang() == 2 ? -dp(300) : dp(300);
            card.setTranslationX(away); card.animate().translationX(0).setDuration(350).start();
            Runnable close = () -> card.animate().translationX(away).setDuration(300).withEndAction(() -> host.removeView(card)).start();
            x.setOnClickListener(v -> close.run());
            card.postDelayed(close, 5000);
        }, Math.max(550, splashUntil - System.currentTimeMillis()));
    }
    final java.util.Map<String, Integer> places = new java.util.HashMap<>();
    void screen(String title, Runnable onBack) {
        if (scroller != null && pending == 0) places.put(current, scroller.getScrollY());
        current = title;
        boolean list = java.util.Arrays.asList("Home", "Requests", "My requests", "Menu", "Services").contains(title);
        pending = list && places.containsKey(title) ? places.get(title) : 0;
        back = onBack; busy = 0; reload = null;
        getWindow().setStatusBarColor(light() ? 0xfff7f6fb : Color.BLACK); getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().getDecorView().setSystemUiVisibility(light() ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0);
        FrameLayout root = new FrameLayout(this); frame = root;
        final View[] dock = {null};
        root.setOnApplyWindowInsetsListener((v, in) -> {
            int low = in.getSystemWindowInsetBottom();
            v.setPadding(in.getSystemWindowInsetLeft(), in.getSystemWindowInsetTop(), in.getSystemWindowInsetRight(), dock[0] == null ? low : 0);
            if (dock[0] != null) dock[0].setPadding(0, 0, 0, low);
            return in.consumeSystemWindowInsets();
        });
        Grid bg = new Grid(); root.setBackground(bg);
        if (glow != null) glow.cancel();
        glow = ValueAnimator.ofFloat(.4f, 1f); glow.setDuration(3500);
        glow.setRepeatMode(ValueAnimator.REVERSE); glow.setRepeatCount(-1);
        glow.addUpdateListener(a -> { bg.glow = (float) a.getAnimatedValue(); bg.invalidateSelf(); });
        glow.start(); born = System.currentTimeMillis();
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); root.addView(col);
        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setIndeterminate(true); bar.setIndeterminateTintList(ColorStateList.valueOf(0xff8a05ff)); bar.setVisibility(View.INVISIBLE);
        col.addView(bar, new LinearLayout.LayoutParams(-1, dp(4)));
        ScrollView sc = new PullScroll(); col.addView(sc, new LinearLayout.LayoutParams(-1, 0, 1));
        page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(14), dp(18), dp(32)); sc.addView(page);
        scroller = sc;
        sc.setOnTouchListener((x, e) -> { pending = 0; return false; });
        page.addOnLayoutChangeListener((x, a1, a2, a3, a4, a5, a6, a7, a8) -> {
            if (pending > 0 && x.getHeight() - sc.getHeight() >= pending) {
                final int y = pending; pending = 0; sc.post(() -> sc.scrollTo(0, y));
            }
        });
        if (token != null && tabs != null) {
            LinearLayout nav = new LinearLayout(this); nav.setBackgroundColor(panel()); nav.setElevation(dp(12));
            for (int i = 0; i < tabs.length; i++) {
                final int n = i; TextView t = new TextView(this);
                t.setText(tr(tabs[i])); t.setGravity(Gravity.CENTER); t.setTypeface(font("mono.ttf", 500)); t.setTextSize(12);
                int tint = title.startsWith(tabs[i]) ? 0xffc58cff : 0xff888888; t.setTextColor(tint);
                int[] icons = {R.drawable.i_home, R.drawable.i_list, R.drawable.i_user, R.drawable.i_menu};
                android.graphics.drawable.Drawable ic = getDrawable(icons[i % 4]).mutate(); ic.setTint(tint);
                t.setCompoundDrawablesWithIntrinsicBounds(null, ic, null, null); t.setPadding(0, dp(8), 0, 0);
                t.setOnClickListener(v -> { v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); tabRuns[n].run(); });
                nav.addView(t, new LinearLayout.LayoutParams(0, dp(64), 1));
            }
            col.addView(nav); dock[0] = nav; getWindow().setNavigationBarColor(panel() | 0xff000000);
        }
        ImageView logo = new ImageView(this); logo.setImageResource(R.drawable.mark);
        LinearLayout head = new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(logo, new LinearLayout.LayoutParams(dp(38), dp(36)));
        TextView brand = new TextView(this); brand.setText("  DH TechPro"); brand.setTextColor(fg()); brand.setTextSize(17);
        brand.setTypeface(font("head.ttf", 700)); head.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        boolean out = BuildConfig.FLAVOR.equals("technician") ? !prefs().contains("uuid") : token == null;
        if (out) {
            ImageView globe = new ImageView(this); globe.setImageResource(R.drawable.i_globe); globe.setColorFilter(0xff9d4dff);
            globe.setPadding(dp(10), dp(10), dp(10), dp(10));
            globe.setBackground(box(panel(), line())); globe.setContentDescription("Language");
            globe.setOnClickListener(v -> { if (BuildConfig.FLAVOR.equals("technician")) chooseLang("English", "Fran\u00e7ais");
                else chooseLang("English", "Fran\u00e7ais", "\u0627\u0644\u0639\u0631\u0628\u064a\u0629"); });
            LinearLayout.LayoutParams g = new LinearLayout.LayoutParams(dp(42), dp(42)); g.setMarginEnd(dp(8)); head.addView(globe, g);
        }
        if (menu != null && !out) {
            TextView more = new TextView(this); more.setText(title.equals("Menu") ? "\u2715" : "\u2630"); more.setTextSize(22); more.setTextColor(fg()); more.setPadding(dp(12), 0, dp(14), 0);
            more.setOnClickListener(v -> { if (title.equals("Menu") && back != null) back.run(); else menu.run(); }); head.addView(more);
        }
        TextView mode = new TextView(this); mode.setText(light() ? "\u263E" : "\u2600"); mode.setTextSize(20); mode.setTextColor(fg());
        mode.setGravity(Gravity.CENTER); mode.setBackground(box(panel(), line())); mode.setContentDescription("Change theme");
        mode.setOnClickListener(v -> toggleTheme()); head.addView(mode, new LinearLayout.LayoutParams(dp(42), dp(42)));
        page.addView(head);
        heading = text(title.equals("Home") ? "DH TechPro" : title, 28);
        if (!splashed) {
            splashed = true; splashUntil = System.currentTimeMillis() + 1300;
            FrameLayout cover = new FrameLayout(this); cover.setBackgroundColor(Color.BLACK); cover.setClickable(true);
            ImageView big = new ImageView(this); big.setImageResource(R.drawable.mark);
            cover.addView(big, new FrameLayout.LayoutParams(dp(120), dp(120), Gravity.CENTER)); root.addView(cover);
            big.setScaleX(.6f); big.setScaleY(.6f); big.animate().scaleX(1).scaleY(1).setDuration(600).start();
            cover.animate().alpha(0).setStartDelay(900).setDuration(350).withEndAction(() -> root.removeView(cover)).start();
        }
        setContentView(root);
    }
    <T extends View> T add(T v) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(10); page.addView(v, p);
        if (System.currentTimeMillis() - born < 500) {
            v.setAlpha(0); v.setTranslationY(dp(28));
            v.animate().alpha(1).translationY(0).setStartDelay(Math.min(page.getChildCount(), 10) * 55).setDuration(350).start();
        }
        return v;
    }
    TextView text(String s, int size) {
        TextView t = new TextView(this); t.setText(tr(s)); t.setTextSize(size); t.setTextColor(fg());
        if (size >= 20) t.setTypeface(font("head.ttf", 700)); return add(t);
    }
    EditText input(String hint, int type) {
        EditText e = new EditText(this); e.setHint(tr(hint)); e.setInputType(InputType.TYPE_CLASS_TEXT | type);
        e.setTextColor(fg()); e.setHintTextColor(Color.GRAY);
        e.setBackground(box(panel(), line())); e.setPadding(dp(14), dp(14), dp(14), dp(14)); return add(e);
    }
    Button button(String s, Runnable r) {
        Button b = new Button(this); b.setText(tr(s)); b.setTextColor(light() ? 0xffffffff : 0xff000000); b.setTypeface(font("mono.ttf", 500)); b.setStateListAnimator(null);
        b.setAllCaps(false); b.setTextSize(16); b.setBackground(box(light() ? 0xff14101c : 0xffffffff, 0)); b.setPadding(dp(14), dp(14), dp(14), dp(14));
        press(b); b.setOnClickListener(v -> { v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); r.run(); }); return add(b);
    }
    TextView card(String s, Runnable r) {
        TextView t = text(s, 15); t.setLineSpacing(dp(4), 1); press(t);
        LayerDrawable edge = new LayerDrawable(new android.graphics.drawable.Drawable[]{new ColorDrawable(0xff8a05ff), box(panel() | 0xff000000, line())});
        edge.setLayerInset(1, dp(4), 0, 0, 0); t.setBackground(edge);
        t.setPadding(dp(18), dp(16), dp(14), dp(16)); t.setOnClickListener(v -> r.run());
        if (s.startsWith("SR-")) t.setOnLongClickListener(v -> {
            ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText("ticket", s.split(" ")[0]));
            toast("Ticket number copied"); return true; });
        ((LinearLayout.LayoutParams) t.getLayoutParams()).topMargin = dp(16); return t;
    }
    void section(String title) {
        TextView t = text(title.toUpperCase(), 12); t.setTextColor(0xff8a05ff); t.setLetterSpacing(.18f);
        t.setTypeface(font("mono.ttf", 600)); ((LinearLayout.LayoutParams) t.getLayoutParams()).topMargin = dp(26);
    }
    static String date(String iso) {
        if (iso.length() < 16) return "";
        try {
            java.text.SimpleDateFormat in = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm", java.util.Locale.US);
            in.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            return new java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.US).format(in.parse(iso.substring(0, 16)));
        } catch (Exception e) { return iso; }
    }
    static String timeline(org.json.JSONObject o) {
        String out = "";
        String[][] d = {{"Requested", "request_date"}, {"Completed", "completed_at"}, {"Delivered", "delivered_at"}, {"Blocked", "blocked_at"}, {"Cancelled", "cancelled_at"}};
        for (String[] x : d) if (!date(s(o, x[1])).isEmpty()) out += (out.isEmpty() ? "" : "\n") + x[0] + ": " + date(s(o, x[1]));
        return out;
    }
    android.graphics.drawable.Drawable box(int fill, int line) {
        GradientDrawable g = new GradientDrawable(); g.setColor(fill);
        if (line != 0) g.setStroke(dp(1), line);
        return new RippleDrawable(ColorStateList.valueOf(0x55c58cff), g, null);
    }
    void press(View v) {
        v.setOnTouchListener((x, e) -> {
            float to = e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE ? .97f : 1f;
            x.animate().scaleX(to).scaleY(to).setStartDelay(0).setDuration(90).start(); return false;
        });
    }
    void web(String path, Runnable onBack) {
        back = onBack;
        WebView w = new WebView(this); w.setFitsSystemWindows(true);
        w.getSettings().setJavaScriptEnabled(true); w.getSettings().setDomStorageEnabled(true);
        w.setWebViewClient(new WebViewClient());
        setContentView(w); w.loadUrl(SITE + path);
    }
    static String s(org.json.JSONObject o, String k) { return o.isNull(k) ? "" : o.optString(k); }

    @Override public void onBackPressed() { if (back != null) back.run(); else super.onBackPressed(); }
}
