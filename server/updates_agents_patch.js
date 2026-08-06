// server/index.js additions: updates and agents endpoints

// -- below existing routes in server/index.js add the following handlers --

// Simple updates endpoint: returns latest APK/bundle info if present in storage/updates.json
app.get('/api/updates/latest', (req, res) => {
  const updatesFile = path.join(STORAGE_DIR, 'updates.json')
  if (!fs.existsSync(updatesFile)) return res.status(404).json({ error: 'no updates' })
  const content = JSON.parse(fs.readFileSync(updatesFile, 'utf8'))
  res.json(content)
})

// Upload update manifest (admin puts an updates.json with urls for apk and bundles)
app.post('/api/updates/upload', upload.single('manifest'), (req, res) => {
  try {
    if (!req.file) return res.status(400).json({ error: 'manifest file required' })
    const dest = path.join(STORAGE_DIR, 'updates.json')
    fs.renameSync(req.file.path, dest)
    res.json({ ok: true })
  } catch (e) { res.status(500).json({ error: e.message }) }
})

// Agents: simple agent control and training trigger
const AGENTS_DIR = path.join(STORAGE_DIR, 'agents')
if (!fs.existsSync(AGENTS_DIR)) fs.mkdirSync(AGENTS_DIR, { recursive: true })

// initialize 5 agents
for (let i = 1; i <= 5; i++) {
  const aid = `agent-${i}`
  const f = path.join(AGENTS_DIR, aid + '.json')
  if (!fs.existsSync(f)) fs.writeFileSync(f, JSON.stringify({ id: aid, status: 'idle', memory: [] }, null, 2))
}

app.post('/api/agents/:id/train', (req, res) => {
  const id = req.params.id
  const payload = req.body.payload
  if (!payload) return res.status(400).json({ error: 'payload required' })
  const f = path.join(AGENTS_DIR, id + '.json')
  if (!fs.existsSync(f)) return res.status(404).json({ error: 'agent not found' })
  const obj = JSON.parse(fs.readFileSync(f, 'utf8'))
  obj.status = 'training'
  obj.memory.push({ ts: Date.now(), payload })
  fs.writeFileSync(f, JSON.stringify(obj, null, 2))
  // simulate async training job
  setTimeout(() => { obj.status = 'idle'; fs.writeFileSync(f, JSON.stringify(obj, null, 2)) }, 3000)
  res.json({ ok: true, agent: obj })
})

app.get('/api/agents/:id', (req, res) => {
  const id = req.params.id
  const f = path.join(AGENTS_DIR, id + '.json')
  if (!fs.existsSync(f)) return res.status(404).json({ error: 'agent not found' })
  const obj = JSON.parse(fs.readFileSync(f, 'utf8'))
  res.json(obj)
})

// automatic updater: when an agent or admin uploads updates.json, workers can auto-dispatch; the scaffold stores manifest only

