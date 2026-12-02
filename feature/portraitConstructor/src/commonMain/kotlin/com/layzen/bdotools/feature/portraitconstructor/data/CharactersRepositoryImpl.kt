package com.layzen.bdotools.feature.portraitconstructor.data

import com.layzen.bdotools.composable.game.readCharacterNames
import com.layzen.bdotools.core.account.swapCharacterOrder
import com.layzen.bdotools.feature.portraitconstructor.domain.character.CharactersRepository
import com.layzen.bdotools.feature.portraitconstructor.domain.error.PortraitsError
import com.layzen.bdotools.feature.portraitconstructor.domain.error.PortraitsException

/** Файл аккаунта с порядком персонажей. */
private const val GAME_VARIABLE = "gamevariable.xml"

/** Имена — из кэша клиента ([readCharacterNames]), порядок — в файле аккаунта `UserCache\<аккаунт>\gamevariable.xml` через [storage]. */
internal class CharactersRepositoryImpl(
    private val storage: PortraitsStorage,
    private val readNames: suspend (Collection<String>) -> Map<String, String> = ::readCharacterNames,
) : CharactersRepository {

    override suspend fun names(characterIds: Collection<String>): Map<String, String> =
        readNames(characterIds)

    override suspend fun isGameRunning(): Boolean? = storage.isGameRunning()

    override suspend fun swapOrder(account: String, first: String, second: String): String {
        if (storage.isGameRunning() == true) throw PortraitsException(PortraitsError.GameRunning)
        val variables = storage.readUserCacheFile(account, GAME_VARIABLE) ?: throw PortraitsException(PortraitsError.Unknown)
        val swapped = swapCharacterOrder(variables, first, second) ?: throw PortraitsException(PortraitsError.Unknown)
        // игра берёт порядок только из файла аккаунта: бинарный userCache с тем же порядком не трогаем
        val backup = storage.backupUserCacheFile(account, GAME_VARIABLE, variables)
        storage.writeUserCacheFile(account, GAME_VARIABLE, swapped)
        return backup
    }
}
