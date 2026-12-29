package com.dhtechpro.app;
import android.os.*;
import android.text.*;
import android.widget.*;
import org.json.*;

public class Home extends Base {
    TextView stats; JSONArray all = new JSONArray(); LinearLayout list; String term = ""; String filter = "All"; int sort = 0; boolean onList;
    final Handler timer = new Handler(Looper.getMainLooper());
    final Runnable tick = new Runnable() { public void run() { if (onList) load(); timer.postDelayed(this, 15000); } };

    @Override protected void onCreate(Bundle b) { super.onCreate(b); menu = this::more; if (prefs().contains("uuid")) showList(); else login(); if ("Menu".equals(keptScreen)) more(); keptScreen = null; route(getIntent()); }
    @Override protected void onResume() { super.onResume(); timer.post(tick); }
    @Override protected void onPause() { super.onPause(); timer.removeCallbacks(tick); }

    JSONObject me() throws JSONException {
        return new JSONObject().put("tech_email", prefs().getString("email", "")).put("tech_uuid", prefs().getString("uuid", ""));
    }
    @Override protected void onNewIntent(android.content.Intent i) { super.onNewIntent(i); setIntent(i); route(i); }
    void route(android.content.Intent i) {
        String open = i.getStringExtra("open"), id = i.getStringExtra("id");
        if (open == null) return;
        i.removeExtra("open");
        if (open.equals("update")) { update(true); return; }
        if (!prefs().contains("uuid")) return;
        if (open.equals("bug") || open.equals("feedback")) reports(open);
        else if (id != null) run(() -> http("POST", "/rest/v1/rpc/get_technician_service_requests", me().toString()), r -> {
            JSONArray a = new JSONArray(r);
            for (int k = 0; k < a.length(); k++) if (String.valueOf(a.getJSONObject(k).optLong("id")).equals(id)) { detail(a.getJSONObject(k)); return; }
        });
    }
    void login() {
        onList = false; screen("Technician login", null);
        EditText email = input("Email", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText uuid = input("Technician UUID", InputType.TYPE_TEXT_VARIATION_PASSWORD);
        button("Log in", () -> {
            String e = email.getText().toString().trim(), u = uuid.getText().toString().trim();
            run(() -> http("POST", "/rest/v1/rpc/technician_authenticate", new JSONObject().put("tech_email", e).put("tech_uuid", u).toString()), r -> {
                if (!r.startsWith("{")) { toast("Wrong email or UUID"); return; }
                prefs().edit().putString("email", e).putString("uuid", u).putString("name", new JSONObject(r).optString("full_name")).apply(); Notify.topic(prefs()); announce = true; showList();
            });
        });
    }
    void showList() {
        onList = true; screen("Requests", null);
        text(tr("Welcome") + ", " + prefs().getString("name", "technician") + " \uD83D\uDC4B", 20);
        stats = text("", 14); stats.setTextColor(0xffc58cff);
        EditText search = input("Search ticket, email or phone", 0); search.setText(term);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { term = s.toString().toLowerCase().trim(); draw(); }
            public void afterTextChanged(Editable e) {}
        });
        button("Feedback / Bug reports", this::bugs);
        button("Log out", () -> { Notify.leave(); prefs().edit().clear().apply(); all = new JSONArray(); login(); });
        section("Filter");
        HorizontalScrollView hs = add(new HorizontalScrollView(this)); hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this); hs.addView(chips);
        for (String f : new String[]{"All", "Mine", "New", "In progress", "Ready", "Delivered", "Blocked", "Cancelled"}) {
            TextView c = new TextView(this); c.setText(f); c.setPadding(dp(14), dp(10), dp(14), dp(10));
            c.setTextColor(f.equals(filter) ? 0xffffffff : fg()); c.setBackground(box(f.equals(filter) ? 0xff8a05ff : panel(), line()));
            c.setOnClickListener(v -> { filter = f; showList(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.rightMargin = dp(8); chips.addView(c, lp);
        }
        String[] sorts = {"Sort: Newest first", "Sort: Oldest first", "Sort: Priority"};
        Spinner sp = add(new Spinner(this)); sp.setAdapter(adapter(sorts)); sp.setSelection(sort);
        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> a, android.view.View v, int i, long id) { if (i != sort) { sort = i; draw(); } }
            public void onNothingSelected(AdapterView<?> a) {}
        });
        list = add(new LinearLayout(this)); list.setOrientation(LinearLayout.VERTICAL);
        draw(); load();
        reload = this::load;
    }
    void load() {
        run(() -> http("POST", "/rest/v1/rpc/get_technician_service_requests", me().toString()), r -> {
            JSONArray fresh = new JSONArray(r);
            if (fresh.length() > all.length() && all.length() > 0) toast("New request received");
            all = fresh; if (onList) { draw(); notice(undelivered()); }
        });
    }
    int undelivered() {
        int n = 0;
        for (int i = 0; i < all.length(); i++) {
            String st = s(all.optJSONObject(i), "status");
            if (!st.equals("Delivered") && !st.equals("Cancelled") && !st.equals("No Show")) n++;
        }
        return n;
    }
    void flag(JSONObject o, TextView card) {
        card.setMaxLines(10);
        String p = s(o, "priority"), txt = card.getText().toString();
        int at = txt.indexOf("* Priority");
        if (at < 0) return;
        android.graphics.drawable.Drawable d = getDrawable(R.drawable.i_flag).mutate();
        d.setTint(p.equals("Urgent") ? 0xffff3b30 : p.equals("High") ? 0xffff9500 : p.equals("Low") ? 0xff8e8e93 : 0xff9d4dff);
        d.setBounds(0, 0, dp(18), dp(18));
        android.text.SpannableString x = new android.text.SpannableString(txt);
        x.setSpan(new android.text.style.ImageSpan(d), at, at + 1, 33); card.setText(x);
    }
    int rank(JSONObject o) { return java.util.Arrays.asList("Low", "Normal", "High", "Urgent").indexOf(s(o, "priority")); }
    boolean matches(JSONObject o) {
        String st = s(o, "status"), ts = s(o, "technician_status");
        switch (filter) {
            case "All": return true;
            case "Mine": return s(o, "assigned_technician_name").equals(prefs().getString("name", ""));
            case "Blocked": return ts.equals("Blocked");
            case "In progress": return st.equals("In Diagnosis") || st.equals("Waiting Parts") || st.equals("In Repair") || st.equals("Testing");
            default: return st.equals(filter);
        }
    }
    void draw() {
        int open = 0, urgent = 0, ready = 0;
        for (int i = 0; i < all.length(); i++) {
            JSONObject o = all.optJSONObject(i); String st = s(o, "status");
            if (st.equals("Delivered") || st.equals("Cancelled") || st.equals("No Show")) continue;
            open++; if (st.equals("Ready")) ready++; if (s(o, "priority").equals("Urgent")) urgent++;
        }
        stats.setText(open + " " + tr("open") + "   \u2022   " + urgent + " " + tr("urgent") + "   \u2022   " + ready + " " + tr("ready"));
        list.removeAllViews();
        LinearLayout root = page; page = list;
        java.util.List<JSONObject> rows = new java.util.ArrayList<>();
        for (int i = 0; i < all.length(); i++) if (matches(all.optJSONObject(i))) rows.add(all.optJSONObject(i));
        if (sort == 1) java.util.Collections.reverse(rows);
        if (sort == 2) java.util.Collections.sort(rows, (x, y) -> rank(y) - rank(x));
        if (rows.isEmpty()) text("No requests match.", 15);
        for (JSONObject o : rows) {
            if (!(s(o, "ticket_number") + " " + s(o, "client_email") + " " + s(o, "client_phone")).toLowerCase().contains(term)) continue;
            flag(o, card(s(o, "ticket_number") + "  •  " + s(o, "status") + "\n" + "*" + " Priority: " + s(o, "priority") + "\n" + s(o, "client_name") + "  " + s(o, "client_phone") + "\n" + s(o, "problem_description") + "\n" + timeline(o), () -> detail(o)));

        }
        page = root;
    }
    Spinner pick(String label, String[] items, String current) {
        text(label, 13);
        Spinner sp = new Spinner(this, Spinner.MODE_DIALOG);
        ArrayAdapter<String> a = adapter(items);
        sp.setAdapter(a); sp.setSelection(Math.max(0, a.getPosition(current))); return add(sp);
    }
    void detail(JSONObject o) {
        onList = false; screen(s(o, "ticket_number"), this::showList);
        text(s(o, "client_name") + "\n" + s(o, "client_email") + "\n" + s(o, "client_phone"), 15);
        section("Problem"); text(s(o, "problem_description"), 17);
        section("Device and contact"); text(s(o, "customer_notes").isEmpty() ? "Not provided" : s(o, "customer_notes").replace("--- Device ---\n", "").replace("--- Contact ---\n", "\n"), 15);
        section("Dates"); text(timeline(o), 14);
        section("Update");
        String tech = s(o, "assigned_technician_name");
        text("Assigned: " + (tech.isEmpty() ? "nobody" : tech), 14);
        button("Assign to me", () -> run(() -> http("POST", "/rest/v1/rpc/technician_assign_to_me", me().put("p_request_id", o.getLong("id")).toString()), r -> { toast("Assigned to you"); o.put("assigned_technician_name", prefs().getString("name", "")); detail(o); }));
        Spinner status = pick("Status", new String[]{"New", "In Diagnosis", "Waiting Parts", "In Repair", "Testing", "Ready", "Delivered", "Cancelled", "No Show"}, s(o, "status"));
        Spinner prio = pick("Priority", new String[]{"Low", "Normal", "High", "Urgent"}, s(o, "priority"));
        Spinner work = pick("Technician status", new String[]{"", "Accepted", "Working", "Waiting Approval", "Blocked", "Completed"}, s(o, "technician_status"));
        Spinner pay = pick("Payment method", new String[]{"", "Cash", "Card", "Flouci", "PayPal", "Bank Transfer", "Other"}, s(o, "payment_method"));
        int num = InputType.TYPE_NUMBER_FLAG_DECIMAL;
        text("Final price (TND)", 13); EditText price = input("0", num); price.setInputType(InputType.TYPE_CLASS_NUMBER | num); price.setText(s(o, "final_price_tnd"));
        text("Paid (TND)", 13); EditText paid = input("0", num); paid.setInputType(InputType.TYPE_CLASS_NUMBER | num); paid.setText(s(o, "paid_tnd"));
        EditText notes = input("Technician notes (sent to customer)", InputType.TYPE_TEXT_FLAG_MULTI_LINE); notes.setText(s(o, "technician_notes"));
        CheckBox done = check("Completed", !s(o, "completed_at").isEmpty()), given = check("Delivered", !s(o, "delivered_at").isEmpty());
        AdapterView.OnItemSelectedListener sync = new AdapterView.OnItemSelectedListener() {
            int a0 = status.getSelectedItemPosition(), b0 = work.getSelectedItemPosition();
            public void onItemSelected(AdapterView<?> p, android.view.View v, int i, long id) {
                if (status.getSelectedItemPosition() == a0 && work.getSelectedItemPosition() == b0) return;
                a0 = status.getSelectedItemPosition(); b0 = work.getSelectedItemPosition();
                String st = (String) status.getSelectedItem();
                boolean sent = st.equals("Delivered"), ready = sent || st.equals("Ready") || "Completed".equals(work.getSelectedItem());
                if (given.isEnabled()) given.setChecked(sent);
                if (done.isEnabled()) done.setChecked(ready);
            }
            public void onNothingSelected(AdapterView<?> p) {}
        };
        status.setOnItemSelectedListener(sync); work.setOnItemSelectedListener(sync);
        done.setOnClickListener(v -> {
            if (done.isChecked()) { choose(work, "Completed"); if (!"Delivered".equals(status.getSelectedItem())) choose(status, "Ready"); }
            else { given.setChecked(false); choose(work, "Working"); choose(status, "In Repair"); }
        });
        given.setOnClickListener(v -> {
            if (given.isChecked()) { done.setChecked(true); choose(status, "Delivered"); choose(work, "Completed"); }
            else choose(status, "Ready");
        });
        button("Save", () -> run(() -> {
            JSONObject p = me().put("p_request_id", o.getLong("id"))
                .put("p_status", status.getSelectedItem()).put("p_priority", prio.getSelectedItem()).put("p_technician_status", work.getSelectedItem())
                .put("p_payment_method", pay.getSelectedItem()).put("p_technician_notes", notes.getText().toString());
            if (price.length() > 0) p.put("p_final_price_tnd", Double.parseDouble(price.getText().toString()));
            if (paid.length() > 0) p.put("p_paid_tnd", Double.parseDouble(paid.getText().toString()));
            String now = utcNow();
            if (done.isChecked() && done.isEnabled()) p.put("p_completed_at", now);
            if (given.isChecked() && given.isEnabled()) p.put("p_delivered_at", now);
            return http("POST", "/rest/v1/rpc/technician_update_request", p.toString());
        }, r -> { if (new JSONObject(r).optBoolean("ok")) { toast("Saved"); showList(); } else toast("Not saved"); }));
    }
    static String utcNow() {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US);
        f.setTimeZone(java.util.TimeZone.getTimeZone("UTC")); return f.format(new java.util.Date());
    }
    @SuppressWarnings("unchecked")
    void choose(Spinner sp, String value) { sp.setSelection(((ArrayAdapter<String>) sp.getAdapter()).getPosition(value)); }
    void bugs() { reports("bug"); }
    void reports(String kind) {
        onList = false; screen("Feedback / Bug reports", this::showList);
        reload = () -> reports(kind);
        button(kind.equals("bug") ? "\u25CF  Bugs" : "Bugs", () -> reports("bug"));
        button(kind.equals("feedback") ? "\u25CF  Feedback" : "Feedback", () -> reports("feedback"));
        run(() -> http("POST", "/rest/v1/rpc/get_bug_reports", me().toString()), r -> {
            JSONArray a = new JSONArray(r);
            for (int i = 0; i < a.length(); i++) { JSONObject o = a.getJSONObject(i);
                if (!s(o, "kind").equals(kind)) continue;
                card(date(s(o, "created_at")) + "\n" + s(o, "email") + "\n" + s(o, "device") + "\n\n" + s(o, "message"), () -> {}); }
        });
    }
    void more() {
        if (!prefs().contains("uuid")) { toast("Log in first"); return; }
        onList = false; screen("Menu", this::showList);
        section("Technician"); text(prefs().getString("name", "") + "\n" + prefs().getString("email", ""), 17);
        String[] langNames = {"English", "Fran\u00e7ais"};
        card("Language: " + langNames[lang()], () -> chooseLang(langNames));
        card("Share this app", this::share); card("Check for updates", () -> update(true));
        section("About"); text("DH Technicians " + BuildConfig.VERSION_NAME + "\nDeveloped by Abderrahmen Benali", 15);
    }
    CheckBox check(String label, boolean on) {
        CheckBox c = new CheckBox(this); c.setText(label); c.setTextColor(fg()); c.setChecked(on); c.setEnabled(!on); return add(c);
    }
}
