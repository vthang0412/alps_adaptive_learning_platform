import fs from 'node:fs';
import path from 'node:path';

const roots = ['frontend/src', 'backend/src/main/java', 'ai-service/app', 'rag-service/app'];
const nodes = [];
const edges = [];

function walk(dir) {
  if (!fs.existsSync(dir)) return;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      walk(full);
    } else if (/\.(tsx?|java|py)$/.test(entry.name) && !/\.test\./.test(entry.name)) {
      const rel = full.split(path.sep).join('/');
      const src = fs.readFileSync(full, 'utf8');
      const exports = [...src.matchAll(/export\s+(?:const|function|interface|type|class)\s+(\w+)/g)].map((m) => m[1]);
      const imports = [...src.matchAll(/from\s+['"](\.[^'"]+)['"]/g)].map((m) => m[1]);
      nodes.push({ id: rel, group: rel.split('/')[0], lines: src.split(/\r?\n/).length, exports });
      for (const imp of imports) {
        const to = path.posix.normalize(path.posix.join(path.posix.dirname(rel), imp));
        edges.push({ from: rel, to, relation: 'IMPORTS', confidence: 'EXTRACTED' });
      }
    }
  }
}

roots.forEach(walk);
fs.mkdirSync('graphify-out', { recursive: true });
fs.writeFileSync('graphify-out/graph.json', JSON.stringify({ generatedAt: new Date().toISOString(), nodes, edges }, null, 2));

const byGroup = {};
for (const n of nodes) (byGroup[n.group] ||= []).push(n);
const inDeg = {};
for (const e of edges) inDeg[e.to] = (inDeg[e.to] || 0) + 1;
const hubs = Object.entries(inDeg).sort((a, b) => b[1] - a[1]).slice(0, 10);

let md = '# ALPS Knowledge Graph Report (Graphify-compatible)\n\n';
md += `- **Indexed source files**: ${nodes.length}\n- **Internal dependency edges**: ${edges.length}\n\n`;
md += '## Top Hub Modules (Most Imported)\n';
md += hubs.map(([k, v]) => `- \`${k}\` (${v} dependents)`).join('\n') + '\n\n';
for (const [group, list] of Object.entries(byGroup)) {
  md += `## Community: ${group} (${list.length} files)\n`;
  for (const n of list) {
    md += `- \`${n.id}\` (${n.lines} lines)${n.exports.length ? ` — exports: ${n.exports.slice(0, 6).join(', ')}` : ''}\n`;
  }
  md += '\n';
}
fs.writeFileSync('graphify-out/GRAPH_REPORT.md', md);
console.log(`Built graphify-out/: ${nodes.length} nodes, ${edges.length} edges`);
