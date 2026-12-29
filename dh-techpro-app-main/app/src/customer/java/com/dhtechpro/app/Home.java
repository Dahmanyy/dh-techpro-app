package com.dhtechpro.app;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.*;
import android.widget.*;
import android.text.InputType;
import org.json.*;

public class Home extends Base {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (keptToken != null) {
            token = keptToken; keptToken = null; home();
            if ("Settings".equals(keptScreen)) settings(); else if ("Account".equals(keptScreen)) account();
            return;
        }
        if (fromGoogle(getIntent())) return;
        String r = prefs().getString("refresh", null);
        if (r == null) { login(); return; }
        screen("DH TechPro", null); text("Signing in...", 15);
        button("Log in again", this::login);
        run(() -> http("POST", "/auth/v1/token?grant_type=refresh_token", new JSONObject().put("refresh_token", r).toString()), this::signedIn);
    }
    void signedIn(String json) throws JSONException {
        JSONObject o = new JSONObject(json), u = o.getJSONObject("user"), m = u.optJSONObject("user_metadata");
        token = o.getString("access_token");
        prefs().edit().putString("refresh", o.getString("refresh_token")).putString("id", u.getString("id"))
            .putString("phone", m == null ? "" : m.optString("phone"))
            .putString("name", m == null ? "" : m.optString("full_name")).putString("email", u.optString("email")).putString("avatar", m == null ? "" : m.optString("avatar_url")).apply();
        Notify.topic(prefs());
        home();
        route(getIntent());
    }
    void route(Intent i) {
        String open = i.getStringExtra("open"), id = i.getStringExtra("id");
        if (open == null) return;
        i.removeExtra("open");
        if (open.equals("update")) update(true);
        else if (token != null && id != null) run(() -> http("GET", "/rest/v1/service_requests?select=*&id=eq." + Long.parseLong(id), null), r -> {
            JSONArray a = new JSONArray(r); if (a.length() > 0) details(a.getJSONObject(0)); });
    }
    void brand(String title) {
        token = null; announce = true; screen(title, null);
        page.removeViewAt(page.getChildCount() - 1);
        android.widget.ImageView logo = new ImageView(this); logo.setImageResource(R.drawable.mark);
        page.addView(logo, new android.widget.LinearLayout.LayoutParams(-1, dp(130)));
        text("DH TechPro", 30).setGravity(1); text(title, 20).setGravity(1);
    }
    void login() {
        brand("Log in");
        EditText email = input("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText pass = input("Password", InputType.TYPE_TEXT_VARIATION_PASSWORD);
        button("Log in", () -> run(() -> http("POST", "/auth/v1/token?grant_type=password",
            new JSONObject().put("email", email.getText().toString().trim()).put("password", pass.getText().toString()).toString()), this::signedIn));
        android.widget.Button g = button("Continue with Google", this::google);
        android.graphics.drawable.Drawable icon = getDrawable(R.drawable.google); icon.setBounds(0, 0, dp(20), dp(20));
        g.setCompoundDrawables(icon, null, null, null);
        card("New here? Create an account", this::signup);
        card("Forgot password?", this::forgot);
        back = null;
    }
    void signup() {
        brand("Sign up"); back = this::login;
        EditText name = input("Full name", 0), phone = input("Phone number", 0);
        EditText email = input("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText pass = input("Password (6+ characters)", InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText again = input("Confirm password", InputType.TYPE_TEXT_VARIATION_PASSWORD);
        button("Create account", () -> {
            String a = pass.getText().toString();
            if (name.length() == 0 || email.length() == 0 || a.length() < 6) { toast("Fill in your name, email and a password of 6+ characters"); return; }
            if (!a.equals(again.getText().toString())) { toast("Passwords do not match"); return; }
            run(() -> http("POST", "/auth/v1/signup?redirect_to=" + Uri.encode(SITE + "account"), new JSONObject()
                .put("email", email.getText().toString().trim()).put("password", a)
                .put("data", new JSONObject().put("full_name", name.getText().toString()).put("phone", phone.getText().toString())).toString()),
                r -> { toast("Account created. Check your email and spam folder to confirm."); login(); });
        });
    }
    void forgot() {
        brand("Reset password"); back = this::login;
        EditText email = input("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        button("Send reset link", () -> run(() -> http("POST", "/auth/v1/recover?redirect_to=" + Uri.encode(SITE + "reset-password"),
            new JSONObject().put("email", email.getText().toString().trim()).toString()),
            r -> { toast("Check your email and spam folder."); login(); }));
    }
    void home() {
        tabs = new String[]{"Home", "My requests", "Account", "Menu"};
        tabRuns = new Runnable[]{this::home, this::requests, this::account, this::menu};
        screen("Home", null);
        reload = this::home;
        android.widget.TextView count = text("\u2013", 72); count.setTextColor(0xff9d4dff);
        text("requests not delivered yet", 14).setTextColor(0xffa3a3a3);
        run(() -> http("GET", "/rest/v1/service_requests?select=id&status=not.in.(Delivered,Cancelled,%22No%20Show%22)", null),
            r -> { int n = new JSONArray(r).length(); count.setText(String.valueOf(n)); if ("Home".equals(current)) notice(n); });
        String name = prefs().getString("name", "").trim();
        if (name.isEmpty()) name = prefs().getString("email", "").split("@")[0];
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        text(tr(hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening") + ", " + name.split(" ")[0] + " \uD83D\uDC4B", 22);
        text("Welcome back. What can we fix today?", 15).setTextColor(0xffa3a3a3);
        button("+  New support request", this::newRequest);

        text("Latest request", 20);
        android.widget.LinearLayout root = page, latest = add(new LinearLayout(this));
        latest.setOrientation(LinearLayout.VERTICAL);
        run(() -> http("GET", "/rest/v1/service_requests?select=*&order=request_date.desc&limit=1", null), r -> {
            JSONArray a = new JSONArray(r); LinearLayout keep = page; page = latest;
            if (a.length() == 0) text("Nothing yet. Your repairs will show here.", 15);
            else track(a.getJSONObject(0));
            page = keep;
        });
        section("Latest videos");
        latest();
        section("Explore");
        card("Our work\nPhotos and videos of recent builds", this::work);
        card("Services\nRepair, software and optimization", this::services);
        card("Contact us\nCall, email or message us", this::contact);
        card("\uD83D\uDCA1  Tip: back up your files before handing in a device.", () -> {});
        }
    void track(JSONObject o) {
        String status = s(o, "status");
        int step = status.equals("Delivered") ? 6 : status.equals("Ready") ? 5 : status.equals("Testing") ? 4
            : status.equals("In Repair") || status.equals("Waiting Parts") ? 3 : status.equals("In Diagnosis") ? 2 : status.equals("New") ? 1 : 0;
        card(s(o, "ticket_number") + "  \u2022  " + status + "\n" + s(o, "problem_description"), () -> details(o)).setMaxLines(4);
        ProgressBar p = add(new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal));
        p.setMax(600); p.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff8a05ff));
        android.animation.ObjectAnimator.ofInt(p, "progress", step * 100).setDuration(900).start();
    }
    void details(JSONObject o) {
        screen(s(o, "ticket_number"), this::requests);
        reload = () -> run(() -> http("GET", "/rest/v1/service_requests?select=*&id=eq." + o.optLong("id"), null), r -> {
            JSONArray a = new JSONArray(r); if (a.length() > 0) details(a.getJSONObject(0)); });
        section("Status"); text(s(o, "status"), 22);
        TextView who = text("Technician: not assigned yet", 15);
        run(() -> http("POST", "/rest/v1/rpc/my_technician_names", "{}"), r -> {
            JSONArray a = new JSONArray(r);
            for (int i = 0; i < a.length(); i++) if (a.getJSONObject(i).optLong("request_id") == o.optLong("id")) who.setText("Technician: " + a.getJSONObject(i).optString("full_name"));
        });
        section("Problem"); text(s(o, "problem_description"), 16);
        section("Timeline"); text(timeline(o), 15);
        section("Payment");
        text("Price: " + or(s(o, "final_price_tnd"), "not set") + " TND\nPaid: " + or(s(o, "paid_tnd"), "0") + " TND\nMethod: " + or(s(o, "payment_method"), "-"), 15);
        section("Technician notes"); text(or(s(o, "technician_notes"), "No notes yet."), 15);
        section("Details you sent"); text(or(s(o, "customer_notes"), "-"), 14);
    }
    static String or(String a, String b) { return a.isEmpty() ? b : a; }
    void services() {
        screen("Services", this::menu);
        for (int i = 0; i < SERVICES.length; i++) {
            final String[] x = SERVICES[i];
            card(x[0] + "\nTap for full details", () -> service(x));
        }
    }
    void service(String[] x) {
        screen(x[0], this::services);
        for (String row : x[1].split("\n")) {
            if (row.startsWith("#")) { android.widget.TextView t = text(row.substring(1), 21); t.setTypeface(font("head.ttf", 700)); t.setTextColor(0xff9d4dff);
                ((android.widget.LinearLayout.LayoutParams) t.getLayoutParams()).topMargin = dp(28); }
            else if (row.startsWith("-")) text("\u25AA   " + row.substring(1), 15).setPadding(dp(8), 0, 0, 0);
            else text(row, 15).setLineSpacing(dp(5), 1);
        }
        button("Request this service", this::newRequest);
    }
    static final String[][] SERVICES = {{"Hardware diagnostics & repair", "Is your computer making strange noises? Are components failing, or perhaps you're experiencing random reboots? At DH TechPro Support, We offer comprehensive hardware diagnostic and repair services to get your system back in top shape. We specialize in identifying and fixing issues with a wide range of PC components.\n#Our Diagnostic Process:\n-Thorough Inspection: We begin with a meticulous physical inspection and advanced software scans to pinpoint the exact cause of your hardware issues.\n-Component Testing: Each critical component (CPU, GPU, RAM, Motherboard, PSU, Storage Drives) is individually tested for functionality and stability.\n-Thermal Analysis: Overheating can drastically impact performance and component lifespan. We conduct thermal assessments to ensure optimal cooling.\n-Power Supply Unit (PSU) Check: A failing PSU can cause a multitude of problems. We test the PSU's voltage output and overall health.\n#Common Hardware Issues I Fix:\n-Motherboard Malfunctions: Addressing boot failures, peripheral recognition issues, and power delivery problems.\n-Graphics Card (GPU) Problems: Resolving display issues, crashes during gaming/intensive tasks, and driver-related conflicts.\n-RAM (Memory) Errors: Fixing system instability, blue screens of death (BSOD), and application crashes.\n-Storage Drive Failures: Diagnosing hard drive (HDD) and solid-state drive (SSD) issues, including bad sectors and data access problems.\n-Power Supply Unit (PSU) Replacement: Replacing old or faulty power supplies to ensure stable power delivery.\n-Overheating Solutions: Cleaning dust, replacing thermal paste, and upgrading cooling systems for optimal temperature control.\n-Peripheral Connectivity: Troubleshooting issues with USB ports, audio jacks, and other external connections.\nWhether you have a custom-built gaming rig or a standard office desktop, you can trust Us to provide reliable and efficient hardware solutions. Our goal is to maximize your PC's lifespan and performance."}, {"Software troubleshooting", "Facing frustrating error messages, application crashes, or inexplicable system slowdowns that aren't hardware-related? We specialize in resolving a wide array of software troubleshooting issues to ensure your digital tools run seamlessly. From operating system glitches to application conflicts, We've got you covered.\n#Our Software Expertise Includes:\n-Operating System Errors: Diagnosing and fixing issues with Windows (e.g., boot problems, update failures, system crashes like Blue Screens of Death).\n-Driver Conflicts & Updates: Resolving problems caused by outdated or corrupted drivers, ensuring all your hardware communicates correctly with your OS.\n-Application Issues: Troubleshooting software that won't launch, crashes unexpectedly, freezes, or exhibits strange behavior.\n-Software Installation & Configuration: Assisting with proper installation of new software and configuring it for optimal performance and compatibility.\n-Network & Connectivity Problems: Resolving software-related network issues, Wi-Fi connectivity, and internet access problems.\n-User Profile Corruption: Fixing issues where user profiles become damaged, preventing login or proper system function.\n-System Performance Degradation: Identifying background processes or software conflicts that lead to slow computer performance.\nOur approach involves meticulous analysis and precise adjustments to get your software running smoothly again. We aim to minimize downtime and enhance your overall computing experience."}, {"System optimization", "Is your computer performing sluggishly, taking too long to boot up, or struggling with everyday tasks? Our System Optimization service is designed to breathe new life into your PC. I meticulously analyze your system to identify bottlenecks and implement effective strategies to restore its peak performance.\n#Our Optimization Strategies:\n-Bloatware & Unnecessary Program Removal: We'll identify and safely remove pre-installed software and unused applications that consume valuable system resources.\n-Startup Program Management: Optimizing programs that launch with Windows to significantly reduce boot times and improve responsiveness.\n-Driver Updates & Management: Ensuring all your device drivers are current and properly configured for maximum compatibility and performance.\n-Disk Cleanup & Defragmentation: Freeing up disk space and optimizing storage drive performance (for HDDs) to speed up data access.\n-Registry Cleanup & Repair: Safely cleaning and optimizing the Windows registry to improve system stability and speed.\n-Network Settings Optimization: Fine-tuning network configurations for faster and more stable internet connectivity.\n-Security & Privacy Enhancement: Adjusting settings to improve your system's security posture and privacy, preventing unwanted background activity.\n-Resource Management Review: Analyzing CPU, RAM, and disk usage to identify resource-hungry processes and optimize their allocation.\nBeyond just fixing issues, We focus on proactive measures to keep your system fast and reliable. Let us transform your slow computer into a smooth, efficient machine, enhancing your productivity and enjoyment."}};
    void menu() {
        screen("Menu", this::home);
        card("Services", this::services); card("Videos", this::videos); card("Our work", this::work);
        card("Contact us", this::contact); card("Settings", this::settings); card("Report a bug", () -> report("bug")); card("Feedback", () -> report("feedback"));
        card("Share this app", this::share); card("Check for updates", () -> update(true)); card("About the app", this::about);
        card("\u2615  Support us on Ko-fi", () -> { if (KOFI.isEmpty()) toast("Donations are coming soon"); else open(KOFI); });
    }
    void report(String kind) {
        screen(kind.equals("bug") ? "Report a bug" : "Feedback", this::menu);
        EditText what = input("Write your message", InputType.TYPE_TEXT_FLAG_MULTI_LINE); what.setMinLines(5);
        button("Send", () -> {
            if (what.length() < 5) { toast("Please add a few details"); return; }
            run(() -> http("POST", "/rest/v1/bug_reports", new JSONObject().put("user_id", prefs().getString("id", "")).put("kind", kind)
                .put("message", what.getText().toString()).put("device", android.os.Build.MODEL + ", Android " + android.os.Build.VERSION.RELEASE + ", app " + BuildConfig.VERSION_NAME).toString()),
                r -> { toast("Thank you. Message sent."); menu(); });
        });
    }
    void about() {
        screen("About", this::menu);
        text("DH TechPro helps you request computer repairs, follow their progress and reach our team.", 16);
        section("Developer"); text("Developed by Abderrahmen Benali", 16);
        section("Version"); text(BuildConfig.VERSION_NAME, 15);
        section("Tip"); text("Press and hold a request to copy its ticket number.", 15);
        button("Visit our website", () -> open(SITE));
    }
    void videos() {
        screen("Videos", this::menu); latest(); reload = this::videos;
        button("Open our YouTube channel", () -> open("https://www.youtube.com/@dahmany-1"));
    }
    void latest() {
        android.widget.LinearLayout box = add(new LinearLayout(this)); box.setOrientation(LinearLayout.VERTICAL);
        new Thread(() -> {
            java.util.List<String[]> list = new java.util.ArrayList<>();
            try {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"videoId\":\"([\\w-]{11})\"").matcher(get("https://www.youtube.com/@dahmany-1/videos"));
                java.util.LinkedHashSet<String> ids = new java.util.LinkedHashSet<>();
                while (ids.size() < 3 && m.find()) ids.add(m.group(1));
                for (String id : ids) {
                    String title = "Watch video";
                    try { title = new JSONObject(get("https://www.youtube.com/oembed?format=json&url=https://www.youtube.com/watch?v=" + id)).getString("title"); } catch (Exception e) { }
                    list.add(new String[]{id, title});
                }
            } catch (Exception e) { }
            runOnUiThread(() -> {
                LinearLayout keep = page; page = box;
                if (list.isEmpty()) card("Videos couldn't load here. Tap to open our YouTube channel.", () -> open("https://www.youtube.com/@dahmany-1"));
                for (String[] x : list) {
                    String link = "https://www.youtube.com/watch?v=" + x[0];
                    ImageView v = add(new ImageView(this)); v.setAdjustViewBounds(true); v.setMinimumHeight(dp(180));
                    v.setOnClickListener(y -> open(link));
                    new Thread(() -> {
                        try (java.io.InputStream in = new java.net.URL("https://i.ytimg.com/vi/" + x[0] + "/mqdefault.jpg").openStream()) {
                            Bitmap bm = BitmapFactory.decodeStream(in); runOnUiThread(() -> v.setImageBitmap(bm));
                        } catch (Exception e) { }
                    }).start();
                    card("\u25B6  " + x[1], () -> open(link));
                }
                page = keep;
            });
        }).start();
    }
    static String get(String url) throws Exception {
        java.net.URLConnection c = new java.net.URL(url).openConnection();
        c.setRequestProperty("Cookie", "SOCS=CAI");
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/126 Safari/537.36");
        c.setRequestProperty("Accept-Language", "en"); c.setConnectTimeout(15000); c.setReadTimeout(15000);
        try (java.util.Scanner sc = new java.util.Scanner(c.getInputStream(), "UTF-8")) { return sc.useDelimiter("\\A").next(); }
    }
    java.io.File photo() { return new java.io.File(getFilesDir(), "photo_" + prefs().getString("id", "")); }
    void account() {
        screen("Account", this::home);
        ImageView v = new ImageView(this); v.setScaleType(ImageView.ScaleType.CENTER_CROP);
        v.setBackground(box(panel(), line())); v.setImageResource(R.drawable.mark);
        v.setOutlineProvider(new android.view.ViewOutlineProvider() {
            public void getOutline(android.view.View x, Outline o) { o.setOval(0, 0, x.getWidth(), x.getHeight()); } });
        v.setClipToOutline(true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(120), dp(120)); p.gravity = 1; p.topMargin = dp(16); page.addView(v, p);
        String url = prefs().getString("avatar", "");
        if (photo().exists()) v.setImageBitmap(BitmapFactory.decodeFile(photo().getPath()));
        else if (!url.isEmpty()) new Thread(() -> {
            try (java.io.InputStream in = new java.net.URL(url).openStream()) {
                Bitmap bm = BitmapFactory.decodeStream(in); runOnUiThread(() -> v.setImageBitmap(bm));
            } catch (Exception e) { }
        }).start();
        card("Change profile picture", () -> startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 7));
        section("Profile"); text(prefs().getString("email", ""), 15);
        EditText name = input("Full name", 0); name.setText(prefs().getString("name", ""));
        EditText phone = input("Phone", 0); phone.setText(prefs().getString("phone", ""));
        button("Save profile", () -> run(() -> http("PUT", "/auth/v1/user", new JSONObject().put("data",
            new JSONObject().put("full_name", name.getText().toString()).put("phone", phone.getText().toString())).toString()), r -> {
                prefs().edit().putString("name", name.getText().toString()).putString("phone", phone.getText().toString()).apply(); toast("Saved"); }));
                section("Password");
        EditText pass = input("New password (8+ characters)", InputType.TYPE_TEXT_VARIATION_PASSWORD);
        button("Change password", () -> {
            if (pass.length() < 8) { toast("Use at least 8 characters"); return; }
            run(() -> http("PUT", "/auth/v1/user", new JSONObject().put("password", pass.getText().toString()).toString()), r -> { pass.setText(""); toast("Password changed"); });
        });
        button("Log out", () -> { Notify.leave(); prefs().edit().clear().apply(); login(); });
    }
    @Override protected void onActivityResult(int code, int result, Intent data) {
        if (code != 7 || result != RESULT_OK || data == null) return;
        try (java.io.InputStream in = getContentResolver().openInputStream(data.getData())) {
            BitmapFactory.Options o = new BitmapFactory.Options(); o.inSampleSize = 4;
            Bitmap bm = BitmapFactory.decodeStream(in, null, o);
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(photo())) { bm.compress(Bitmap.CompressFormat.JPEG, 90, out); }
            account();
        } catch (Exception e) { toast("Could not use that picture"); }
    }
    void settings() {
        screen("Settings", this::menu);
        String[] langNames = {"English", "Fran\u00e7ais", "\u0627\u0644\u0639\u0631\u0628\u064a\u0629"};
        card("Language: " + langNames[lang()], () -> chooseLang(langNames));
        card(light() ? "Theme: Bright\nTap to switch to dark" : "Theme: Dark\nTap to switch to bright", this::toggleTheme);
            }
    static final String KOFI = "https://ko-fi.com/dahmany";
    Spinner pick(String label, String... items) {
        text(label, 13); Spinner sp = new Spinner(this, Spinner.MODE_DIALOG);
        sp.setAdapter(adapter(items));
        sp.setBackground(box(0x66100818, 0xff5b2a8a)); sp.setMinimumHeight(dp(48)); return add(sp);
    }
    // a field that autofill and keyboard suggestions cannot fill with personal details
    EditText plain(String hint) {
        EditText e = new EditText(this) {
            @Override public int getAutofillType() { return android.view.View.AUTOFILL_TYPE_NONE; }
        };
        e.setHint(tr(hint)); e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        e.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        if (android.os.Build.VERSION.SDK_INT >= 26) e.setImportantForAutofill(android.view.View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        e.setTextColor(fg()); e.setHintTextColor(android.graphics.Color.GRAY);
        e.setBackground(box(panel(), line())); e.setPadding(dp(14), dp(14), dp(14), dp(14)); return add(e);
    }
    void newRequest() {
        screen("Request support", this::home);
        Spinner type = pick("Device type *", "Select device type", "Desktop", "Laptop", "All-in-One", "Phone", "Tablet", "Server", "Other");
        EditText brand = plain("Brand"), model = plain("Model"), os = plain("OS version");
        EditText problem = input("Describe the problem *", InputType.TYPE_TEXT_FLAG_MULTI_LINE); problem.setMinLines(4);
        EditText name = input("Full name *", 0); name.setText(prefs().getString("name", ""));
        EditText phone = input("Phone number *", 0); phone.setInputType(InputType.TYPE_CLASS_PHONE); 
        EditText email = input("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS); email.setText(prefs().getString("email", ""));
        EditText address = input("Address", 0);
        button("Send request", () -> {
            if (type.getSelectedItemPosition() == 0 || name.length() == 0 || phone.length() == 0 || problem.length() == 0) { toast("Fill in the fields marked *"); return; }
            String notes = "--- Device ---\nDevice: " + type.getSelectedItem() + "\nBrand: " + (brand.getText().toString().trim().isEmpty() ? "Unknown" : brand.getText().toString().trim()) + "\nModel: " + model.getText() + "\nOS: " + os.getText() + "\n--- Contact ---\nName: " + name.getText()
                + "\nPhone: " + phone.getText() + "\nEmail: " + email.getText() + "\nAddress: " + address.getText();
            run(() -> http("POST", "/rest/v1/service_requests", new JSONObject()
                .put("client_id", prefs().getString("id", "")).put("client_phone", phone.getText().toString())
                .put("problem_description", problem.getText().toString()).put("priority", "Normal").put("customer_notes", notes).toString()),
                r -> { toast("Request sent. Check your email and spam folder."); requests(); });
        });
    }
    static final String[][] WORK = {
        {"https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798291981/1745687428645_1.jpg", "https://res.cloudinary.com/zjtekscx/video/upload/f_auto,q_auto,c_limit,w_720/v1798292508/VID_20250426_154245_2-compressed.mp4", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292040/IMG_20250426_154141_638_786639918_1.jpg"},
        {"https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292009/IMG_20250704_185335_965_786796531_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798291989/IMG_20250704_185405_392_786796555_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798291983/IMG_20250704_185239_826_786796527_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798291993/IMG_20250704_185244_877_786796528_1.jpg"},
        {"https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292041/IMG_20250804_113406_160_786856297_1.jpg", "https://res.cloudinary.com/zjtekscx/video/upload/f_auto,q_auto,c_limit,w_720/v1798292528/VID_20250820_184916_1-compressed.mp4"},
        {"https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292057/IMG_20260406_152421_963_-1382091419_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292027/IMG_20260406_152409_776_-1382091421_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292020/IMG_20260406_150728_227_-1382091478_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292758/IMG_20260406_143751_140_-1382091482.jpg"}};
    void work() {
        screen("Our work", this::home);
        for (int i = 0; i < WORK.length; i++) {
            text("Client " + (char) ('A' + i) + " build", 20);
            for (String url : WORK[i]) {
                if (url.endsWith(".mp4")) { button("\u25B6  Watch video", () -> open(url)); continue; }
                ImageView v = add(new ImageView(this)); v.setAdjustViewBounds(true); v.setMinimumHeight(dp(180));
                v.setBackground(box(0x33000000, 0xff5b2a8a));
                new Thread(() -> {
                    try (java.io.InputStream in = new java.net.URL(url).openStream()) {
                        Bitmap bm = BitmapFactory.decodeStream(in);
                        runOnUiThread(() -> { v.setImageBitmap(bm); v.setAlpha(0f); v.animate().alpha(1).setDuration(400).start(); });
                    } catch (Exception e) { }
                }).start();
                v.setOnClickListener(x -> {
                    android.app.Dialog d = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
                    ImageView big = new ImageView(this); big.setImageDrawable(v.getDrawable());
                    big.setOnClickListener(y -> d.dismiss()); d.setContentView(big); d.show();
                });
            }
        }
    }
    void open(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { toast("No app can open this"); }
    }
    void contact() {
        screen("Contact DH TechPro", this::home);
        text("We're here to help with all your tech needs.", 15);
        String[][] links = {{"Call +216 22 350 703", "tel:+21622350703"}, {"Email dhtechpro1@gmail.com", "mailto:dhtechpro1@gmail.com"},
            {"Discord", "https://discord.gg/NNvm72FrKy"}, {"Instagram", "https://www.instagram.com/dh_techpro/"},
            {"Reddit", "https://www.reddit.com/user/TechByDH_Fix/"}, {"X", "https://x.com/TechByDH_Fix"}};
        for (String[] l : links) card(l[0], () -> open(l[1]));
    }
    void google() {
        prefs().edit().putBoolean("oauth", true).apply();
        open(API + "/auth/v1/authorize?provider=google&redirect_to=dhtechpro%3A%2F%2Flogin");
    }
    boolean fromGoogle(Intent i) {
        Uri u = i.getData();
        if (u == null || !"dhtechpro".equals(u.getScheme()) || u.getFragment() == null || !prefs().getBoolean("oauth", false)) return false;
        prefs().edit().remove("oauth").apply();
        String r = Uri.parse("x://x?" + u.getEncodedFragment()).getQueryParameter("refresh_token");
        if (r == null) return false;
        screen("DH TechPro", this::login); text("Signing in...", 15);
        run(() -> http("POST", "/auth/v1/token?grant_type=refresh_token", new JSONObject().put("refresh_token", r).toString()), this::signedIn);
        return true;
    }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); if (!fromGoogle(i)) route(i); }
    void requests() {
        screen("My requests", this::home);
        reload = this::requests;
        button("+  New request", this::newRequest);
        run(() -> http("GET", "/rest/v1/service_requests?select=*&order=request_date.desc", null), r -> {
            JSONArray a = new JSONArray(r);
            if (a.length() == 0) text("No requests yet.", 15);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                track(o);

            }
        });
    }
}
