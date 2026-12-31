---
name: playwright
description: >-
  Browser automation and end-to-end testing using Playwright MCP (@playwright/mcp)
  and @playwright/test. Use when verifying live web pages, UI flows, auth guards,
  console/network errors, or running E2E test suites.
---

# Playwright Skill

Use Playwright for live browser verification and automated E2E tests.

## MCP Server (`playwright`)
When Playwright MCP tools are loaded, prefer them to navigate, inspect DOM/accessibility snapshots, click, fill forms, and verify live UI state directly in Chromium.

## Running Workspace E2E Tests
From `frontend/`:
```bash
npm run test:e2e
```
Config: `frontend/playwright.config.ts`
Specs: `frontend/e2e/*.spec.ts`
Override target URL with `E2E_BASE_URL` (default: `http://localhost:5174`).
