// История версий для сайта и настольной программы (скилл whats-new). Печатает changelog.json:
// {"entries": [{"pr", "date", "site", "desktop", "notes": {"ru": [...], "en": [...]}}]}, новые сверху.
// Пункты — из разделов «## Что нового» / «## What's new» описаний влитых PR, для старых PR — из
// changelog/archive.json. Версии — номера запусков deploy.yml (site) и desktop.yml (desktop) на merge-коммите.
// Нужен gh с GH_TOKEN (права: pull-requests и actions на чтение).
import { execFileSync } from "node:child_process";
import { readFileSync } from "node:fs";
import { pathToFileURL } from "node:url";

/** Заголовок раздела в описании PR → язык интерфейса (AppLanguage.tag). */
const HEADINGS = { "что нового": "ru", "what's new": "en" };
const ARCHIVE = new URL("../../changelog/archive.json", import.meta.url);

const gh = (...args) => JSON.parse(execFileSync("gh", args, { encoding: "utf8", maxBuffer: 64 << 20 }));

/** merge-коммит → версия `1.0.<номер запуска>`; перезапуск того же коммита не меняет первую версию. */
function versionsOf(workflow) {
  const first = new Map();
  for (const run of gh("run", "list", "--workflow", workflow, "--limit", "1000", "--json", "number,headSha")) {
    first.set(run.headSha, Math.min(first.get(run.headSha) ?? Infinity, run.number));
  }
  return (sha) => (first.has(sha) ? `1.0.${first.get(sha)}` : null);
}

/** Пункты под заголовками из HEADINGS; `null`, если ни одного такого заголовка нет. */
export function notesFromBody(body) {
  const notes = {};
  let language = null;
  for (const line of (body ?? "").split(/\r?\n/)) {
    const text = line.trim();
    const heading = text.match(/^#{1,6}\s+(.*)$/);
    if (heading) {
      language = HEADINGS[heading[1].trim().toLowerCase().replace(/[’`]/g, "'")] ?? null;
      if (language) notes[language] ??= [];
    } else if (language && /^[-*]\s+/.test(text)) {
      notes[language].push(text.replace(/^[-*]\s+/, ""));
    }
  }
  return Object.keys(notes).length ? notes : null;
}

function main() {
  const archive = JSON.parse(readFileSync(ARCHIVE, "utf8"));
  const site = versionsOf("deploy.yml");
  const desktop = versionsOf("desktop.yml");
  const prs = gh("pr", "list", "--state", "merged", "--base", "main", "--limit", "1000",
    "--json", "number,title,body,mergedAt,mergeCommit");
  const entries = prs
    .map((pr) => ({
      pr: pr.number,
      date: pr.mergedAt.slice(0, 10),
      site: site(pr.mergeCommit?.oid),
      desktop: desktop(pr.mergeCommit?.oid),
      notes: archive[pr.number] ?? notesFromBody(pr.body) ?? { en: [pr.title] },
    }))
    .filter((entry) => Object.values(entry.notes).some((list) => list.length))
    .sort((a, b) => b.pr - a.pr);
  process.stdout.write(JSON.stringify({ entries }));
}

if (import.meta.url === pathToFileURL(process.argv[1]).href) main();
