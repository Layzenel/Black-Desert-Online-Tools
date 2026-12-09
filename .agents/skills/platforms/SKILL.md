---
name: platforms
description: Правило проекта BDO Tools — приложение работает на двух платформах, сайт (wasmJs и js в браузере) и настольная версия для Windows (JVM, таргет desktop), и любая фича должна собираться и работать на обеих. Использовать перед любой новой фичей, при работе с файлами, сетью, диалогами, буфером обмена, адресом страницы или другими платформенными API, при добавлении зависимости, при правке build.gradle.kts, и когда код не собирается под одну из платформ.
---

# Две платформы: сайт и настольная версия

Проект — Kotlin Multiplatform. Один и тот же код (`commonMain`) собирается в две программы:

| Платформа | Таргеты | Где запускается | Модуль запуска | Как попадает к пользователю |
|---|---|---|---|---|
| **Сайт** | `wasmJs` и `js` | браузер | `webApp` (`main()`, `index.html`) | GitHub Pages, `.github/workflows/deploy.yml` при пуше в `main` |
| **Настольная версия** | `jvm("desktop")` | Windows | `desktopApp` (`main()` с окном, `compose.desktop.application`) | MSI и портативный ZIP в релизе `desktop-latest`, `.github/workflows/desktop.yml` при пуше в `main` |

Настольная версия нужна там, где браузер не умеет того, что нужно тулзе. Например, портретам нужна запись
в папку игры: в браузере это File System Access API, а он есть только в Chromium. В Firefox и Safari его нет,
в Brave он выключен флагом. Для таких браузеров сайт показывает ссылку на установщик:
`https://github.com/Layzenel/Black-Desert-Online-Tools/releases/download/desktop-latest/BDO-Tools.msi`.

## Где лежит код

| Наборы исходников | Что там |
|---|---|
| `commonMain` | всё, что одинаково на обеих платформах: логика, состояние, экраны, ресурсы. Основная часть кода |
| `webMain` | общее для `js` и `wasmJs`: браузерные API, JS-мост, адрес страницы |
| `desktopMain` | только для JVM: `java.nio.file`, `java.net.http`, системные диалоги, `Preferences` |
| `commonTest` | тесты, которые запускаются на всех платформах |
| `desktopTest` | тесты JVM-реализаций, например хранилища на временной папке |

Каждый модуль, в котором есть код приложения (`platform/core`, `platform/uikit`, `platform/composable`,
`feature/<имя>`, `shared`), объявляет все три таргета: `js`, `wasmJs`, `jvm("desktop")`. Новый модуль фичи —
тоже (шаблон в скилле `feature-module`).

## Как разделять платформенный код

1. **Сначала общий код.** Если нужное есть в `commonMain` (Compose, корутины, Koin, ресурсы, `kotlinx.*`),
   пиши там. Платформенный набор — только когда без платформенного API не обойтись.
2. **Интерфейс в `commonMain`, реализации в `webMain` и `desktopMain`.** Так сделано хранилище портретов:
   `PortraitsStorage` (`data`) и `ImageSource` (`domain`) — интерфейсы в `commonMain`, `GameFiles` объединяет их,
   `expect fun createGameFiles()` создаёт нужную реализацию (`BrowserPortraitsStorage` в вебе,
   `DesktopPortraitsStorage` на Desktop), Koin получает её из `PortraitsModule`. Платформенная часть —
   только источник данных в `data`; `PortraitsRepositoryImpl`, интеракторы, контроллеры и экраны общие
   и не знают, на какой они платформе.
3. **`expect`/`actual` — для маленьких точек различия**: фабрика реализации, платформенный текст, связь
   навигации с адресом страницы (`PlatformNavigation`: в браузере — `ChronologicalBrowserNavigation`,
   на Desktop пусто). Не тащи через `expect` целые экраны.
4. **Тексты, которые различаются.** В браузере файлы читает «сайт», на Desktop — «программа», а ошибки
   доступа звучат по-разному. Такие строки выбираются через `expect val` (пример — `PlatformTexts.kt` в
   `feature/portraitConstructor`), сами строки лежат в общем `strings.xml` и переводятся на все языки
   приложения, как любые другие (скилл `resources-externalization`, раздел «Языки»).
5. **Одинаковое поведение.** Реализации одного интерфейса ведут себя одинаково: те же форматы файлов и
   имён папок, те же ошибки (`PortraitsError`), те же состояния (`FolderAccess`). Если поведение где-то
   отличается, опиши это в KDoc реализации. Тесты репозитория идут на `MemoryStorage` в `commonTest`
   и потому проверяют обе платформы.
6. **Состояния, которых нет на платформе.** `FolderAccess.Unsupported` и `NeedsPermission` бывают только
   в браузере; Desktop их не возвращает, но экран их всё равно умеет показывать.

## Зависимости

- Перед добавлением библиотеки проверь, что она есть для `js`, `wasmJs` и `jvm`. Если только для части
  платформ — подключай в `webMain.dependencies` или `desktopMain.dependencies`, а не в `commonMain`
  (пример — `navigation3-browser` в `platform/composable`: он есть только для браузера).
