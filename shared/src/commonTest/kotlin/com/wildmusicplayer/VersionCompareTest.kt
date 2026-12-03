package com.wildmusicplayer

import com.wildmusicplayer.data.isNewerVersion
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class VersionCompareTest {

    @Test
    fun numericNotLexicalComparison() {
        assertTrue(isNewerVersion("0.10.0", "0.9.9"))
        assertFalse(isNewerVersion("0.9.9", "0.10.0"))
        // v0.9.81 followed v0.9.8: phones on 0.9.81 would never be offered a "0.9.9"
        assertTrue(isNewerVersion("0.9.81", "0.9.8"))
        assertFalse(isNewerVersion("0.9.9", "0.9.81"))
    }

    @Test
    fun equalVersionsAreNotNewer() {
        assertFalse(isNewerVersion("0.5.1", "0.5.1"))
        assertFalse(isNewerVersion("0.5", "0.5.0"))
    }

    @Test
    fun extraComponentCountsAsNewer() {
        assertTrue(isNewerVersion("0.5.1.1", "0.5.1"))
    }
}
