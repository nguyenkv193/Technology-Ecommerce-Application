# TechStore E2E

Start TechStore at http://localhost:3000. From the e2e directory run:

    npm ci
    npx playwright install chromium --only-shell
    npm test
    npm run report

Run just one project with npm test -- --project=mobile or --project=desktop.
Tests are in tests/. Plans live in ../specs/. Keep failure traces, screenshots,
videos and reports local because they may contain session data.

From the repository root, install the workspace skill and Codex agents on a new machine:

    npx --prefix e2e playwright-cli install --skills=agents
    npx --prefix e2e playwright init-agents --loop=codex -c e2e/playwright.config.ts --project desktop

In the generated .codex/agents/playwright_test_*.toml use the following server
settings with the repository root as working directory, retaining enabled_tools:

    command = "node"
    args = ["e2e/node_modules/@playwright/test/cli.js", "run-test-mcp-server", "--headless", "-c", "e2e/playwright.config.ts"]

In the healer instructions replace the default fixme fallback with reporting
unresolved failures without skipping tests or weakening assertions.

## Video reports

From e2e, run npm run test:video and then npm run report:video.
Open a test result and select Video. This separate report keeps recordings
even for passing tests with pages. The default npm test and npm run report
keep only failure videos. Each mode overwrites its own previous run.
