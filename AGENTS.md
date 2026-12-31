# ALPS Agent Instructions

## Read Graphify First (Save Tokens)
- Before searching or reading raw source files for any coding, debugging, or architecture task, read `graphify-out/GRAPH_REPORT.md` first to pinpoint exact modules, exports, and hub dependencies.
- Open only the specific files needed for the task.
- After adding, removing, or moving source files, refresh the knowledge graph with:
  ```bash
  node .agents/skills/graphify/build-graph.mjs
  ```
