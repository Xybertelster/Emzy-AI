// EMZY Server - index.js (broadcast route added)

const express = require('express')
const bodyParser = require('body-parser')
const fs = require('fs')
const path = require('path')
const { v4: uuidv4 } = require('uuid')
const multer = require('multer')

const qroqAdapter = require('./adapters/qroq')

const app = express()
const PORT = process.env.PORT || 3000
const STORAGE_DIR = process.env.STORAGE_DIR || path.join(__dirname, 'storage')

if (!fs.existsSync(STORAGE_DIR)) fs.mkdirSync(STORAGE_DIR, { recursive: true })

app.use(bodyParser.json({ limit: '100mb' }))
app.use(bodyParser.urlencoded({ extended: true }))
const upload = multer({ dest: path.join(STORAGE_DIR, 'uploads') })
const bots = {} // in-memory bots map for scaffold
const tasks = {}

// Simple middleware to read x-emzy-key or x-qroq-key header (AI key placeholders)
app.use((req, res, next) => {
  req.emzyKey = req.header('x-emzy-key') || process.env.EMZY_API_KEY || null
  req.qroqKey = req.header('x-qroq-key') || process.env.QROQ_API_KEY || null
  next()
})

// Health
app.get('/api/health', (req, res) => res.json({ ok: true, ts: Date.now() }))

// Create/list bots (scaffold placeholder)
app.get('/api/bots', (req, res) => {
  res.json(Object.values(bots))
})

app.post('/api/bots', (req, res) => {
  const id = uuidv4()
  const bot = { id, name: req.body.name || `bot-${id.slice(0,6)}`, status: 'stopped', createdAt: Date.now() }
  bots[id] = bot
  res.json(bot)
})

app.post('/api/bots/:id/start', (req, res) => {
  const id = req.params.id
  if (!bots[id]) return res.status(404).json({ error: 'bot not found' })
  bots[id].status = 'running'
  res.json({ ok: true, bot: bots[id] })
})

app.post('/api/bots/:id/stop', (req, res) => {
  const id = req.params.id
  if (!bots[id]) return res.status(404).json({ error: 'bot not found' })
  bots[id].status = 'stopped'
  res.json({ ok: true, bot: bots[id] })
})

app.get('/api/bots/:id/status', (req, res) => {
  const id = req.params.id
  if (!bots[id]) return res.status(404).json({ error: 'bot not found' })
  res.json({ status: bots[id].status })
})

// Deploy a code bundle (JSON body or uploaded file)
app.post('/api/bundles', upload.single('bundle'), async (req, res) => {
  try {
    const id = uuidv4()
    let content = null
    if (req.file) {
      const data = fs.readFileSync(req.file.path)
      content = data.toString('utf8')
    } else if (req.body && Object.keys(req.body).length) {
      // Accept raw JSON body or a field 'bundle'
      content = req.body.bundle ? req.body.bundle : JSON.stringify(req.body)
    }
    if (!content) return res.status(400).json({ error: 'no bundle provided' })
    const filePath = path.join(STORAGE_DIR, `${id}.json`)
    fs.writeFileSync(filePath, content)
    // register a fake deploy task
    const taskId = uuidv4()
    tasks[taskId] = { id: taskId, type: 'deploy', bundleId: id, status: 'completed', createdAt: Date.now() }
    res.json({ ok: true, bundleId: id, taskId })
  } catch (e) {
    console.error(e)
    res.status(500).json({ error: e.message })
  }
})

// Simple endpoint to deploy bundle to a bot (hot-reload simulation)
app.post('/api/bots/:id/deploy', (req, res) => {
  const id = req.params.id
  if (!bots[id]) return res.status(404).json({ error: 'bot not found' })
  const bundle = req.body.bundle || req.body || null
  if (!bundle) return res.status(400).json({ error: 'bundle required' })
  // Save bundle for the bot
  const dir = path.join(STORAGE_DIR, 'bots', id)
  if (!fs.existsSync(dir)) fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(path.join(dir, 'bundle.json'), JSON.stringify(bundle))
  bots[id].lastDeploy = Date.now()
  res.json({ ok: true, bot: bots[id] })
})

// Broadcast endpoint - send a message to selected bots (simulated)
app.post('/api/broadcast', (req, res) => {
  const message = req.body.message
  if (!message) return res.status(400).json({ error: 'message required' })
  const targetBots = req.body.bots && Array.isArray(req.body.bots) && req.body.bots.length ? req.body.bots : Object.keys(bots)
  const channel = req.body.channel || null
  const results = []
  targetBots.forEach(bid => {
    if (!bots[bid]) {
      results.push({ bot: bid, status: 'not_found' })
      return
    }
    // Simulate dispatch: write to a per-bot log in storage
    const logDir = path.join(STORAGE_DIR, 'logs')
    if (!fs.existsSync(logDir)) fs.mkdirSync(logDir, { recursive: true })
    const entry = { ts: Date.now(), bot: bid, message, channel }
    const fname = path.join(logDir, `${bid}.log`)
    fs.appendFileSync(fname, JSON.stringify(entry) + '\n')
    results.push({ bot: bid, status: 'queued' })
  })
  res.json({ ok: true, results })
})

// Tasks: download or gitclone placeholders
app.post('/api/tasks/download', (req, res) => {
  const url = req.body.url
  if (!url) return res.status(400).json({ error: 'url required' })
  const taskId = uuidv4()
  tasks[taskId] = { id: taskId, type: 'download', url, status: 'queued', createdAt: Date.now() }
  // Simulate completion
  setTimeout(() => { tasks[taskId].status = 'completed'; tasks[taskId].result = { file: `/storage/${taskId}.bin` } }, 2000)
  res.json({ ok: true, taskId })
})

app.post('/api/tasks/gitclone', (req, res) => {
  const repo = req.body.repo
  if (!repo) return res.status(400).json({ error: 'repo required' })
  const taskId = uuidv4()
  tasks[taskId] = { id: taskId, type: 'gitclone', repo, status: 'queued', createdAt: Date.now() }
  setTimeout(() => { tasks[taskId].status = 'completed'; tasks[taskId].result = { path: `/storage/repos/${taskId}` } }, 2000)
  res.json({ ok: true, taskId })
})

app.get('/api/tasks/:id', (req, res) => {
  const id = req.params.id
  if (!tasks[id]) return res.status(404).json({ error: 'task not found' })
  res.json(tasks[id])
})

// Logs placeholder
app.get('/api/logs/:id', (req, res) => {
  const id = req.params.id
  // Return a fake log for now
  res.type('text/plain').send(`Log for ${id}\n[${new Date().toISOString()}] placeholder log entry`)
})

// Qroq adapter test route
app.post('/api/qroq/chat', async (req, res) => {
  const prompt = req.body.prompt || ''
  const apiKey = req.qroqKey
  try {
    const reply = await qroqAdapter.callQroq(apiKey, prompt)
    res.json({ reply: reply.text, echo: prompt })
  } catch (e) {
    res.status(500).json({ error: e.message })
  }
})

app.listen(PORT, () => console.log(`EMZY server scaffold listening on ${PORT}`))
