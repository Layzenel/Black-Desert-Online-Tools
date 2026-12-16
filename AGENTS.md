# BDO Tools

Сайт с тулзами для Black Desert Online на Kotlin Multiplatform Compose (wasmJs + js) и настольная версия для Windows (JVM, таргет `desktop`).
Сайт деплоится на GitHub Pages при пуше в `main` (`.github/workflows/deploy.yml`), там же собирается MSI и
выкладывается в релиз `desktop-latest` (`.github/workflows/desktop.yml`). Общение — на русском.
Интерфейс многоязычный: русский (`values/strings.xml`, он же запасной) и английский (`values-en/`), список
языков — `AppLanguage` в `platform/core`; каждая строка переводится на все языки.

## Скиллы — обязательно

Проектные скиллы лежат в `.agents/skills/`, `clean-code` и `subagent-delegation` — общие, в пользовательской папке скиллов.
Перед работой загружай подходящие через инструмент Skill, даже если правка маленькая:

| Когда | Скилл |
|---|---|
| Пользователь просит создать или доработать прототип | `html-prototypes` |
| Любой Kotlin-код: новый файл, правка, ревью | `clean-code` |
| Любая правка UI: экран, компонент, цвет, отступ, шрифт | `bdo-design-system` и `resources-externalization` |
| Любая строка интерфейса: новая, изменённая, удалённая; новый язык | `resources-externalization` (раздел «Языки») |
| Новая фича или страница, перенос кода между модулями | `feature-module` и `platforms` |
| Файлы, сеть, диалоги, адрес страницы и другие платформенные API; новая зависимость; правка `build.gradle.kts`; код не собирается под одну из платформ | `platforms` |
| Новая или удалённая тулза, изменение того, что она умеет, платформ, установки, команд сборки; правка `README.md`, `README.en.md` и документации `docs/`, скриншоты | `readme-sync` |
| Файлы и папки в `Black Desert` (`UserCache`, `FaceTexture`, копии, избранное, пресеты, `BDO Tools`), выбор аккаунта | `multi-account` и `tool-folder` |
| Чтение, поиск и разбор файлов игры в `Документы\Black Desert` (`gamevariable.xml`, `UIData`, `UIValue`), поиск поля настройки игры | `game-files` |
| Создание или правка описания PR, история версий («Что нового»), `.github/scripts/changelog.mjs`, `changelog/archive.json` | `whats-new` |
| Окна поверх игры (оверлей комбо, кнопка и меню оверлея, тултипы слотов), чтение экрана игры, трей и окно настольной версии | `game-overlay` |
| Перехват умений, PktMon, Actor ID, диагностика трекера по watch.log и дампам. Новые находки записывай в этот скилл | `packet-skills` |
| Права администратора: функция, которой они нужны, автозапуск, «Всегда запускать от имени администратора», щиток в навигации | `admin-rights` |
| Действия, доступные только при закрытой игре, и проверка запущенного клиента | `game-process` |
| Широкий поиск по коду, сборка или тесты с длинным выводом, ревью, задача из независимых частей | `subagent-delegation` |
| Завершение работы с изменениями проекта; сборка или запуск десктопа для проверки; завершение Gradle после пуша | `desktop-verification` |
| Подпись клавиши умения (Shift, ЛКМ, ПКМ) на экране, настройка «Отображение» | `key-hints` |
| Освободить место, почистить `.Codex/worktrees` | `worktree-cleanup` |
| Ветка влита в `main` (PR смержен), удалить влитую ветку или старые ветки | `branch-cleanup` |

Если меняешь дизайн-систему (`platform/uikit`), обнови таблицу компонентов в `bdo-design-system`.

Уточнения к `clean-code` для этого проекта:
- Исключение из YAGNI — компоненты `platform/uikit`: это библиотека для будущих страниц, они показаны в каталоге `#showcase`.
- Файлы `*BridgeScript.kt` могут быть длинными: это исходник JS-моста в строковой константе.
  Общая часть моста к папке `Black Desert` (выбор, разрешение, IndexedDB, помощники) — `FolderBridge` в `platform/core`.

## Модули

- `platform/core` — общая логика без UI.
- `platform/uikit` — дизайн-система (`App*` тема и компоненты).
- `platform/composable` — связка core + uikit + Koin + навигация, общая основа окон поверх игры (`composable.overlay`).
- `feature/<имя>` — по модулю на тулзу, фичи друг от друга не зависят.
- `shared` — корень приложения и верхняя навигация.
- `webApp` — только `main()` и `index.html`.
- `desktopApp` — только `main()` с окном и настройка установщика (`compose.desktop.application`).

## Платформы

Приложение работает на двух платформах, и любая фича должна собираться и работать на обеих
(подробно — скилл `platforms`):
- **сайт** — `wasmJs` и `js` в браузере, модуль запуска `webApp`;
- **настольная версия для Windows** — `jvm("desktop")`, модуль запуска `desktopApp`, MSI в релизе `desktop-latest`.

Код, общий для js и wasmJs, лежит в `webMain`, код настольной версии — в `desktopMain`. Платформенные части
(хранилище портретов, навигация по адресу страницы, тексты про браузер) — через `expect`/`actual`.
Сайт для браузеров без File System Access API показывает ссылку на установщик настольной версии.

## Сборка и проверка

```bash
./gradlew :webApp:compileDevelopmentExecutableKotlinWasmJs :webApp:compileKotlinJs :desktopApp:compileKotlinDesktop
```

```bash
./gradlew :feature:portraitConstructor:wasmJsBrowserTest :feature:portraitConstructor:jsBrowserTest :feature:portraitConstructor:desktopTest
```

- Настольная версия: `./gradlew :desktopApp:run`, сборка папки с программой — `:desktopApp:createDistributable`, MSI — `:desktopApp:packageMsi`.

- Dev-сервер — конфигурация `webApp-wasm` в `.claude/launch.json` (порт 8080, `--continuous`, пересобирает сам).
- Пока dev-сервер запущен, отдельный Gradle не запускай: смешанные сборки ломают klib, в рантайме появляется «No function found for symbol». Тогда останови сервер, сделай clean и пересобери.
- После окончания работы всегда собирай актуальный десктоп (`:desktopApp:createDistributable`) и запускай его от имени администратора для проверки, оставляя открытым пользователю (скилл `desktop-verification`). Браузер вместо этой проверки не открывай; отдельно проверяй его только по явной просьбе.
- Перед завершением собирай и прогоняй тесты обеих платформ (команды выше).

## Git

- Работа идёт в ветках, в `main` — через PR с merge-коммитом.
- Коммить и пушь только по просьбе пользователя.
- После пуша и последней проверки завершай Gradle-процессы этой задачи по скиллу `desktop-verification`; не оставляй демоны и workers нагружать систему и не прерывай чужие сборки.
