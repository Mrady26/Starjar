package com.example.starjar.security

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PinRecoveryTest {
    private fun store() = PinStore(ApplicationProvider.getApplicationContext())

    @Test
    fun recoveryCodeHasEightDigits() {
        val s = store()
        assertFalse(s.hasRecoveryCode())
        val code = s.createRecoveryCode()
        assertTrue(s.hasRecoveryCode())
        assertEquals(8, code.length)
        assertTrue(code.all { it.isDigit() })
    }

    @Test
    fun rightCodeResetsThePinAndTheOldPinStopsWorking() {
        val s = store()
        s.setPin("1234")
        val code = s.createRecoveryCode()
        val spaced = code.chunked(4).joinToString(" ")
        assertTrue(s.resetPinWithCode(spaced, "9876"))
        assertFalse(s.verify("1234"))
        assertTrue(s.verify("9876"))
    }

    @Test
    fun wrongCodeFailsAndRepeatedFailuresLockThePad() {
        val s = store()
        s.setPin("1234")
        val code = s.createRecoveryCode()
        val wrong = if (code == "00000000") "11111111" else "00000000"
        repeat(3) { assertFalse(s.resetPinWithCode(wrong, "5555")) }
        assertTrue(s.lockRemainingSeconds() > 0)
        assertFalse(s.resetPinWithCode(code, "5555"))
        assertTrue(s.verify("1234").not())
    }

    @Test
    fun recoveryCodeStillWorksAfterThePinIsChanged() {
        val s = store()
        s.setPin("1234")
        val code = s.createRecoveryCode()
        s.setPin("4321")
        assertTrue(s.resetPinWithCode(code, "1111"))
        assertTrue(s.verify("1111"))
    }

    @Test
    fun aNewCodeMakesTheOldOneUseless() {
        val s = store()
        s.setPin("1234")
        val old = s.createRecoveryCode()
        var fresh = s.createRecoveryCode()
        while (fresh == old) fresh = s.createRecoveryCode()
        assertNotEquals(old, fresh)
        assertFalse(s.resetPinWithCode(old, "5555"))
        assertTrue(s.verify("1234"))
    }
}
