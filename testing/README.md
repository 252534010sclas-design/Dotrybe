# Dotrybe Testing, Automation, Security & Performance Framework

## Structure
* `mobile/` — Appium Android Page Objects, configs, and test scripts (`MOB-001..MOB-300`)
* `website/` — Playwright E2E tests, Page Objects, and HTML/JSON/JUnit reporters (`WEB-001..WEB-300`)
* `security/` — Static security scanner + OWASP ZAP baseline config (`SEC-001..SEC-300`)
* `performance/` — k6 staged load/stress profiles (`PERF-001..PERF-300`)
* `test-cases/Complete_Software_Testing_Suite.xlsx` — 1,200 unique test cases + formula-driven Summary Dashboard

## Commands
```powershell
cd testing
npm install
npm run generate:excel   # Regenerate Complete_Software_Testing_Suite.xlsx
npm run test:security    # Run static security scan -> security/reports/static-security-report.json
npm run test:web         # Run Playwright tests (requires web-app running on WEB_BASE_URL)
```

## GitHub Actions Workflows
* `.github/workflows/mobile-testing.yml`
* `.github/workflows/website-testing.yml`
* `.github/workflows/security-testing.yml`
* `.github/workflows/performance-testing.yml`
