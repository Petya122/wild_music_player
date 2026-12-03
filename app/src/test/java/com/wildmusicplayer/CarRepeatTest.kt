package com.wildmusicplayer

import androidx.media3.common.Player.REPEAT_MODE_ALL
import androidx.media3.common.Player.REPEAT_MODE_OFF
import androidx.media3.common.Player.REPEAT_MODE_ONE
import com.wildmusicplayer.service.nextRepeatMode
import com.wildmusicplayer.service.outsideRepeatRequest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Repeat from outside the app. The car's RPT button only asks for "repeat all" or "off", and must
 * toggle off / repeat-one; the widget's repeat button steps off → all → one.
 */
class CarRepeatTest {

    @Test
    fun firstPressTurnsRepeatOneOn() {
        assertEquals(REPEAT_MODE_ONE, outsideRepeatRequest(current = REPEAT_MODE_OFF, requested = REPEAT_MODE_ALL))
    }

    @Test
    fun secondPressTurnsItOffAgain() {
        // The radio sees repeat-one, which isn't "repeat all", so it asks for "repeat all" again
        assertEquals(REPEAT_MODE_OFF, outsideRepeatRequest(current = REPEAT_MODE_ONE, requested = REPEAT_MODE_ALL))
    }

    @Test
    fun offAlwaysTurnsItOff() {
        assertEquals(REPEAT_MODE_OFF, outsideRepeatRequest(current = REPEAT_MODE_ONE, requested = REPEAT_MODE_OFF))
        assertEquals(REPEAT_MODE_OFF, outsideRepeatRequest(current = REPEAT_MODE_ALL, requested = REPEAT_MODE_OFF))
    }

    @Test
    fun repeatAllSetInTheAppBecomesRepeatOneFromTheCar() {
        assertEquals(REPEAT_MODE_ONE, outsideRepeatRequest(current = REPEAT_MODE_ALL, requested = REPEAT_MODE_ALL))
    }

    @Test
    fun askingForRepeatOneKeepsRepeatOne() {
        assertEquals(REPEAT_MODE_ONE, outsideRepeatRequest(current = REPEAT_MODE_ONE, requested = REPEAT_MODE_ONE))
    }

    @Test
    fun widgetRepeatButtonGoesOffAllOne() {
        assertEquals(REPEAT_MODE_ALL, nextRepeatMode(REPEAT_MODE_OFF))
        assertEquals(REPEAT_MODE_ONE, nextRepeatMode(REPEAT_MODE_ALL))
        assertEquals(REPEAT_MODE_OFF, nextRepeatMode(REPEAT_MODE_ONE))
    }
}
