package com.ismartcoding.plain.ui.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class MainNavItemsTest {
    @Test
    fun root_tabs_are_home_content_and_devices() {
        assertEquals(listOf(0, 2, 1), mainNavItems.map { it.index })
    }
}
