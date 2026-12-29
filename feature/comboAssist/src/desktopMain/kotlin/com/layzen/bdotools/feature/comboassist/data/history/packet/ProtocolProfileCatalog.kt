package com.layzen.bdotools.feature.comboassist.data.history.packet

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

private const val SCHEMA_VERSION = 1
private const val MAX_CATALOG_BYTES = 128 * 1024
private const val MAX_CATALOG_ENTRIES = 32
private const val MAX_PROFILE_RULES = 64

/** Версия схемы и профили, которые оператор каталога передал после независимой проверки. */
@Serializable
private data class ProtocolProfileCatalog(val schemaVersion: Int, val profiles: List<Entry>) {
    /** Проверка помечается явно. Отсутствие отметки равносильно непроверенному кандидату. */
    @Serializable
    data class Entry(val verified: Boolean = false, val profile: JsonElement? = null)
}

/** Читает только заданный локальный файл. Недоступный или неподдерживаемый каталог считается пустым. */
internal fun loadProtocolProfiles(location: String): List<ProtocolProfile> = try {
    val path = Path.of(location).toAbsolutePath()
    if (path.root.toString().startsWith("\\\\") || !Files.isRegularFile(path)) emptyList()
    else Files.newInputStream(path).use { input ->
        val bytes = input.readNBytes(MAX_CATALOG_BYTES + 1)
        if (bytes.size > MAX_CATALOG_BYTES) emptyList()
        else parseCatalog(bytes.decodeToString(throwOnInvalidSequence = true))
    }
} catch (_: IOException) {
    emptyList()
} catch (_: IllegalArgumentException) {
    emptyList()
} catch (_: SecurityException) {
    emptyList()
}

private fun parseCatalog(text: String): List<ProtocolProfile> {
    val catalog = Json.decodeFromString<ProtocolProfileCatalog>(text)
    if (catalog.schemaVersion != SCHEMA_VERSION || catalog.profiles.size > MAX_CATALOG_ENTRIES) return emptyList()
    val profiles = catalog.profiles.mapNotNull(::verifiedProfile)
    val counts = profiles.groupingBy { it.id }.eachCount()
    return profiles.filter { counts[it.id] == 1 }
}

private fun verifiedProfile(entry: ProtocolProfileCatalog.Entry): ProtocolProfile? {
    val profile = entry.profile ?: return null
    if (!entry.verified) return null
    return try {
        val file = Json.decodeFromJsonElement(ProtocolProfileFile.serializer(), profile)
        file.takeIf { it.rules.size <= MAX_PROFILE_RULES }?.toProfile()
    } catch (_: IllegalArgumentException) {
        null
    }
}
