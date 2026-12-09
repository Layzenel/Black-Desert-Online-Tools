package com.layzen.bdotools.navigation

import com.layzen.bdotools.core.browser.readLocalStorage
import com.layzen.bdotools.core.browser.writeLocalStorage

/** Порядок вкладок сайта в localStorage текущего браузера. */
internal actual object AppTabOrder {
    actual fun load(): List<String> = readLocalStorage("bdo-tools-tab-order")?.split(',').orEmpty()
    actual fun save(routes: List<String>) = writeLocalStorage("bdo-tools-tab-order", routes.joinToString(","))
}
