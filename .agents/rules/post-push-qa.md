---
trigger: always_on
---

# Post-Push QA Rule

## Core Directive
After every `git push` to the remote repository:
1. Wait 1 minute (60 seconds) using the `schedule` tool (`DurationSeconds: 60`) before starting QA so the deployment pipeline has time to update.
2. Perform end-to-end QA using the `playwright` MCP server (`browser_navigate`, `browser_snapshot`, `browser_click`, `browser_fill_form`, `browser_console_messages`, `browser_network_requests`, etc.).

## QA Checklist
- Open the target site URL (the deployed Render URL if configured/known, otherwise `http://localhost:8080/`) in Playwright.
- Verify the login page loads cleanly with no console errors or failed network requests.
- Verify the `Lab Solutions` link opens `/solutions.html` and renders all sections and collapsible spoilers properly.
- Sign in with a demo account (e.g. `jdoe`) and verify core views (Employee Directory, Payroll & Compensation, Announcements & Support) load and function as expected.
- Verify any newly added or modified features from the latest commit work end-to-end.
- Report any UI, console, or network issues found during QA immediately.
