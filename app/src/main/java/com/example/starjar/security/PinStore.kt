package com.example.starjar.security

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Parent PIN: stored only as a salted PBKDF2 hash. After every 3 wrong tries the PIN
 * pad locks for 30 s, then 60 s, and so on (max 5 minutes), because a curious
 * 4-year-old will try.
 */
class PinStore(context: Context) {
    private val prefs = context.getSharedPreferences("security", Context.MODE_PRIVATE)

    fun hasPin(): Boolean = prefs.contains(KEY_HASH)

    fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs.edit()
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hash(pin, salt), Base64.NO_WRAP))
            .putInt(KEY_FAILS, 0)
            .putLong(KEY_LOCK_UNTIL, 0L)
            .apply()
    }

    fun lockRemainingSeconds(now: Long = System.currentTimeMillis()): Int {
        val ms = prefs.getLong(KEY_LOCK_UNTIL, 0L) - now
        return if (ms <= 0) 0 else ((ms + 999) / 1000).toInt()
    }

    fun verify(pin: String): Boolean {
        if (lockRemainingSeconds() > 0) return false
        val salt = Base64.decode(prefs.getString(KEY_SALT, null) ?: return false, Base64.NO_WRAP)
        val expected = Base64.decode(prefs.getString(KEY_HASH, null) ?: return false, Base64.NO_WRAP)
        val ok = MessageDigest.isEqual(expected, hash(pin, salt))
        val edit = prefs.edit()
        if (ok) {
            edit.putInt(KEY_FAILS, 0).putLong(KEY_LOCK_UNTIL, 0L)
        } else {
            val fails = prefs.getInt(KEY_FAILS, 0) + 1
            edit.putInt(KEY_FAILS, fails)
            if (fails % 3 == 0) {
                val seconds = (30 * (fails / 3)).coerceAtMost(300)
                edit.putLong(KEY_LOCK_UNTIL, System.currentTimeMillis() + seconds * 1000L)
            }
        }
        edit.apply()
        return ok
    }

    private fun hash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 60_000, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private companion object {
        const val KEY_SALT = "salt"
        const val KEY_HASH = "hash"
        const val KEY_FAILS = "fails"
        const val KEY_LOCK_UNTIL = "lock_until"
    }
}
