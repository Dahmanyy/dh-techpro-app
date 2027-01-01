const { app, BrowserWindow, ipcMain, shell, net, Notification, Menu } = require('electron');
const path = require('path');
const pkg = require('./package.json');
const SCHEME = 'dhtechpro', ICON = path.join(__dirname, 'icon.png');
app.setAppUserModelId(pkg.build.appId);
if (!app.requestSingleInstanceLock()) app.quit();
let win;
const linkIn = argv => argv.find(a => a.startsWith(SCHEME + '://'));
const sendLink = u => { if (win && u) win.webContents.send('auth-link', u); };

if (pkg.dhKind === 'customer') {
  if (process.defaultApp && process.argv.length >= 2) app.setAsDefaultProtocolClient(SCHEME, process.execPath, [path.resolve(process.argv[1])]);
  else app.setAsDefaultProtocolClient(SCHEME);
}
app.on('second-instance', (e, argv) => { if (win) { if (win.isMinimized()) win.restore(); win.focus(); } sendLink(linkIn(argv)); });
app.on('open-url', (e, u) => { e.preventDefault(); sendLink(u); });

function create() {
  win = new BrowserWindow({
    width: 1240, height: 800, minWidth: 880, minHeight: 600, backgroundColor: '#000000', title: pkg.build.productName, icon: ICON, autoHideMenuBar: true,
    webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, nodeIntegration: false, sandbox: true },
  });
  win.loadFile('index.html');
  win.webContents.setWindowOpenHandler(({ url }) => { if (/^(https?|mailto|tel):/.test(url)) shell.openExternal(url); return { action: 'deny' }; });
  win.webContents.on('will-navigate', (e, url) => { if (!url.startsWith('file:')) { e.preventDefault(); if (/^(https?|mailto|tel):/.test(url)) shell.openExternal(url); } });
  win.webContents.once('did-finish-load', () => sendLink(linkIn(process.argv)));
}
app.whenReady().then(() => { Menu.setApplicationMenu(null); create(); app.on('activate', () => { if (!BrowserWindow.getAllWindows().length) create(); }); });
app.on('window-all-closed', () => app.quit());

ipcMain.on('open', (e, url) => { if (/^(https?|mailto|tel):/.test(String(url))) shell.openExternal(String(url)); });
ipcMain.on('version', e => { e.returnValue = app.getVersion(); });
ipcMain.on('notify', (e, title, body) => {
  if (!Notification.isSupported()) return;
  const n = new Notification({ title: String(title), body: String(body || ''), icon: ICON });
  n.on('click', () => { if (win) { if (win.isMinimized()) win.restore(); win.focus(); } }); n.show();
});
// only the YouTube pages the app needs; the page itself cannot fetch them (CORS)
ipcMain.handle('fetch-text', async (e, url) => {
  const u = new URL(String(url));
  if (u.protocol !== 'https:' || !['www.youtube.com', 'youtube.com'].includes(u.hostname)) throw new Error('blocked');
  const r = await net.fetch(u.href, { headers: { Cookie: 'SOCS=CAI', 'Accept-Language': 'en', 'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126 Safari/537.36' } });
  return r.text();
});
