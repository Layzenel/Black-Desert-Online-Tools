package com.layzen.bdotools.feature.portraitconstructor.domain.character

/** Имена персонажей и их порядок в окне выбора персонажа игры. */
interface CharactersRepository {
    /**
     * Имена персонажей [characterIds] из кэша клиента в папке установки игры. Есть только в настольной версии и только
     * если папку установки нашли; иначе пусто.
     */
    suspend fun names(characterIds: Collection<String>): Map<String, String>

    /** Запущена ли игра; `null`, если платформа не умеет это узнать (сайт). */
    suspend fun isGameRunning(): Boolean?

    /**
     * Меняет местами места персонажей [first] и [second] в окне выбора персонажа: порядок в файле аккаунта
     * `gamevariable.xml` (только его: игра берёт порядок оттуда), перед записью — копия. Запущенная игра —
     * [com.layzen.bdotools.feature.portraitconstructor.domain.error.PortraitsError.GameRunning]: она перезаписала бы
     * порядок своим. Возвращает путь к копии файла аккаунта.
     */
    suspend fun swapOrder(account: String, first: String, second: String): String
}
