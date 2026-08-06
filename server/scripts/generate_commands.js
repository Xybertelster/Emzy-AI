// generates a large set of command stubs and writes them to server/seed_commands.json and copies to android-client assets
const fs = require('fs');
const path = require('path');

const OUT_SERVER = path.join(__dirname, '..', 'seed_commands.json');
const OUT_ANDROID = path.join(__dirname, '..', '..', 'android-client', 'app', 'src', 'main', 'assets', 'commands_seed.json');

const N = parseInt(process.argv[2] || '600', 10);
const commands = [];
for (let i = 1; i <= N; i++) {
  commands.push({
    id: `cmd_${i}`,
    name: `command_${i}`,
    description: `Auto-generated command stub #${i}`,
    enabled: i <= 300, // enable first 300 by default
    category: (i % 10 === 0) ? 'utility' : 'misc',
    example: `!command_${i} args...`,
    handler: `// handler for command_${i}\n// paste your implementation here\nfunction handler(ctx) { return { reply: 'Executed command_${i}' } }`
  });
}

fs.writeFileSync(OUT_SERVER, JSON.stringify(commands, null, 2));
try { fs.mkdirSync(path.dirname(OUT_ANDROID), { recursive: true }) } catch(e) {}
fs.writeFileSync(OUT_ANDROID, JSON.stringify(commands, null, 2));
console.log(`Wrote ${N} command stubs to ${OUT_SERVER} and ${OUT_ANDROID}`);
