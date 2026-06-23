const { contextBridge, ipcRenderer } = require('electron')

contextBridge.exposeInMainWorld('xjSpmDesktop', {
  getConfig: () => ipcRenderer.invoke('desktop:get-config')
})
