package com.layzen.bdotools.changelog.data

import java.io.IOException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** История версий на сайте: её выкладывает `deploy.yml` вместе с сайтом. */
private const val CHANGELOG_URL = "https://layzenel.github.io/Black-Desert-Online-Tools/changelog.json"
private val TIMEOUT: Duration = Duration.ofSeconds(20)

/** [ChangelogSource] настольной версии: `changelog.json` с сайта по HTTP. */
internal class DesktopChangelogSource : ChangelogSource {

    private val client: HttpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .connectTimeout(TIMEOUT)
        .build()

    override val platform: ChangelogPlatform = ChangelogPlatform.Desktop

    override suspend fun text(): String? = withContext(Dispatchers.IO) {
        val request = HttpRequest.newBuilder(URI(CHANGELOG_URL)).timeout(TIMEOUT).GET().build()
        try {
            val response = client.send(request, HttpResponse.BodyHandlers.ofString(Charsets.UTF_8))
            response.body().takeIf { response.statusCode() in 200..299 }
        } catch (e: IOException) {
            null
        }
    }
}

internal actual fun createChangelogSource(): ChangelogSource = DesktopChangelogSource()
