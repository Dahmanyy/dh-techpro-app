import re,shutil,os
J='app/src/%s/java/com/dhtechpro/app/%s.java'; B=J%('main','Base'); C=J%('customer','Home'); T=J%('technician','Home'); P=J%('main','Push')
def rd(f): return open(f).read()
def sub(f,a,b):
    s=rd(f); assert a in s,a; open(f,'w').write(s.replace(a,b,1))
sub(P,'PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, Home.class), PendingIntent.FLAG_IMMUTABLE);','''Intent go = new Intent(this, Home.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        for (java.util.Map.Entry<String, String> d : msg.getData().entrySet()) go.putExtra(d.getKey(), d.getValue());
        PendingIntent open = PendingIntent.getActivity(this, (int) System.currentTimeMillis(), go, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);''')
sub(B,'    void share() {','''    void chooseLang(String... names) {
        new android.app.AlertDialog.Builder(this).setTitle("Language").setSingleChoiceItems(names, lang(), (d, i) -> {
            d.dismiss(); getSharedPreferences("ui", MODE_PRIVATE).edit().putInt("lang", i).apply(); recreate(); }).show();
    }
    void share() {''')
# customer
sub(C,'nextLang(3)','chooseLang("English", "Fran\\u00e7ais", "\\u0627\\u0644\\u0639\\u0631\\u0628\\u064a\\u0629")')
s=rd(C)
s=s.replace(' card("Settings", this::settings);','',1).replace('card("Contact us", this::contact); card("Report','card("Contact us", this::contact); card("Settings", this::settings); card("Report',1)
open(C,'w').write(s)
sub(C,'        EditText problem = input("Describe the problem *"','''        for (EditText e : new EditText[]{brand, model, os}) {
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_VARIATION_FILTER);
            if (android.os.Build.VERSION.SDK_INT >= 26) e.setImportantForAutofill(android.view.View.IMPORTANT_FOR_AUTOFILL_NO);
        }
        EditText problem = input("Describe the problem *"''')
sub(C,'        home();\n    }','        home();\n        route(getIntent());\n    }')
sub(C,'super.onNewIntent(i); fromGoogle(i); }','super.onNewIntent(i); setIntent(i); if (!fromGoogle(i)) route(i); }')
sub(C,'    void brand(String title) {','''    void route(Intent i) {
        String open = i.getStringExtra("open"), id = i.getStringExtra("id");
        if (open == null) return;
        i.removeExtra("open");
        if (open.equals("update")) update(true);
        else if (token != null && id != null) run(() -> http("GET", "/rest/v1/service_requests?select=*&id=eq." + Long.parseLong(id), null), r -> {
            JSONArray a = new JSONArray(r); if (a.length() > 0) details(a.getJSONObject(0)); });
    }
    void brand(String title) {''')
# technician
sub(T,'nextLang(2)','chooseLang("English", "Fran\\u00e7ais")')
sub(T,'r -> { toast("Assigned"); showList(); }','r -> { toast("Assigned to you"); o.put("assigned_technician_name", prefs().getString("name", "")); detail(o); }')
sub(T,'        section("Dates");','        section("Device and contact"); text(s(o, "customer_notes").isEmpty() ? "Not provided" : s(o, "customer_notes").replace("--- Device ---\\n", "").replace("--- Contact ---\\n", "\\n"), 15);\n        section("Dates");')
s=rd(T); a=s.index('super.onCreate(b); menu = this::more;'); z=s.index('\n',a); line=s[a:z]
assert line.rstrip().endswith('}')
s=s[:a]+line.rstrip()[:-1].rstrip()+' route(getIntent()); }'+s[z:]
s=s.replace('    void login() {','''    @Override protected void onNewIntent(android.content.Intent i) { super.onNewIntent(i); setIntent(i); route(i); }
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
    void login() {''',1)
open(T,'w').write(s)
# split into two projects
wf=rd('.github/workflows/build.yml').replace('\\"title\\":\\"Update available\\"','\\"data\\":{\\"open\\":\\"update\\"},\\"title\\":\\"Update available\\"')
wf=wf.replace('      - run: gradle assemble','      - run: echo "V=$((1000 + GITHUB_RUN_NUMBER))" >> "$GITHUB_ENV"\n      - run: gradle assemble').replace('v${{ github.run_number }}','v${{ env.V }}')
for app,other in (('customer','technician'),('technician','customer')):
    d='/home/claude/split/'+app; shutil.rmtree(d,ignore_errors=True)
    shutil.copytree('.',d,ignore=shutil.ignore_patterns(other,'.git','.github','*.yml','google-services.json'))
    g=rd(d+'/app/build.gradle')
    g,n=re.subn(r'\n\s*%s \{[^}]*\}'%other,'',g); assert n==1
    g,n=re.subn(r'versionCode\(\(System\.getenv\("GITHUB_RUN_NUMBER"\) \?: "1"\) as int\)','versionCode(1000 + ((System.getenv("GITHUB_RUN_NUMBER") ?: "1") as int))',g); assert n==1
    open(d+'/app/build.gradle','w').write(g)
    w,n=re.subn(r'\n\s*- \{ app: %s,[^}]*\}'%other,'',wf); assert n==1
    open(d+'/build.yml','w').write(w)
    shutil.make_archive('/mnt/user-data/outputs/dh-%s-repo'%app,'zip',d)
