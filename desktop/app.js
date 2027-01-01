'use strict';
const SERVICES = [["Hardware diagnostics & repair", "Is your computer making strange noises? Are components failing, or perhaps you're experiencing random reboots? At DH TechPro Support, We offer comprehensive hardware diagnostic and repair services to get your system back in top shape. We specialize in identifying and fixing issues with a wide range of PC components.\n#Our Diagnostic Process:\n-Thorough Inspection: We begin with a meticulous physical inspection and advanced software scans to pinpoint the exact cause of your hardware issues.\n-Component Testing: Each critical component (CPU, GPU, RAM, Motherboard, PSU, Storage Drives) is individually tested for functionality and stability.\n-Thermal Analysis: Overheating can drastically impact performance and component lifespan. We conduct thermal assessments to ensure optimal cooling.\n-Power Supply Unit (PSU) Check: A failing PSU can cause a multitude of problems. We test the PSU's voltage output and overall health.\n#Common Hardware Issues I Fix:\n-Motherboard Malfunctions: Addressing boot failures, peripheral recognition issues, and power delivery problems.\n-Graphics Card (GPU) Problems: Resolving display issues, crashes during gaming/intensive tasks, and driver-related conflicts.\n-RAM (Memory) Errors: Fixing system instability, blue screens of death (BSOD), and application crashes.\n-Storage Drive Failures: Diagnosing hard drive (HDD) and solid-state drive (SSD) issues, including bad sectors and data access problems.\n-Power Supply Unit (PSU) Replacement: Replacing old or faulty power supplies to ensure stable power delivery.\n-Overheating Solutions: Cleaning dust, replacing thermal paste, and upgrading cooling systems for optimal temperature control.\n-Peripheral Connectivity: Troubleshooting issues with USB ports, audio jacks, and other external connections.\nWhether you have a custom-built gaming rig or a standard office desktop, you can trust Us to provide reliable and efficient hardware solutions. Our goal is to maximize your PC's lifespan and performance."], ["Software troubleshooting", "Facing frustrating error messages, application crashes, or inexplicable system slowdowns that aren't hardware-related? We specialize in resolving a wide array of software troubleshooting issues to ensure your digital tools run seamlessly. From operating system glitches to application conflicts, We've got you covered.\n#Our Software Expertise Includes:\n-Operating System Errors: Diagnosing and fixing issues with Windows (e.g., boot problems, update failures, system crashes like Blue Screens of Death).\n-Driver Conflicts & Updates: Resolving problems caused by outdated or corrupted drivers, ensuring all your hardware communicates correctly with your OS.\n-Application Issues: Troubleshooting software that won't launch, crashes unexpectedly, freezes, or exhibits strange behavior.\n-Software Installation & Configuration: Assisting with proper installation of new software and configuring it for optimal performance and compatibility.\n-Network & Connectivity Problems: Resolving software-related network issues, Wi-Fi connectivity, and internet access problems.\n-User Profile Corruption: Fixing issues where user profiles become damaged, preventing login or proper system function.\n-System Performance Degradation: Identifying background processes or software conflicts that lead to slow computer performance.\nOur approach involves meticulous analysis and precise adjustments to get your software running smoothly again. We aim to minimize downtime and enhance your overall computing experience."], ["System optimization", "Is your computer performing sluggishly, taking too long to boot up, or struggling with everyday tasks? Our System Optimization service is designed to breathe new life into your PC. I meticulously analyze your system to identify bottlenecks and implement effective strategies to restore its peak performance.\n#Our Optimization Strategies:\n-Bloatware & Unnecessary Program Removal: We'll identify and safely remove pre-installed software and unused applications that consume valuable system resources.\n-Startup Program Management: Optimizing programs that launch with Windows to significantly reduce boot times and improve responsiveness.\n-Driver Updates & Management: Ensuring all your device drivers are current and properly configured for maximum compatibility and performance.\n-Disk Cleanup & Defragmentation: Freeing up disk space and optimizing storage drive performance (for HDDs) to speed up data access.\n-Registry Cleanup & Repair: Safely cleaning and optimizing the Windows registry to improve system stability and speed.\n-Network Settings Optimization: Fine-tuning network configurations for faster and more stable internet connectivity.\n-Security & Privacy Enhancement: Adjusting settings to improve your system's security posture and privacy, preventing unwanted background activity.\n-Resource Management Review: Analyzing CPU, RAM, and disk usage to identify resource-hungry processes and optimize their allocation.\nBeyond just fixing issues, We focus on proactive measures to keep your system fast and reliable. Let us transform your slow computer into a smooth, efficient machine, enhancing your productivity and enjoyment."]], WORK = [["https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798291981/1745687428645_1.jpg", "https://res.cloudinary.com/zjtekscx/video/upload/f_auto,q_auto,c_limit,w_720/v1798292508/VID_20250426_154245_2-compressed.mp4", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292040/IMG_20250426_154141_638_786639918_1.jpg"], ["https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292009/IMG_20250704_185335_965_786796531_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798291989/IMG_20250704_185405_392_786796555_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798291983/IMG_20250704_185239_826_786796527_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798291993/IMG_20250704_185244_877_786796528_1.jpg"], ["https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292041/IMG_20250804_113406_160_786856297_1.jpg", "https://res.cloudinary.com/zjtekscx/video/upload/f_auto,q_auto,c_limit,w_720/v1798292528/VID_20250820_184916_1-compressed.mp4"], ["https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292057/IMG_20260406_152421_963_-1382091419_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292027/IMG_20260406_152409_776_-1382091421_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292020/IMG_20260406_150728_227_-1382091478_1.jpg", "https://res.cloudinary.com/zjtekscx/image/upload/f_auto,q_auto,c_limit,w_700/v1798292758/IMG_20260406_143751_140_-1382091482.jpg"]];
const KOFI = 'https://ko-fi.com/dahmany', YT = 'https://www.youtube.com/@dahmany-1';
const CONTACT = [['phone', 'Call +216 22 350 703', 'tel:+21622350703'], ['mail', 'Email dhtechpro1@gmail.com', 'mailto:dhtechpro1@gmail.com'], ['brand-discord', 'Discord', 'https://discord.gg/NNvm72FrKy'],
  ['brand-instagram', 'Instagram', 'https://www.instagram.com/dh_techpro/'], ['brand-reddit', 'Reddit', 'https://www.reddit.com/user/TechByDH_Fix/'], ['brand-x', 'X', 'https://x.com/TechByDH_Fix']];
const SVC_ICONS = ['cpu', 'terminal-2', 'rocket'];
const app = () => document.getElementById('app');
let S = { route: 'home', arg: null, prev: null, q: '', f: 'All' }, profile = store.get('profile', {}), REQ = {}, VIDS = null, known = null, pollTimer, authView = 'login', rtoken = 0;

// ---------- sign in / out ----------
function signedIn(o) {
  keepSession(o); const u = o.user || {}, m = u.user_metadata || {};
  profile = { id: u.id, email: u.email || '', name: m.full_name || '', phone: m.phone || '', avatar: m.avatar_url || '' }; store.set('profile', profile);
  announce = true; S = { route: 'home', arg: null, prev: null, q: '', f: 'All' }; draw(); startPoll();
}
function signInRefresh(r) { app().innerHTML = splash(); return http('POST', '/auth/v1/token?grant_type=refresh_token', { refresh_token: r }).then(signedIn); }
function start() {
  DESKTOP.onAuthLink(link => {
    if (!store.get('oauth')) return; store.del('oauth');
    const r = new URLSearchParams(link.split('#')[1] || '').get('refresh_token');
    if (r) signInRefresh(r).catch(e => { toast(e.message, 'bad'); drawAuth(); });
  });
  const r = store.get('refresh'); if (!r) return drawAuth();
  signInRefresh(r).catch(e => { if (!/internet/i.test(e.message)) store.del('refresh'); drawAuth(); });
}
function redraw() { session ? draw() : drawAuth(); }
ACT.logout = () => { store.del('refresh'); store.del('profile'); session = null; profile = {}; clearInterval(pollTimer); drawAuth('login'); };

// ---------- auth screens ----------
const POINTS = [['send', 'Request support'], ['progress-check', 'Track the status'], ['bell', 'Update alerts']];
function drawAuth(v) {
  if (v) authView = v; const a = authView;
  const logo = `<div style="text-align:center">${LOGO.replace('<img', '<img style="width:64px"')}</div>`;
  let form;
  if (a === 'signup') form = `<h2>${T('Create account')}</h2>
    <div class="field"><label>${T('Full name')}</label><input id="name" autocomplete="name"></div><div class="field"><label>${T('Phone number')}</label><input id="phone" autocomplete="tel"></div>
    <div class="field"><label>${T('Email')}</label><input id="email" type="email" autocomplete="email"></div>
    <div class="field"><label>${T('Password (6+ characters)')}</label><input id="pass" type="password" autocomplete="new-password"></div>
    <div class="field"><label>${T('Confirm password')}</label><input id="pass2" type="password" data-enter="go" autocomplete="new-password"></div>
    <button class="btn pri full" id="go" data-act="signup">${ic('user-plus')} ${T('Create account')}</button>
    <button class="link" data-act="auth" data-arg="login">${ic('arrow-left')} ${T('Log in')}</button>`;
  else if (a === 'forgot') form = `<h2>${T('Reset password')}</h2><div class="field"><label>${T('Email')}</label><input id="email" type="email" data-enter="go"></div>
    <button class="btn pri full" id="go" data-act="forgot">${ic('mail')} ${T('Send reset link')}</button><button class="link" data-act="auth" data-arg="login">${ic('arrow-left')} ${T('Log in')}</button>`;
  else form = `${logo}<h2 style="text-align:center">${T('Log in')}</h2>
    <div class="field"><label>${T('Email')}</label><input id="email" type="email" autocomplete="username"></div>
    <div class="field"><label>${T('Password')}</label><input id="pass" type="password" data-enter="go" autocomplete="current-password"></div>
    <button class="btn pri full" id="go" data-act="login">${ic('login')} ${T('Log in')}</button>
    <div class="split-line">${T('or')}</div>
    <button class="btn full" data-act="google">${ic('brand-google')} ${T('Continue with Google')}</button>
    <button class="link" data-act="auth" data-arg="signup">${T('New here? Create an account')}</button><button class="link" data-act="auth" data-arg="forgot">${T('Forgot password?')}</button>`;
  app().innerHTML = authShell(form, POINTS); const f = $('input'); if (f) f.focus();
}
ACT.auth = el => drawAuth(el.dataset.arg);
ACT.login = el => attempt(() => http('POST', '/auth/v1/token?grant_type=password', { email: val('email').trim(), password: val('pass') }).then(signedIn), el);
ACT.google = () => { store.set('oauth', true); open(SUPA + '/auth/v1/authorize?provider=google&redirect_to=' + encodeURIComponent('dhtechpro://login')); toast('Continue in your browser'); };
ACT.signup = el => {
  const a = val('pass');
  if (!val('name') || !val('email') || a.length < 6) return toast('Fill in your name, email and a password of 6+ characters', 'bad');
  if (a !== val('pass2')) return toast('Passwords do not match', 'bad');
  attempt(() => http('POST', '/auth/v1/signup?redirect_to=' + encodeURIComponent(SITE + 'account'), { email: val('email').trim(), password: a, data: { full_name: val('name'), phone: val('phone') } })
    .then(() => { toast('Account created. Check your email and spam folder to confirm.'); drawAuth('login'); }), el);
};
ACT.forgot = el => attempt(() => http('POST', '/auth/v1/recover?redirect_to=' + encodeURIComponent(SITE + 'reset-password'), { email: val('email').trim() })
  .then(() => { toast('Check your email and spam folder.'); drawAuth('login'); }), el);

// ---------- shell + routing ----------
const TITLES = { home: 'Home', requests: 'My requests', new: 'Request support', services: 'Services', work: 'Our work', videos: 'Videos', contact: 'Contact us', account: 'Account', settings: 'Settings', bug: 'Report a bug', feedback: 'Feedback', about: 'About' };
function go(route, arg) { S.prev = ['request', 'service', 'new'].includes(route) ? [S.route, S.arg] : null; S.route = route; S.arg = arg == null ? null : arg; draw(); }
ACT.go = el => go(el.dataset.arg);
ACT.back = () => { const p = S.prev; S.prev = null; p ? (S.route = p[0], S.arg = p[1], draw()) : go('home'); };
ACT.esc = () => { if (S.prev) ACT.back(); };
ACT.refresh = () => { if (!session) return; announce = true; spinRefresh(renderPage()); };
ACT.req = el => go('request', el.dataset.arg);
ACT.svc = el => go('service', el.dataset.arg);

function draw() {
  const r = S.route, on = { request: 'requests', service: 'services', new: 'new' }[r] || r;
  const n = (id, icon, label) => ({ act: 'go', arg: id, icon, label, on: on === id });
  const nav = [n('home', 'home', 'Home'), n('requests', 'list-details', 'My requests'), n('services', 'tool', 'Services'), n('work', 'photo', 'Our work'), n('videos', 'brand-youtube', 'Videos'), n('contact', 'phone', 'Contact us')];
  const foot = [n('settings', 'settings', 'Settings'), n('bug', 'bug', 'Report a bug'), n('feedback', 'message-2', 'Feedback'), n('about', 'info-circle', 'About the app')];
  const name = (profile.name || '').trim() || (profile.email || '').split('@')[0];
  const user = `<button class="me" data-act="go" data-arg="account">${avatar(36)}<div><b>${esc(name)}</b><small>${esc(profile.email || '')}</small></div></button>`;
  const actions = `<button class="btn pri full cta" data-act="go" data-arg="new" title="${esc(tr('New support request'))}">${ic('plus')}<span>${T('New support request')}</span></button>`;
  const title = r === 'request' ? (REQ[S.arg] ? REQ[S.arg].ticket_number : 'Request') : r === 'service' ? SERVICES[S.arg][0] : TITLES[r];
  app().innerHTML = shell({ nav, foot, user, actions, title, back: !!S.prev, body: '' });
  return renderPage();
}
function avatar(px) {
  const src = store.get('photo_' + profile.id, '') || profile.avatar;
  return `<span class="ava" style="width:${px}px;height:${px}px">${src ? `<img src="${esc(src)}" alt="">` : ic('user')}</span>`;
}
function renderPage() {
  const my = ++rtoken, page = $('#page'); if (!page) return Promise.resolve();
  const res = ROUTES[S.route](S.arg), set = r => { if (my !== rtoken) return; const p = $('#page'); if (!p) return; p.innerHTML = r.html === undefined ? r : r.html; $('#view').scrollTop = 0; if (r.after) r.after(); };
  if (res && typeof res.then === 'function') {
    page.innerHTML = '<div class="skel"></div><div class="grid g2"><div class="skel"></div><div class="skel"></div></div>';
    return res.then(set).catch(e => { if (my === rtoken) { const p = $('#page'); if (p) p.innerHTML = `<div class="empty">${ic('wifi-off')}<p>${esc(e.message)}</p><button class="btn" data-act="refresh">${ic('refresh')} ${T('Refresh')}</button></div>`; } });
  }
  set(res); return Promise.resolve();
}

// ---------- videos ----------
async function getVideos() {
  if (VIDS) return VIDS;
  try {
    const html = await DESKTOP.text(YT + '/videos'), ids = [], re = /"videoId":"([\w-]{11})"/g; let m;
    while ((m = re.exec(html)) && ids.length < 6) if (!ids.includes(m[1])) ids.push(m[1]);
    const list = await Promise.all(ids.map(async id => { let title = 'Watch video'; try { title = JSON.parse(await DESKTOP.text('https://www.youtube.com/oembed?format=json&url=https://www.youtube.com/watch?v=' + id)).title; } catch (e) {} return { id, title }; }));
    if (list.length) VIDS = list; return list;
  } catch (e) { return []; }
}
const ytUrl = id => 'https://www.youtube.com/watch?v=' + id, thumb = id => 'https://i.ytimg.com/vi/' + id + '/mqdefault.jpg';
ACT.yt = el => open(ytUrl(el.dataset.arg));
const noVideos = () => `<div class="empty" style="padding:20px">${ic('brand-youtube')}<p>${T('Videos could not load.')}</p><button class="btn" data-act="open" data-url="${YT}">${T('Open our YouTube channel')}</button></div>`;
async function fillVideos(id, n, cards) {
  const list = (await getVideos()).slice(0, n), box = document.getElementById(id); if (!box) return;
  box.innerHTML = !list.length ? noVideos() : list.map(v => cards
    ? `<div class="vid" data-act="yt" data-arg="${v.id}"><img src="${thumb(v.id)}" alt="" loading="lazy"><span>${ic('player-play')} ${esc(v.title)}</span></div>`
    : `<div class="vrow" data-act="yt" data-arg="${v.id}"><img src="${thumb(v.id)}" alt=""><span>${esc(v.title)}</span></div>`).join('');
}

// ---------- pages ----------
function latestCard(o) {
  REQ[o.id] = o;
  return `<div class="req"><div class="top2"><h4>${esc(o.ticket_number)}</h4>${badge(o.status)}</div><p>${esc(o.problem_description)}</p></div><div style="margin:22px 0 18px">${stepper(o.status)}</div>
    <button class="btn" data-act="req" data-arg="${o.id}">${ic('eye')} ${T('Details')}</button>`;
}
function reqCard(o) {
  REQ[o.id] = o;
  return `<div class="card click req" data-act="req" data-arg="${o.id}"><div class="top2"><h4>${esc(o.ticket_number)}</h4><span class="row">${badge(o.status)}<button class="ib sm" data-act="copy" data-text="${esc(o.ticket_number)}" data-msg="Ticket number copied" title="${esc(tr('Copy'))}">${ic('copy')}</button></span></div>
    <p>${esc(o.problem_description)}</p><small>${esc(fdate(o.request_date))}</small>${miniBar(o.status)}</div>`;
}
const exploreCard = (id, icon, t, d) => `<div class="card click tile" data-act="go" data-arg="${id}"><span class="ico">${ic(icon)}</span><div><b>${T(t)}</b><div class="sub">${T(d)}</div></div></div>`;
const ROUTES = {
  home() {
    const name = ((profile.name || '').trim() || (profile.email || '').split('@')[0]).split(' ')[0], h = new Date().getHours();
    return Promise.all([http('GET', '/rest/v1/service_requests?select=id&status=not.in.(Delivered,Cancelled,%22No%20Show%22)'), http('GET', '/rest/v1/service_requests?select=*&order=request_date.desc&limit=1')]).then(([open, last]) => {
      notice(open.length);
      const tip = tr('\uD83D\uDCA1  Tip: back up your files before handing in a device.').replace('\uD83D\uDCA1  ', '');
      return { after: () => fillVideos('homeVideos', 3), html: `
        <div class="hero"><div><h2>${T(h < 12 ? 'Good morning' : h < 18 ? 'Good afternoon' : 'Good evening')}, ${esc(name)} \uD83D\uDC4B</h2><p class="muted">${T('Welcome back. What can we fix today?')}</p>
          <div class="row" style="margin-top:18px"><button class="btn pri" data-act="go" data-arg="new">${ic('plus')} ${T('New support request')}</button><button class="btn" data-act="go" data-arg="requests">${ic('list-details')} ${T('My requests')}</button></div></div>
          <div class="big">${open.length}<small>${T('requests not delivered yet')}</small></div></div>
        <div class="grid g21"><div class="card"><h3>${ic('clock-hour-4')} ${T('Latest request')}</h3>${last.length ? latestCard(last[0]) : `<p class="muted">${T('Nothing yet. Your repairs will show here.')}</p>`}</div>
          <div class="card"><h3>${ic('brand-youtube')} ${T('Latest videos')}</h3><div id="homeVideos" class="stack"><div class="skel"></div></div></div></div>
        <div class="sec">${ic('compass')} ${T('Explore')}</div>
        <div class="grid g3">${exploreCard('work', 'photo', 'Our work', 'Photos and videos of recent builds')}${exploreCard('services', 'tool', 'Services', 'Repair, software and optimization')}${exploreCard('contact', 'phone', 'Contact us', 'Call, email or message us')}</div>
        <div class="card tile"><span class="ico">${ic('bulb')}</span><p>${esc(tip)}</p></div>` };
    });
  },
  requests() {
    return http('GET', '/rest/v1/service_requests?select=*&order=request_date.desc').then(a => { S.list = a; return { html: `
      <div class="row wrap"><div class="search">${ic('search')}<input id="q" placeholder="${esc(tr('Search requests'))}" value="${esc(S.q)}"></div>
        <div class="chips">${['All', 'Active', 'Delivered'].map(f => `<button class="chip ${S.f === f ? 'on' : ''}" data-act="filter" data-arg="${f}">${T(f)}</button>`).join('')}</div>
        <button class="btn pri sp" data-act="go" data-arg="new">${ic('plus')} ${T('New request')}</button></div>
      <div class="grid ga" id="reqList"></div>`, after: fillReqs }; });
  },
  request(id) {
    return Promise.all([http('GET', '/rest/v1/service_requests?select=*&id=eq.' + Number(id)), http('POST', '/rest/v1/rpc/my_technician_names', '{}').catch(() => [])]).then(([a, techs]) => {
      const o = a[0] || REQ[id]; if (!o) throw new Error('Not found'); REQ[id] = o;
      const t = (techs || []).find(x => Number(x.request_id) === Number(o.id)), price = parseFloat(o.final_price_tnd) || 0, paid = parseFloat(o.paid_tnd) || 0;
      const t2 = $('.top h1'); if (t2) t2.textContent = o.ticket_number;
      return `<div class="card"><div class="row wrap"><h2 class="mono" style="font-size:1.3rem">${esc(o.ticket_number)}</h2>${badge(o.status)}<button class="ib sm" data-act="copy" data-text="${esc(o.ticket_number)}" data-msg="Ticket number copied">${ic('copy')}</button></div><div style="margin:26px 0 8px">${stepper(o.status)}</div></div>
      <div class="grid g21"><div class="stack">
        <div class="card"><h3>${ic('alert-circle')} ${T('Problem')}</h3><p class="pre">${esc(o.problem_description)}</p></div>
        <div class="card"><h3>${ic('notes')} ${T('Technician notes')}</h3><p class="pre ${o.technician_notes ? '' : 'muted'}">${o.technician_notes ? esc(o.technician_notes) : T('No notes yet.')}</p></div>
        <div class="card"><h3>${ic('device-laptop')} ${T('Details you sent')}</h3>${notesHtml(o.customer_notes)}</div></div>
      <div class="stack"><div class="card"><h3>${ic('user-check')} ${T('Technician')}</h3><p>${t ? esc(t.full_name) : `<span class="muted">${T('Technician: not assigned yet').replace(/^[^:]*: ?/, '')}</span>`}</p></div>
        <div class="card"><h3>${ic('timeline')} ${T('Timeline')}</h3>${timelineHtml(o)}</div>
        <div class="card"><h3>${ic('cash')} ${T('Payment')}</h3><dl class="kv" style="grid-template-columns:90px 1fr"><dt>${T('Price')}</dt><dd>${o.final_price_tnd != null ? esc(o.final_price_tnd) + ' TND' : T('not set')}</dd><dt>${T('Paid')}</dt><dd>${esc(o.paid_tnd || 0)} TND</dd><dt>${T('Method')}</dt><dd>${esc(o.payment_method || '-')}</dd></dl>${price > 0 ? `<div class="meter"><i style="width:${Math.min(100, paid / price * 100)}%"></i></div>` : ''}</div></div></div>`;
    });
  },
  new() {
    const opt = ['Desktop', 'Laptop', 'All-in-One', 'Phone', 'Tablet', 'Server', 'Other'];
    const f = (id, label, extra) => `<div class="field ${extra && extra.full ? 'full' : ''}"><label>${T(label)}</label>${extra && extra.area ? `<textarea id="${id}"></textarea>` : `<input id="${id}" value="${esc(extra && extra.v || '')}" ${extra && extra.type ? `type="${extra.type}"` : ''} autocomplete="off">`}</div>`;
    return `<div class="card"><h3>${ic('device-laptop')} ${T('Device')}</h3><div class="form">
      <div class="field"><label>${T('Device type *')}</label><select id="type"><option value="">${T('Select device type')}</option>${opt.map(o => `<option value="${o}">${T(o)}</option>`).join('')}</select></div>
      ${f('brand', 'Brand')}${f('model', 'Model')}${f('os', 'OS version')}</div></div>
      <div class="card"><h3>${ic('alert-circle')} ${T('Problem')}</h3>${f('problem', 'Describe the problem *', { area: 1, full: 1 }).replace('class="field full"', 'class="field"')}</div>
      <div class="card"><h3>${ic('address-book')} ${T('Contact')}</h3><div class="form">${f('name', 'Full name *', { v: profile.name })}${f('phone', 'Phone number *', { v: profile.phone })}${f('email', 'Email', { v: profile.email, type: 'email' })}${f('address', 'Address')}</div></div>
      <div class="row"><button class="btn pri" id="sendReq" data-act="sendReq">${ic('send')} ${T('Send request')}</button><button class="btn" data-act="back">${T('Back')}</button></div>`;
  },
  services() {
    return `<div class="grid g3">${SERVICES.map((x, i) => `<div class="card click" data-act="svc" data-arg="${i}"><span class="ico tile" style="font-size:34px;color:var(--al);margin-bottom:12px">${ic(SVC_ICONS[i % 3])}</span><h3 style="margin-bottom:8px">${T(x[0])}</h3><p class="muted">${esc(x[1].split('\n')[0].slice(0, 130))}\u2026</p><p class="sub" style="margin-top:14px">${T('Click for full details')} ${ic(LANG === 2 ? 'arrow-left' : 'arrow-right')}</p></div>`).join('')}</div>`;
  },
  service(i) {
    const x = SERVICES[i]; let out = '', ul = false; const close = () => { if (ul) { out += '</ul>'; ul = false; } };
    x[1].split('\n').forEach(l => {
      if (l.startsWith('#')) { close(); out += `<h3>${esc(l.slice(1))}</h3>`; }
      else if (l.startsWith('-')) { if (!ul) { out += '<ul>'; ul = true; } const t = l.slice(1), k = t.indexOf(': '); out += k > 0 && k < 48 ? `<li><b>${esc(t.slice(0, k))}:</b> ${esc(t.slice(k + 2))}</li>` : `<li>${esc(t)}</li>`; }
      else { close(); if (l.trim()) out += `<p>${esc(l)}</p>`; }
    }); close();
    return `<div class="card doc"><div class="tile" style="margin-bottom:10px"><span class="ico">${ic(SVC_ICONS[i % 3])}</span><h2>${T(x[0])}</h2></div>${out}<button class="btn pri" data-act="go" data-arg="new" style="margin-top:12px">${ic('send')} ${T('Request this service')}</button></div>`;
  },
  work() {
    return WORK.map((g, i) => `<div class="sec">${ic('folder')} ${T('Client ')}${String.fromCharCode(65 + i)}</div><div class="gal">${g.map(u => /\.mp4$/.test(u)
      ? `<div class="im" data-act="zoom" data-url="${esc(u)}" data-video="1"><video src="${esc(u)}#t=0.5" preload="metadata" muted></video><div class="play">${ic('player-play-filled')}</div></div>`
      : `<div class="im" data-act="zoom" data-url="${esc(u)}"><img src="${esc(u)}" loading="lazy" alt=""></div>`).join('')}</div>`).join('');
  },
  videos() { return { html: `<div id="vids" class="grid ga"><div class="skel"></div><div class="skel"></div><div class="skel"></div></div><div><button class="btn pri" data-act="open" data-url="${YT}">${ic('brand-youtube')} ${T('Open our YouTube channel')}</button></div>`, after: () => fillVideos('vids', 6, true) }; },
  contact() {
    return `<p class="muted">${T("We're here to help with all your tech needs.")}</p><div class="grid ga">${CONTACT.map(c => `<div class="card click tile" data-act="open" data-url="${c[2]}"><span class="ico">${ic(c[0])}</span><b>${esc(c[1])}</b></div>`).join('')}</div>`;
  },
  account() {
    return `<div class="card row" style="gap:20px">${avatar(96)}<div class="grow"><h2>${esc(profile.name || profile.email)}</h2><p class="muted">${esc(profile.email)}</p>
        <div class="row" style="margin-top:12px"><label class="btn sm" for="pic">${ic('camera')} ${T('Change profile picture')}</label><input id="pic" type="file" accept="image/*" hidden></div></div>
        <button class="btn bad" data-act="logout">${ic('logout')} ${T('Log out')}</button></div>
      <div class="grid g2"><div class="card"><h3>${ic('user')} ${T('Profile')}</h3><div class="stack"><div class="field"><label>${T('Full name')}</label><input id="pname" value="${esc(profile.name)}"></div>
        <div class="field"><label>${T('Phone')}</label><input id="pphone" value="${esc(profile.phone)}"></div><div><button class="btn pri" data-act="saveProfile">${ic('device-floppy')} ${T('Save profile')}</button></div></div></div>
      <div class="card"><h3>${ic('lock')} ${T('Password')}</h3><div class="stack"><div class="field"><label>${T('New password (8+ characters)')}</label><input id="np" type="password" autocomplete="new-password"></div>
        <div><button class="btn" data-act="savePass">${ic('key')} ${T('Change password')}</button></div></div></div></div>`;
  },
  settings() {
    return `<div class="grid g2"><div class="card"><h3>${ic('world')} ${T('Language')}</h3><div class="chips">${LANGS.map((n, i) => `<button class="chip ${LANG === i ? 'on' : ''}" data-act="setlang" data-arg="${i}">${n}</button>`).join('')}</div></div>
      <div class="card"><h3>${ic('palette')} ${T('Theme')}</h3><div class="chips"><button class="chip ${LIGHT ? '' : 'on'}" data-act="settheme" data-arg="0">${ic('moon')} ${T('Dark')}</button><button class="chip ${LIGHT ? 'on' : ''}" data-act="settheme" data-arg="1">${ic('sun')} ${T('Bright')}</button></div></div>
      <div class="card"><h3>${ic('bell')} ${T('Notifications')}</h3><label class="switch"><span>${T('Desktop notifications when a request changes')}</span><input type="checkbox" data-act="notif" ${store.get('notif', true) ? 'checked' : ''}></label></div>
      <div class="card"><h3>${ic('download')} ${T('Check for updates')}</h3><p class="muted" style="margin-bottom:12px">${T('Version')}: ${esc(DESKTOP.version)}</p><div class="row wrap"><button class="btn" data-act="update">${ic('refresh')} ${T('Check for updates')}</button><button class="btn" data-act="share">${ic('share-3')} ${T('Share this app')}</button></div></div></div>`;
  },
  about() {
    return `<div class="card"><div class="tile" style="margin-bottom:14px">${LOGO}<h2>DH TechPro</h2></div><p style="font-size:1.05rem">${T('DH TechPro helps you request computer repairs, follow their progress and reach our team.')}</p>
      <dl class="kv" style="margin-top:18px"><dt>${T('Developer')}</dt><dd>Abderrahmen Benali</dd><dt>${T('Version')}</dt><dd>${esc(DESKTOP.version)} (${esc(DESKTOP.platform === 'win32' ? 'Windows' : 'Linux')})</dd></dl></div>
      <div class="row wrap"><button class="btn pri" data-act="open" data-url="${SITE}">${ic('world-www')} ${T('Visit our website')}</button><button class="btn" data-act="open" data-url="${KOFI}">${ic('coffee')} Ko-fi</button>
        <button class="btn" data-act="share">${ic('share-3')} ${T('Share this app')}</button><button class="btn" data-act="update">${ic('refresh')} ${T('Check for updates')}</button></div>`;
  },
  bug() { return report('bug'); }, feedback() { return report('feedback'); },
};
function report(kind) {
  return `<div class="card"><h3>${ic(kind === 'bug' ? 'bug' : 'message-2')} ${T(kind === 'bug' ? 'Report a bug' : 'Feedback')}</h3><div class="stack"><div class="field"><label>${T('Write your message')}</label><textarea id="msg" style="min-height:180px"></textarea></div>
    <div><button class="btn pri" data-act="report" data-arg="${kind}">${ic('send')} ${T('Send')}</button></div></div></div>`;
}

// ---------- actions ----------
function fillReqs() {
  const q = S.q.toLowerCase(), box = document.getElementById('reqList'); if (!box) return;
  const a = (S.list || []).filter(o => (S.f === 'All' || (S.f === 'Active' ? !DONE.includes(o.status) : o.status === 'Delivered')) && (!q || (o.ticket_number + ' ' + o.problem_description + ' ' + o.status).toLowerCase().includes(q)));
  box.innerHTML = a.length ? a.map(reqCard).join('') : `<div class="empty" style="grid-column:1/-1">${ic('inbox')}<p>${T(S.list && S.list.length ? 'No requests match.' : 'No requests yet.')}</p></div>`;
}
ACT.filter = el => { S.f = el.dataset.arg; $$('.chip').forEach(c => c.classList.toggle('on', c === el)); fillReqs(); };
document.addEventListener('input', e => { if (e.target.id === 'q') { S.q = e.target.value; fillReqs(); } });
ACT.sendReq = el => {
  if (!val('type') || !val('name').trim() || !val('phone').trim() || !val('problem').trim()) return toast('Fill in the fields marked *', 'bad');
  const notes = '--- Device ---\nDevice: ' + val('type') + '\nBrand: ' + (val('brand').trim() || 'Unknown') + '\nModel: ' + val('model') + '\nOS: ' + val('os') + '\n--- Contact ---\nName: ' + val('name') + '\nPhone: ' + val('phone') + '\nEmail: ' + val('email') + '\nAddress: ' + val('address');
  attempt(() => http('POST', '/rest/v1/service_requests', { client_id: profile.id, client_phone: val('phone'), problem_description: val('problem'), priority: 'Normal', customer_notes: notes })
    .then(() => { toast('Request sent. Check your email and spam folder.'); go('requests'); }), el);
};
ACT.zoom = el => modal(el.dataset.video ? `<video src="${esc(el.dataset.url)}" controls autoplay></video>` : `<img src="${esc(el.dataset.url)}" alt="">`, 'wide');
ACT.setlang = el => setLang(Number(el.dataset.arg));
ACT.settheme = el => { LIGHT = el.dataset.arg === '1'; store.set('light', LIGHT); applyUi(); redraw(); };
ACT.notif = el => { store.set('notif', el.checked); if (el.checked) desktopNotify('DH TechPro', tr('Desktop notifications when a request changes')); };
ACT.saveProfile = el => attempt(() => http('PUT', '/auth/v1/user', { data: { full_name: val('pname'), phone: val('pphone') } }).then(() => { profile.name = val('pname'); profile.phone = val('pphone'); store.set('profile', profile); toast('Saved'); draw(); }), el);
ACT.savePass = el => { const p = val('np'); if (p.length < 8) return toast('Use at least 8 characters', 'bad'); attempt(() => http('PUT', '/auth/v1/user', { password: p }).then(() => { $('#np').value = ''; toast('Password changed'); }), el); };
ACT.report = el => {
  if (val('msg').trim().length < 5) return toast('Please add a few details', 'bad');
  attempt(() => http('POST', '/rest/v1/bug_reports', { user_id: profile.id, kind: el.dataset.arg, message: val('msg'), device: 'Desktop (' + DESKTOP.platform + '), app ' + DESKTOP.version }).then(() => { toast('Thank you. Message sent.'); go('home'); }), el);
};
document.addEventListener('change', e => {
  if (e.target.id !== 'pic' || !e.target.files[0]) return;
  const img = new Image(), url = URL.createObjectURL(e.target.files[0]);
  img.onload = () => { const c = document.createElement('canvas'), k = Math.min(1, 256 / Math.min(img.width, img.height)); c.width = 256; c.height = 256;
    const w = img.width * Math.max(k, 256 / Math.min(img.width, img.height)), h = img.height * Math.max(k, 256 / Math.min(img.width, img.height));
    c.getContext('2d').drawImage(img, (256 - w) / 2, (256 - h) / 2, w, h); store.set('photo_' + profile.id, c.toDataURL('image/jpeg', .85)); URL.revokeObjectURL(url); draw(); };
  img.onerror = () => toast('Could not use that picture', 'bad'); img.src = url;
});

// ---------- desktop notifications when a status changes ----------
function startPoll() {
  clearInterval(pollTimer); known = null;
  const tick = async () => {
    try {
      const a = await http('GET', '/rest/v1/service_requests?select=id,status,ticket_number'), now = {};
      a.forEach(x => now[x.id] = x);
      if (known) a.forEach(x => { const k = known[x.id]; if (k && k.status !== x.status) desktopNotify(x.ticket_number, tr('Status') + ': ' + tr(x.status)); });
      known = now;
    } catch (e) {}
  };
  tick(); pollTimer = setInterval(tick, 30000);
}