- JVM-библиотеки (`java.*`, `javax.*`, `java.awt`) — только в `desktopMain`. Браузерные (`kotlinx.browser`,
  `org.w3c.*`, `js(...)`) — только в `webMain`.
- Версии — в `gradle/libs.versions.toml`.

## Проверка — всегда обе платформы

Перед тем как закончить, собери и прогони тесты обеих платформ:

```bash
./gradlew :webApp:compileDevelopmentExecutableKotlinWasmJs :webApp:compileKotlinJs :desktopApp:compileKotlinDesktop
```

```bash
./gradlew :feature:portraitConstructor:wasmJsBrowserTest :feature:portraitConstructor:jsBrowserTest :feature:portraitConstructor:desktopTest
```

- Финальную проверку UI выполняй в собранном десктопе от имени администратора по [desktop-verification](../desktop-verification/SKILL.md). Браузер открывай отдельно только по явной просьбе; компиляция и тесты сайта остаются обязательными.
  Пока он запущен, отдельный Gradle не запускай (см. `AGENTS.md`).
- Настольная версия: `./gradlew :desktopApp:run`, папка с программой — `:desktopApp:createDistributable`,
  установщик — `:desktopApp:packageMsi`.
- Если на одной из платформ проверить не удалось (нет браузера, нет Windows, workflow не запускался),
  так и скажи пользователю.

## Обновление настольной версии

Пользователь ставит MSI один раз, дальше программа обновляется сама:
- `desktop.yml` после каждого влития в `main` кладёт в релиз `desktop-latest` три файла: `BDO-Tools.msi`,
  `BDO-Tools-portable.zip` и `update.txt` — строки `version=1.0.<номер сборки>`, `msi=`, `zip=` и `note=`
  (заголовки PR, влитых с прошлого релиза, из тел merge-коммитов). Окно «Что нового» показывает их, только если
  не скачалась история версий `changelog.json` с сайта: её собирает `deploy.yml` из разделов «Что нового» описаний PR
  (скилл `whats-new`, код — `shared/.../changelog`).
- Программа знает свою версию из `-Dbdotools.version` (`jvmArgs` в `desktopApp/build.gradle.kts`),
  а путь к `BDO Tools.exe` — из `jpackage.app-path`. При запуске она читает `update.txt`
  (`shared/src/desktopMain/.../update`: `data` — сеть, архив и замена файлов, `domain` — `UpdateRepository`
  и `UpdateInteractor`, `presentation` — `UpdateViewModel` и плашка) и, если версия новее, показывает плашку
  под верхней навигацией. На сайте в тех же папках `webMain` — проверка выложенной версии страницы.
- «Обновить» и в установленной, и в портативной копии скачивает `BDO-Tools-portable.zip`, распаковывает его
  во временную папку и запускает скрипт в окне консоли: он ждёт закрытия программы, заменяет её папку новой
  (`robocopy /MIR`, лишние старые файлы удаляются) и запускает программу снова. Установщик не нужен:
  MSI ставится для текущего пользователя, папка доступна на запись. Поэтому рядом с exe ничего не храним —
  настройки лежат в `Preferences`. Записи MSI в «Программах и компонентах» после такого обновления
  показывают старую версию; следующий MSI всё равно ставится поверх.
- Старые версии (до перехода на ZIP) требуют строку `msi=` в `update.txt` — не убирай её.
- Из `:desktopApp:run` проверки нет: там нет ни `jpackage.app-path`, ни версии пакета.
- Меняешь имена файлов релиза или формат `update.txt` — меняй и `UpdateSource` (`update/data`) и `UpdateInfo` (`update/domain`), иначе
  уже установленные программы перестанут видеть обновления.

## Подводные камни

- WiX (сборщик MSI) не принимает кириллицу в описании пакета, ошибка LGHT0311. Поэтому `description`
  в `desktopApp/build.gradle.kts` на латинице. Название окна и тексты интерфейса — из `strings.xml`,
  на языке, выбранном пользователем.
- Язык интерфейса один механизм, две реализации. Выбор помнит `LanguageSettings` (`platform/core`):
  на сайте — `localStorage`, на Desktop — `Preferences`. Применяет его `applyPlatformLocale` (`shared`):
  на Desktop это `Locale.setDefault`, на сайте — `window.__customLocale`, которым скрипт в `index.html`
  подменяет `navigator.languages` (Compose берёт язык ресурсов оттуда). Скрипт из `index.html` не убирай:
  без него сайт всегда будет на языке браузера.
- Интерфейс Compose рисуется на холсте, поэтому `<title>` и `<meta name="description">` в `index.html`
  от выбранного языка не зависят.
- Версия MSI — `1.0.<номер сборки>` (`-PdesktopVersion` в workflow): новая версия заменяет старую
  установку, а не ставится рядом. `upgradeUuid` в `desktopApp/build.gradle.kts` не меняй.
- Каталог компонентов `#showcase` открывается только на сайте: в настольной версии нет адреса страницы.
- Ссылка на установщик на сайте и имена файлов в `desktop.yml` (`BDO-Tools.msi`, `BDO-Tools-portable.zip`)
  должны совпадать. Меняешь одно — меняй другое.
