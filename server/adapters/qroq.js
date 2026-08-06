// Qroq adapter placeholder

const axios = require('axios')

async function callQroq(apiKey, prompt) {
  // Placeholder: in production call your Qroq AI endpoint. Example:
  // const res = await axios.post(process.env.QROQ_ENDPOINT || 'https://api.qroq.example/v1/chat', { prompt }, { headers: { 'Authorization': `Bearer ${apiKey}` } })
  // return res.data
  return { text: `Qroq simulated response to: ${prompt.slice(0,200)}` }
}

module.exports = { callQroq }
