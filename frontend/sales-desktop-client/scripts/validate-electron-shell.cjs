const fs = require('node:fs')
const path = require('node:path')
const childProcess = require('node:child_process')

const root = path.resolve(__dirname, '..')
const requiredFiles = [
  'electron/main.cjs',
  'electron/preload.cjs',
  'renderer/offline.html'
]

for (const file of requiredFiles) {
  const absolutePath = path.join(root, file)
  if (!fs.existsSync(absolutePath)) {
    throw new Error(`Missing required Electron shell file: ${file}`)
  }
}

for (const file of ['electron/main.cjs', 'electron/preload.cjs', 'scripts/validate-electron-shell.cjs']) {
  childProcess.execFileSync(process.execPath, ['--check', path.join(root, file)], {
    stdio: 'inherit'
  })
}

console.log('Electron shell validation passed.')
