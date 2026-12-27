package com.ismartcoding.plain.ui.lock

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppLockTest {
    @Test
    fun locksOnOpenAndAfterOneMinuteAway() {
        assertTrue(shouldLock(enabled = true, freshStart = true, stoppedAt = null, now = 5))
        assertTrue(shouldLock(enabled = true, freshStart = false, stoppedAt = 1_000, now = 61_000))
        assertFalse(shouldLock(enabled = true, freshStart = false, stoppedAt = 1_000, now = 60_999))
        assertFalse(shouldLock(enabled = true, freshStart = false, stoppedAt = null, now = 999_999))
        assertFalse(shouldLock(enabled = false, freshStart = true, stoppedAt = 0, now = 999_999))
    }
}
