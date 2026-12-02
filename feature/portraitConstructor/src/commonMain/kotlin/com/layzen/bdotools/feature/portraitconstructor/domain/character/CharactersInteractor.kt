package com.layzen.bdotools.feature.portraitconstructor.domain.character

/** Имена персонажей и перестановка их мест в окне выбора персонажа — см. [CharactersRepository]. */
class CharactersInteractor(private val repository: CharactersRepository) {
    /** См. [CharactersRepository.names]. */
    suspend fun names(characterIds: Collection<String>): Map<String, String> = repository.names(characterIds)

    /** См. [CharactersRepository.isGameRunning]. */
    suspend fun isGameRunning(): Boolean? = repository.isGameRunning()

    /** См. [CharactersRepository.swapOrder]. */
    suspend fun swapOrder(account: String, first: String, second: String): String = repository.swapOrder(account, first, second)
}
