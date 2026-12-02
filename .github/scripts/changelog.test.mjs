// node --test .github/scripts/changelog.test.mjs — разбор разделов «Что нового» в описании PR
import { test } from "node:test";
import assert from "node:assert/strict";
import { notesFromBody } from "./changelog.mjs";

test("пункты по языкам, чужие разделы пропускаются", () => {
  const body = "Tech\n- internal\n\n## Что нового\n- Комбо: группы.\n* Портреты: имя.\n\n## What’s new\n- Combo: groups.\n- Portraits: name.\n\n## Testing\n- none";
  assert.deepEqual(notesFromBody(body), { ru: ["Комбо: группы.", "Портреты: имя."], en: ["Combo: groups.", "Portraits: name."] });
});

test("пустые разделы — пустые списки, без разделов — null", () => {
  assert.deepEqual(notesFromBody("## Что нового\n\n## What's new\n"), { ru: [], en: [] });
  assert.equal(notesFromBody("just text"), null);
});
