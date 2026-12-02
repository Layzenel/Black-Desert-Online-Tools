@file:OptIn(ExperimentalWasmJsInterop::class)

package com.layzen.bdotools.changelog.data

import kotlin.js.Promise
import kotlinx.coroutines.await

/** История лежит рядом с `index.html` открытой страницы. */
private const val CHANGELOG_URL = "changelog.json"

// no-store: иначе после выхода новой версии браузер отдаст старую историю из кэша. Ошибка сети — пустая строка
private fun fetchChangelog(url: String): Promise<JsString> =
    js("fetch(url, { cache: 'no-store' }).then(function (r) { return r.ok ? r.text() : '' }).catch(function () { return '' })")

/** [ChangelogSource] сайта: `changelog.json` со своего адреса через `fetch`. */
internal class BrowserChangelogSource : ChangelogSource {

    override val platform: ChangelogPlatform = ChangelogPlatform.Site

    override suspend fun text(): String? = fetchChangelog(CHANGELOG_URL).await<JsString>().toString().ifEmpty { null }
}

internal actual fun createChangelogSource(): ChangelogSource = BrowserChangelogSource()
