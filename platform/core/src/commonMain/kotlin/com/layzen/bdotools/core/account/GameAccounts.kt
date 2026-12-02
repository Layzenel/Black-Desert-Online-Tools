package com.layzen.bdotools.core.account

import com.layzen.bdotools.core.portrait.PortraitDecoration
import com.layzen.bdotools.core.portrait.decodeDecoration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Аккаунты BDO на этом ПК, общие для всех тулз и верхней навигации. Фича зовёт [refresh], когда получила
 * доступ к папке, и берёт [AccountsState.selected]; смену аккаунта видно по [state].
 */
class GameAccounts(private val files: AccountFiles, private val choice: AccountChoice) {

    private val mutableState = MutableStateFlow(AccountsState(selectedId = choice.load()))

    /** Аккаунты на этом ПК и выбранный из них; меняется через [refresh] и [select]. */
    val state: StateFlow<AccountsState> = mutableState.asStateFlow()

    /**
     * Перечитывает аккаунты. Аккаунтом считается только `gamevariable.xml` с персонажами: в корне `UserCache`
     * и у аккаунтов, где персонажа ни разу не переключали, список пустой. Если прочитать не вышло, список
     * пустеет и тулзы работают со всей папкой, как до выбора аккаунтов.
     */
    suspend fun refresh() {
        val accounts = try {
            files.accountFiles().mapNotNull(::toAccount).sortedByDescending { it.lastPlayed }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
        mutableState.update { it.copy(accounts = accounts) }
    }

    /** Делает аккаунт [id] выбранным и запоминает выбор между запусками. */
    fun select(id: String) {
        choice.save(id)
        mutableState.update { it.copy(selectedId = id) }
    }

    /** Портрет персонажа из `FaceTexture` для окна выбора аккаунта; `null`, если файла нет. */
    suspend fun readPortrait(characterId: String): ByteArray? = files.readPortrait(characterId)

    /**
     * Украшения портретов аккаунта [accountId] из «Конструктора портретов»: `CharacterNo` → [PortraitDecoration].
     * Нет файлов или их не прочитать — пусто: без украшения портрет рисуется как есть.
     */
    suspend fun readPortraitDecorations(accountId: String): Map<String, PortraitDecoration> = try {
        files.readPortraitDecorations(accountId).mapValues { (_, text) -> decodeDecoration(text) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emptyMap()
    }

    /**
     * Портрет персонажа [characterId] без украшений, как его видит «Конструктор портретов»: его чистая основа, а если её
     * нет — файл из `FaceTexture`. Вместе с [readPortraitDecorations] даёт текущий портрет конструктора.
     */
    suspend fun readCleanPortrait(accountId: String, characterId: String): ByteArray? =
        files.readCleanPortrait(accountId, characterId) ?: files.readPortrait(characterId)

    /**
     * Подписи персонажей аккаунта [accountId] из «Конструктора портретов»: `CharacterNo` → [CharacterLabel].
     * Нет файлов или их не прочитать — пусто: подписи только помогают узнать персонажа.
     */
    suspend fun readCharacterLabels(accountId: String): Map<String, CharacterLabel> = try {
        files.readPortraitDecorations(accountId).mapValues { (_, text) -> CharacterLabel.parse(text) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emptyMap()
    }

    private fun toAccount(file: AccountFile): GameAccount? {
        val order = parseCharacterOrder(file.gameVariable)
        return if (order.isEmpty()) null else GameAccount(file.id, order, file.modified)
    }
}
