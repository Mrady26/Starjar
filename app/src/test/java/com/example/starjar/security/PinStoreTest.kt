package com.example.starjar.security

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PinStoreTest {
    private fun store() = PinStore(ApplicationProvider.getApplicationContext())

    @Test
    fun noPinUntilOneIsSet() {
        assertFalse(store().hasPin())
    }

    @Test
    fun correctPinWorksAndWrongPinFails() {
        val s = store()
        s.setPin("1234")
        assertTrue(s.hasPin())
        assertFalse(s.verify("0000"))
        assertTrue(s.verify("1234"))
    }

    @Test
    fun threeWrongTriesLockThePad() {
        val s = store()
        s.setPin("1234")
        repeat(3) { assertFalse(s.verify("0000")) }
        assertTrue(s.lockRemainingSeconds() > 0)
        assertFalse(s.verify("1234"))
    }

    @Test
    fun changingThePinReplacesTheOldOne() {
        val s = store()
        s.setPin("1234")
        s.setPin("4321")
        assertFalse(s.verify("1234"))
        assertTrue(s.verify("4321"))
    }
}
