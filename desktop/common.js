'use strict';
const SUPA = "https://enmzowojwvxqaqhqcbkl.supabase.co", KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVubXpvd29qd3Z4cWFxaHFjYmtsIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzAzMTcwODUsImV4cCI6MjA4NTg5MzA4NX0._mufqy2L6Heti74oE6xxmPF3hbBeYBDXMYMLZwVWtlA", SITE = "https://dahmanytechpro.kesug.com/";
const DESKTOP = window.desktop || { open: u => window.open(u), text: async () => '', notify() {}, version: '1.0.0', platform: 'win32', onAuthLink() {} };
const $ = (s, r = document) => r.querySelector(s), $$ = (s, r = document) => [...r.querySelectorAll(s)];
const esc = s => String(s == null ? '' : s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const ic = n => `<i class="ti ti-${n}"></i>`;
const ACT = {};

// ---------- storage ----------
const store = {
  get(k, d) { try { const v = localStorage.getItem('dh_' + KIND + '_' + k); return v === null ? d : JSON.parse(v); } catch (e) { return d; } },
  set(k, v) { try { localStorage.setItem('dh_' + KIND + '_' + k, JSON.stringify(v)); } catch (e) {} },
  del(k) { try { localStorage.removeItem('dh_' + KIND + '_' + k); } catch (e) {} },
};

// ---------- language ----------
const LANGS = KIND === 'technician' ? ['English', 'Fran\u00e7ais'] : ['English', 'Fran\u00e7ais', '\u0627\u0644\u0639\u0631\u0628\u064a\u0629'];
let LANG = Math.min(store.get('lang', 0), LANGS.length - 1), LIGHT = store.get('light', false);
function tr(s) {
  if (!LANG || s == null) return s;
  return String(s).split('\n').map(row => row.split('  \u2022  ').map(p => {
    const w = WORDS[p.toLowerCase()], c = p.indexOf(': ');
    if (w) return w[LANG];
    if (c > 0) { const h = WORDS[p.slice(0, c).toLowerCase()]; if (h) return h[LANG] + p.slice(c); }
    return p;
  }).join('  \u2022  ')).join('\n');
}
const T = s => esc(tr(s));
function applyUi() {
  document.documentElement.lang = ['en', 'fr', 'ar'][LANG];
  document.documentElement.dir = LANG === 2 ? 'rtl' : 'ltr';
  document.body.classList.toggle('light', LIGHT);
}
ACT.theme = () => { LIGHT = !LIGHT; store.set('light', LIGHT); applyUi(); redraw(); };
ACT.lang = () => popup('Language', LANGS.map((n, i) => ({ label: n, run: () => setLang(i) })));
function setLang(i) { LANG = i; store.set('lang', i); applyUi(); redraw(); }

// ---------- helpers ----------
function toast(msg, kind) {
  let box = $('#toasts'); if (!box) { box = document.createElement('div'); box.id = 'toasts'; document.body.appendChild(box); }
  const t = document.createElement('div'); t.className = 'toast ' + (kind || '');
  t.innerHTML = ic(kind === 'bad' ? 'alert-triangle' : 'circle-check') + '<span>' + T(msg) + '</span>';
  box.appendChild(t); setTimeout(() => t.remove(), kind === 'bad' ? 6000 : 3500);
}
function desktopNotify(title, body) { if (store.get('notif', true)) try { DESKTOP.notify(title, body); } catch (e) {} }
function modal(html, cls) {
  const m = document.createElement('div'); m.className = 'modal';
  m.innerHTML = `<div class="dialog ${cls || ''}">${html}</div>`;
  m.addEventListener('click', e => { if (e.target === m) m.remove(); });
  document.body.appendChild(m); return m;
}
ACT.close = () => $$('.modal').forEach(m => m.remove());
function popup(title, options) {
  const m = modal(`<h3>${T(title)}</h3>` + options.map((o, i) => `<button class="btn full" data-i="${i}">${T(o.label)}</button>`).join(''));
  $$('button', m).forEach(b => b.onclick = () => { m.remove(); options[b.dataset.i].run(); });
}
async function copyText(t) {
  try { await navigator.clipboard.writeText(t); } catch (e) {
    const a = document.createElement('textarea'); a.value = t; document.body.appendChild(a); a.select(); document.execCommand('copy'); a.remove();
  }
}
ACT.copy = el => { copyText(el.dataset.text); toast(el.dataset.msg || 'Copied'); };
ACT.open = el => DESKTOP.open(el.dataset.url);
const open = url => DESKTOP.open(url);
const val = id => { const e = document.getElementById(id); return e ? e.value : ''; };
const isoDate = iso => { if (!iso) return null; const d = new Date(iso.length > 19 && /[zZ]|[+-]\d\d:?\d\d$/.test(iso) ? iso : iso.slice(0, 16) + ':00Z'); return isNaN(d) ? null : d; };
function fdate(iso) {
  const d = isoDate(iso); if (!d) return '';
  return new Intl.DateTimeFormat(['en-GB', 'fr-FR', 'ar-TN'][LANG] || 'en-GB', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit', hour12: false }).format(d);
}
const s = (o, k) => (o && o[k] != null) ? String(o[k]) : '';
function timeline(o) {
  return [['Requested', 'request_date', 'file-plus'], ['Completed', 'completed_at', 'circle-check'], ['Delivered', 'delivered_at', 'truck-delivery'], ['Blocked', 'blocked_at', 'hand-stop'], ['Cancelled', 'cancelled_at', 'ban']]
    .filter(x => fdate(s(o, x[1]))).map(x => ({ label: x[0], date: fdate(s(o, x[1])), icon: x[2] }));
}
const timelineHtml = o => { const t = timeline(o); return t.length ? `<ul class="tl">${t.map(x => `<li>${ic(x.icon)}<div><b>${T(x.label)}</b><span class="muted">${esc(x.date)}</span></div></li>`).join('')}</ul>` : `<p class="muted">-</p>`; };
function badge(st) {
  const c = { 'New': 'b-new', 'In Diagnosis': 'b-prog', 'Waiting Parts': 'b-prog', 'In Repair': 'b-prog', 'Testing': 'b-prog', 'Ready': 'b-ok', 'Delivered': 'b-done', 'Cancelled': 'b-bad', 'No Show': 'b-bad' }[st] || 'b-new';
  return `<span class="badge ${c}">${T(st || '-')}</span>`;
}
const DONE = ['Delivered', 'Cancelled', 'No Show'];
const STEPS = [['New', 'file-plus'], ['In Diagnosis', 'stethoscope'], ['In Repair', 'tool'], ['Testing', 'checklist'], ['Ready', 'package'], ['Delivered', 'truck-delivery']];
const stepOf = st => st === 'Delivered' ? 6 : st === 'Ready' ? 5 : st === 'Testing' ? 4 : (st === 'In Repair' || st === 'Waiting Parts') ? 3 : st === 'In Diagnosis' ? 2 : st === 'New' ? 1 : 0;
const miniBar = st => `<div class="bar">${STEPS.map((x, i) => `<i class="${i < stepOf(st) ? 'on' : ''}"></i>`).join('')}</div>`;
function stepper(st) {
  const n = stepOf(st);
  return `<div class="steps">${STEPS.map((x, i) => `<div class="s ${i < n ? 'on' : ''} ${i === n - 1 ? 'cur' : ''}">${ic(x[1])}<span>${T(x[0])}</span></div>`).join('')}</div>`;
}
// "--- Device ---\nDevice: Laptop" notes become a tidy list
function notesHtml(text) {
  if (!text) return '<p class="muted">-</p>';
  let h = '<dl class="kv">';
  text.split('\n').forEach(l => {
    const m = l.match(/^--- (.*) ---$/);
    if (m) { h += `<div class="kv-title">${T(m[1])}</div>`; return; }
    const i = l.indexOf(': ');
    if (i > 0) { const v = l.slice(i + 2); if (v.trim()) h += `<dt>${T(l.slice(0, i))}</dt><dd>${esc(v)}</dd>`; }
    else if (l.trim()) h += `<dd class="full" style="grid-column:1/-1">${esc(l)}</dd>`;
  });
  return h + '</dl>';
}

// ---------- network ----------
let session = null;   // customer only: {access, refresh}
async function http(method, path, body, retried) {
  const headers = { apikey: KEY, 'Content-Type': 'application/json', Authorization: 'Bearer ' + ((session && session.access) || KEY) };
  let r;
  try { r = await fetch(SUPA + path, { method, headers, body: body == null ? undefined : (typeof body === 'string' ? body : JSON.stringify(body)) }); }
  catch (e) { throw new Error(tr('No internet connection. Please try again.')); }
  const text = await r.text();
  if (r.status === 401 && session && session.refresh && !retried && path.indexOf('/auth/v1/token') < 0) { if (await refreshSession()) return http(method, path, body, true); }
  if (!r.ok) { let m = text; try { const j = JSON.parse(text); m = j.msg || j.message || j.error_description || j.error || text; } catch (e) {} throw new Error(m); }
  return text ? JSON.parse(text) : null;
}
let refreshing = null;
function refreshSession() {
  if (!refreshing) refreshing = (async () => {
    try { const o = await http('POST', '/auth/v1/token?grant_type=refresh_token', { refresh_token: session.refresh }, true); keepSession(o); return true; }
    catch (e) { return false; } finally { refreshing = null; }
  })();
  return refreshing;
}
function keepSession(o) { session = { access: o.access_token, refresh: o.refresh_token }; store.set('refresh', o.refresh_token); }
async function attempt(fn, btn) {
  if (btn) btn.disabled = true;
  try { return await fn(); } catch (e) { toast(e.message || String(e), 'bad'); } finally { if (btn) btn.disabled = false; }
}

// ---------- notice (5 seconds, slides in from the right) ----------
let announce = true, noticeTimer;
function notice(count) {
  if (!announce) return; announce = false; if (count < 1) return;
  $$('.notice').forEach(n => n.remove());
  setTimeout(() => {
    const n = document.createElement('div'); n.className = 'notice';
    n.innerHTML = `${ic('bell-ringing')}<span>${count} ${T(count === 1 ? 'request not delivered' : 'requests not delivered')}</span><button aria-label="Close">\u2715</button>`;
    document.body.appendChild(n); requestAnimationFrame(() => requestAnimationFrame(() => n.classList.add('in')));
    const close = () => { n.classList.remove('in'); setTimeout(() => n.remove(), 450); };
    $('button', n).onclick = close; clearTimeout(noticeTimer); noticeTimer = setTimeout(close, 5000);
  }, 500);
}

// ---------- updates ----------
const cmpV = (a, b) => { const x = a.split('.').map(Number), y = b.split('.').map(Number); for (let i = 0; i < 3; i++) { if ((x[i] || 0) !== (y[i] || 0)) return (x[i] || 0) - (y[i] || 0); } return 0; };
let shownUpdate = '';
async function checkUpdate(manual) {
  try {
    const r = await fetch('https://api.github.com/repos/' + REPO + '/releases?per_page=20'); if (!r.ok) throw 0;
    const list = await r.json(), ext = DESKTOP.platform === 'win32' ? '.exe' : '.AppImage';
    for (const rel of list) {
      if (!rel.tag_name.startsWith('desktop-v')) continue;
      const v = rel.tag_name.slice(9); if (cmpV(v, DESKTOP.version) <= 0) break;
      const a = rel.assets.find(x => x.name.endsWith(ext)); if (!a) continue;
      if (manual || shownUpdate !== v) {
        shownUpdate = v; desktopNotify(tr('Update available'), 'v' + v);
        popup('Update available', [{ label: 'Update', run: () => { toast('Downloading the update...'); open(a.browser_download_url); } }, { label: 'Later', run: () => {} }]);
      }
      return;
    }
    if (manual) toast('You have the latest version');
  } catch (e) { if (manual) toast('Could not check for updates', 'bad'); }
}
ACT.update = () => checkUpdate(true);
ACT.share = () => { copyText('https://github.com/' + REPO + '/releases'); toast('Link copied'); };

// ---------- shared shell ----------
const LOGO = '<img src="logo.svg" alt="">';
function shell({ nav, foot, user, title, back, body, fill, actions }) {
  const item = n => n.lbl ? `<div class="lbl">${T(n.lbl)}</div>` :
    `<button class="nav ${n.on ? 'on' : ''}" data-act="${n.act}" ${n.arg != null ? `data-arg="${esc(n.arg)}"` : ''} title="${esc(tr(n.label))}">${ic(n.icon)}<span>${T(n.label)}</span>${n.cnt ? `<b class="cnt">${n.cnt}</b>` : ''}</button>`;
  return `<div class="shell"><aside class="side">
    <div class="brand">${LOGO}<div><b>${KIND === 'technician' ? 'DH Technicians' : 'DH TechPro'}</b><small>v${esc(DESKTOP.version)}</small></div></div>
    ${actions || ''}${nav.map(item).join('')}<div class="gap"></div>${foot.map(item).join('')}${user || ''}
  </aside><section class="main"><header class="top">
    ${back ? `<button class="ib" data-act="back" title="${esc(tr('Back'))}">${ic(LANG === 2 ? 'arrow-right' : 'arrow-left')}</button>` : ''}
    <h1>${T(title)}</h1>
    <button class="ib" id="refreshBtn" data-act="refresh" title="${esc(tr('Refresh'))} (F5)">${ic('refresh')}</button>
    <button class="ib" data-act="lang" title="${esc(tr('Language'))}">${ic('world')}</button>
    <button class="ib" data-act="theme" title="${esc(tr('Theme'))}">${ic(LIGHT ? 'moon' : 'sun')}</button>
  </header><div class="view ${fill ? 'fill' : ''}" id="view"><div class="page" id="page">${body}</div></div></section></div>`;
}
function authShell(form, points) {
  return `<div class="auth"><div class="auth-art">${LOGO}<h1>${KIND === 'technician' ? 'DH Technicians' : 'DH TechPro'}</h1>
    <p>${T(KIND === 'technician' ? 'Sign in to view and manage service requests' : 'DH TechPro helps you request computer repairs, follow their progress and reach our team.')}</p>
    <ul>${points.map(p => `<li>${ic(p[0])}<span>${T(p[1])}</span></li>`).join('')}</ul></div>
    <div class="auth-form"><div class="auth-tools"><button class="ib" data-act="lang" title="${esc(tr('Language'))}">${ic('world')}</button><button class="ib" data-act="theme">${ic(LIGHT ? 'moon' : 'sun')}</button></div>
    <div class="auth-box">${form}</div></div></div>`;
}
const splash = () => `<div class="splash"><div>${LOGO}<p class="muted" style="margin-top:14px">${T('Signing in...')}</p></div></div>`;

// ---------- global events ----------
document.addEventListener('click', e => {
  const el = e.target.closest('[data-act]'); if (!el || el.disabled) return;
  const f = ACT[el.dataset.act]; if (f) { e.preventDefault(); f(el, e); }
});
document.addEventListener('keydown', e => {
  if (e.key === 'F5' || ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'r')) { e.preventDefault(); ACT.refresh && ACT.refresh(); }
  if (e.key === 'Escape') { if ($('.modal')) ACT.close(); else if (ACT.esc) ACT.esc(); }
  if (e.key === 'Enter' && e.target.matches('[data-enter]')) { const b = document.getElementById(e.target.dataset.enter); if (b) b.click(); }
});
function spinRefresh(p) { const b = $('#refreshBtn'); if (b) b.classList.add('spin'); return Promise.resolve(p).finally(() => { const x = $('#refreshBtn'); if (x) setTimeout(() => x.classList.remove('spin'), 400); }); }
window.addEventListener('DOMContentLoaded', () => { applyUi(); start(); setTimeout(() => checkUpdate(false), 4000); setInterval(() => checkUpdate(false), 30 * 60 * 1000); });
