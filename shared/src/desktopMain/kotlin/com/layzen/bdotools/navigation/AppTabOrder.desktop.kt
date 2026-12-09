package com.layzen.bdotools.navigation

import java.util.prefs.Preferences

/** Порядок вкладок настольной версии в пользовательских настройках Windows. */
internal actual object AppTabOrder {
    private val preferences = Preferences.userRoot().node("bdo-tools/navigation")
    actual fun load(): List<String> = preferences.get("tabOrder", "").split(',')
    actual fun save(routes: List<String>) {
        preferences.put("tabOrder", routes.joinToString(","))
        preferences.flush()
    }
}
