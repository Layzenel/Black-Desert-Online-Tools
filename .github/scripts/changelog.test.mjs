// node --test .github/scripts/changelog.test.mjs — разбор разделов «Что нового» в описании PR
import { test } from "node:test";
import assert from "node:assert/strict";
import { fillMissingVersions, notesFromBody } from "./changelog.mjs";

test("пункты по языкам, чужие разделы пропускаются", () => {
  const body = "Tech\n- internal\n\n## Что нового\n- Комбо: группы.\n* Портреты: имя.\n\n## What’s new\n- Combo: groups.\n- Portraits: name.\n\n## Testing\n- none";
  assert.deepEqual(notesFromBody(body), { ru: ["Комбо: группы.", "Портреты: имя."], en: ["Combo: groups.", "Portraits: name."] });
});

test("пустые разделы — пустые списки, без разделов — null", () => {
  assert.deepEqual(notesFromBody("## Что нового\n\n## What's new\n"), { ru: [], en: [] });
  assert.equal(notesFromBody("just text"), null);
});

test("запись без сборки берёт версию следующей; самая новая и старше первой сборки — null", () => {
  const entries = [{ site: null }, { site: "1.0.100" }, { site: null }, { site: "1.0.98" }, { site: null }];
  assert.deepEqual(fillMissingVersions(entries, "site").map((e) => e.site), [null, "1.0.100", "1.0.100", "1.0.98", null]);
});
