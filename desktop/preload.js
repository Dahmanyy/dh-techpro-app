const { contextBridge, ipcRenderer } = require('electron');
contextBridge.exposeInMainWorld('desktop', {
  open: u => ipcRenderer.send('open', u),
  text: u => ipcRenderer.invoke('fetch-text', u),
  notify: (t, b) => ipcRenderer.send('notify', t, b),
  version: ipcRenderer.sendSync('version'),
  platform: process.platform,
  onAuthLink: cb => ipcRenderer.on('auth-link', (e, u) => cb(u)),
});
