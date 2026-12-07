---
trigger: always_on
---

# Render MCP and Skills Rule

## Core Directive
When working on Render deployments, service status, logs, environment configuration, debugging failed deploys, or infrastructure changes:
1. Use the `render` MCP server tools (`list_services`, `get_service`, `list_deploys`, `get_deploy`, `list_logs`, `trigger_deploy`, etc.) whenever Render platform inspection or action is needed.
2. Read and follow the relevant Render skills (`render-deploy`, `render-debug`, `render-monitor`, `render-blueprints`, `render-docker`, `render-mcp`, etc.) before performing Render operations.
3. Only invoke Render MCP tools and Render skills when needed for Render-related tasks; do not run them unnecessarily for unrelated local code edits.
