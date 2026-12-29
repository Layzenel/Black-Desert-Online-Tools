package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfile
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfileFile
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfiles
import java.nio.file.Files
import java.nio.file.Path
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Контролируемый интервал наблюдения. В ACTION размечается ровно одно применение. */
@Serializable
internal data class Episode(
    val startMs: Long,
    val endMs: Long,
    val kind: EpisodeKind,
    val actor: String? = null,
    val skill: Int? = null,
)

/** Положительное наблюдение либо отрицательный контроль. */
@Serializable
internal enum class EpisodeKind { ACTION, IDLE }

/** Метаданные обезличенной записи и источник временной разметки. */
@Serializable
internal data class Annotations(
    val captureId: String,
    val sessionId: String,
    val connection: Int,
    val region: String,
    val version: String,
    val localActor: String,
    val toleranceMs: Long,
    val provenance: String,
    val firstIncomingPayload: Int,
    val episodes: List<Episode>,
    val serverPort: Int = 8889,
) {
    init {
        require(listOf(captureId, sessionId, region, version, localActor, provenance).all { it.isNotBlank() }) {
            "Missing annotation metadata"
        }
        require(connection > 0 && firstIncomingPayload > 0 && toleranceMs in 0..5000 && serverPort in 1..65535) {
            "Invalid annotation metadata"
        }
        val ordered = episodes.sortedBy { it.startMs }
        require(ordered.all { it.startMs in 0..it.endMs && it.endMs <= Long.MAX_VALUE - toleranceMs }) {
            "Invalid annotation interval"
        }
        require(ordered.zipWithNext().none { (first, second) ->
            first.endMs + toleranceMs >= second.startMs - toleranceMs
        }) { "Annotation intervals overlap after applying tolerance" }
        require(episodes.all {
            when (it.kind) {
                EpisodeKind.IDLE -> it.skill == null && it.actor == null
                EpisodeKind.ACTION -> it.actor?.isNotBlank() == true && (it.skill ?: 0) > 0
            }
        }) { "Invalid episode labels" }
    }

    /** Проверяет попадание времени завершения кадра в размеченный интервал с допуском. */
    fun contains(episode: Episode, time: Long) =
        time in (episode.startMs - toleranceMs)..(episode.endMs + toleranceMs)
}

private val parser = Json { encodeDefaults = true }

internal fun loadProfile(argument: String): ProtocolProfile =
    ProtocolProfiles.builtIn(argument) ?: parseFile<ProtocolProfileFile>(Path.of(argument), "profile").toProfile()

internal fun loadAnnotations(path: Path): Annotations = parseFile(path, "annotations")

private inline fun <reified T> parseFile(path: Path, label: String): T {
    require(Files.size(path) <= 1_048_576) { "Oversized $label file" }
    return try {
        parser.decodeFromString<T>(Files.readString(path))
    } catch (error: IllegalArgumentException) {
        throw IllegalArgumentException("Invalid $label file or metadata")
    }
}
