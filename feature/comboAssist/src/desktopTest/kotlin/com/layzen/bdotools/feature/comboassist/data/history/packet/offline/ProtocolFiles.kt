package com.layzen.bdotools.feature.comboassist.data.history.packet.offline

import com.layzen.bdotools.feature.comboassist.data.history.packet.FrameFormat
import com.layzen.bdotools.feature.comboassist.data.history.packet.MessageKind
import com.layzen.bdotools.feature.comboassist.data.history.packet.MessageRule
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfile
import com.layzen.bdotools.feature.comboassist.data.history.packet.ProtocolProfiles
import com.layzen.bdotools.feature.comboassist.data.history.packet.WireField
import java.nio.ByteOrder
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

/** Формат поля в локальном JSON профиля. */
@Serializable
internal data class FieldFile(val offset: Int, val width: Int, val endian: String = "LE") {
    /** Собирает поле без исполнения пользовательского кода. */
    fun toField() = WireField(offset, width, byteOrder(endian))
}

/** Формат заголовка в локальном JSON профиля. */
@Serializable
internal data class FrameFile(
    val headerSize: Int,
    val length: FieldFile,
    val opcode: FieldFile,
    val guard: FieldFile,
    val guardValue: Long,
    val maxFrameSize: Int = 65535,
) {
    /** Собирает проверяемые параметры нарезки потока. */
    fun toFormat() = FrameFormat(headerSize, length.toField(), opcode.toField(), guard.toField(), guardValue, maxFrameSize)
}

/** Правило для семейства сообщений в локальном JSON профиля. */
@Serializable
internal data class RuleFile(
    val kind: String,
    val size: Int,
    val opcode: Int,
    val actor: FieldFile,
    val skill: FieldFile? = null,
    val flag: FieldFile? = null,
    val flagValue: Long = 1,
) {
    /** Собирает правило для проверки по реальной логике декодера. */
    fun toRule() = MessageRule(
        MessageKind.valueOf(kind), size, opcode, actor.toField(), skill?.toField(), flag?.toField(), flagValue,
    )
}

/** Версионируемое описание формата профиля для offline-проверки. */
@Serializable
internal data class ProfileFile(
    val id: String,
    val region: String,
    val version: String,
    val framing: FrameFile,
    val rules: List<RuleFile>,
) {
    /** Проверяет схему и создаёт тот же профиль, который использует рабочий декодер. */
    fun toProfile() = ProtocolProfile(id, region, version, framing.toFormat(), rules.map(RuleFile::toRule))
}

private fun byteOrder(endian: String) = when (endian) {
    "LE" -> ByteOrder.LITTLE_ENDIAN
    "BE" -> ByteOrder.BIG_ENDIAN
    else -> throw IllegalArgumentException("Invalid field endian; expected LE or BE")
}

private val parser = Json { encodeDefaults = true }

internal fun loadProfile(argument: String): ProtocolProfile =
    if (argument == "legacy") ProtocolProfiles.legacy
    else parseFile<ProfileFile>(Path.of(argument), "profile").toProfile()

internal fun loadAnnotations(path: Path): Annotations = parseFile(path, "annotations")

private inline fun <reified T> parseFile(path: Path, label: String): T {
    require(Files.size(path) <= 1_048_576) { "Oversized $label file" }
    return try {
        parser.decodeFromString<T>(Files.readString(path))
    } catch (error: IllegalArgumentException) {
        throw IllegalArgumentException("Invalid $label file or metadata")
    }
}
