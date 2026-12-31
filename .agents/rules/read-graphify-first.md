---
trigger: always_on
description: Always read Graphify knowledge graph before exploring or editing code to save tokens
---

# Read Graphify First (Token-Saving Rule)

Before scanning directories, grepping broadly, or reading multiple source files for any coding, debugging, refactoring, or architecture task:

1. **Read `graphify-out/GRAPH_REPORT.md` first** to locate the exact hub modules, file paths, exports, and dependencies relevant to the task.
2. **Use `graphify-out/graph.json`** (or connected Graphify MCP tools when available) to trace imports/dependents instead of reading unrelated files.
3. **Open only the targeted source files** identified from the graph before editing.
4. **Refresh the graph** after adding, renaming, or removing modules by running:
   ```bash
   node .agents/skills/graphify/build-graph.mjs
   ```
5. If `graphify-out/GRAPH_REPORT.md` is missing or stale compared to recent edits, rebuild it first with the command above.
