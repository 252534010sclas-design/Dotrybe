import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const REPO_ROOT = path.resolve(__dirname, '..', '..', '..');
const REPORT_JSON = path.join(__dirname, '..', 'reports', 'static-security-report.json');

const RULES = [
  { id: 'SEC-CORS-01', severity: 'Medium', pattern: /allow_origins\s*=\s*\[\s*["']\*["']\s*\]|Access-Control-Allow-Origin:\s*\*/i, desc: 'Wildcard CORS origin (*)' },
  { id: 'SEC-SSL-01', severity: 'High', pattern: /CURLOPT_SSL_VERIFYPEER\s*,\s*false/i, desc: 'cURL SSL certificate verification disabled' },
  { id: 'SEC-SECRET-01', severity: 'High', pattern: /Dotrybe@07/, desc: 'Default DB password literal present in source' },
  { id: 'SEC-KEY-01', severity: 'Critical', pattern: /AIza[0-9A-Za-z\-_]{35}|sk-[0-9A-Za-z]{20,}/, desc: 'Potential hardcoded cloud API key' },
];

function walk(dir, exts, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (['node_modules', '.git', 'dist', 'build', '.gradle', 'venv', '__pycache__'].includes(entry.name)) continue;
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) walk(full, exts, out);
    else if (exts.some((e) => entry.name.endsWith(e))) out.push(full);
  }
  return out;
}

const targets = [
  ...walk(path.join(REPO_ROOT, 'web-app', 'src'), ['.ts', '.tsx']),
  ...walk(path.join(REPO_ROOT, 'Dotrybe', 'PHP_API'), ['.php']),
  ...walk(path.join(REPO_ROOT, 'Dotrybe', 'Python_AI_API'), ['.py']),
];

const findings = [];
for (const file of targets) {
  const lines = fs.readFileSync(file, 'utf8').split(/\r?\n/);
  lines.forEach((line, idx) => {
    for (const rule of RULES) {
      if (rule.pattern.test(line)) {
        findings.push({
          ruleId: rule.id,
          severity: rule.severity,
          description: rule.desc,
          file: path.relative(REPO_ROOT, file),
          line: idx + 1,
        });
      }
    }
  });
}

const report = {
  generatedAt: new Date().toISOString(),
  filesScanned: targets.length,
  totalFindings: findings.length,
  findings,
};

fs.writeFileSync(REPORT_JSON, JSON.stringify(report, null, 2));
console.log(`Static security scan complete: ${targets.length} files scanned, ${findings.length} finding(s). Report: ${REPORT_JSON}`);
