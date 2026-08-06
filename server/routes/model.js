const fs = require('fs')
const path = require('path')
const multer = require('multer')

module.exports = function(app, STORAGE_DIR) {
  const upload = multer({ dest: path.join(STORAGE_DIR, 'models') })

  // Upload model artifact and mark as active
  app.post('/api/model/upload', upload.single('model'), (req, res) => {
    if (!req.file) return res.status(400).json({ error: 'model file required' })
    const modelsDir = path.join(STORAGE_DIR, 'models')
    if (!fs.existsSync(modelsDir)) fs.mkdirSync(modelsDir, { recursive: true })
    const dest = path.join(modelsDir, req.file.filename + '_' + req.file.originalname)
    fs.renameSync(req.file.path, dest)
    // update current model pointer
    const pointer = { path: dest, uploadedAt: Date.now(), originalName: req.file.originalname }
    fs.writeFileSync(path.join(STORAGE_DIR, 'current_model.json'), JSON.stringify(pointer, null, 2))
    res.json({ ok: true, model: pointer })
  })

  // Get current model
  app.get('/api/model/current', (req, res) => {
    const p = path.join(STORAGE_DIR, 'current_model.json')
    if (!fs.existsSync(p)) return res.status(404).json({ error: 'no model uploaded' })
    const content = fs.readFileSync(p, 'utf8')
    res.json(JSON.parse(content))
  })
}
