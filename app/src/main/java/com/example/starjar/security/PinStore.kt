package com.example.starjar.security

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Parent PIN and recovery code: both stored only as salted PBKDF2 hashes. After every 3 wrong
 * tries (PIN or recovery code) the pad locks for 30 s, then 60 s, and so on (max 5 minutes),
 * because a curious 4-year-old will try.
 */
class PinStore(context: Context) {
    private val prefs = context.getSharedPreferences("security", Context.MODE_PRIVATE)

    fun hasPin(): Boolean = prefs.contains(KEY_HASH)

    fun setPin(pin: String) {
        val salt = newSalt()
        prefs.edit()
            .putString(KEY_SALT, encode(salt))
            .putString(KEY_HASH, encode(hash(pin, salt)))
            .putInt(KEY_FAILS, 0)
            .putLong(KEY_LOCK_UNTIL, 0L)
            .apply()
    }

    fun lockRemainingSeconds(now: Long = System.currentTimeMillis()): Int {
        val ms = prefs.getLong(KEY_LOCK_UNTIL, 0L) - now
        return if (ms <= 0) 0 else ((ms + 999) / 1000).toInt()
    }

    fun verify(pin: String): Boolean = verifySecret(KEY_SALT, KEY_HASH, pin)

    // ---- Recovery code (8 digits, shown to the parent once to write down)

    fun hasRecoveryCode(): Boolean = prefs.contains(KEY_REC_HASH)

    /** Makes a new code (the old one stops working) and returns it so it can be shown once. */
    fun createRecoveryCode(): String {
        val random = SecureRandom()
        val code = (1..8).joinToString("") { random.nextInt(10).toString() }
        val salt = newSalt()
        prefs.edit()
            .putString(KEY_REC_SALT, encode(salt))
            .putString(KEY_REC_HASH, encode(hash(code, salt)))
            .apply()
        return code
    }

    fun verifyRecoveryCode(code: String): Boolean =
        verifySecret(KEY_REC_SALT, KEY_REC_HASH, code.filter(Char::isDigit))

    /** Sets a new PIN if the recovery code is right. The recovery code itself stays valid. */
    fun resetPinWithCode(code: String, newPin: String): Boolean {
        if (!verifyRecoveryCode(code)) return false
        setPin(newPin)
        return true
    }

    private fun verifySecret(saltKey: String, hashKey: String, secret: String): Boolean {
        if (lockRemainingSeconds() > 0) return false
        val salt = decode(prefs.getString(saltKey, null) ?: return false)
        val expected = decode(prefs.getString(hashKey, null) ?: return false)
        val ok = MessageDigest.isEqual(expected, hash(secret, salt))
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

    private fun newSalt() = ByteArray(16).also { SecureRandom().nextBytes(it) }
    private fun encode(bytes: ByteArray) = Base64.encodeToString(bytes, Base64.NO_WRAP)
    private fun decode(text: String) = Base64.decode(text, Base64.NO_WRAP)

    private fun hash(secret: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(secret.toCharArray(), salt, 60_000, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private companion object {
        const val KEY_SALT = "salt"
        const val KEY_HASH = "hash"
        const val KEY_FAILS = "fails"
        const val KEY_LOCK_UNTIL = "lock_until"
        const val KEY_REC_SALT = "rec_salt"
        const val KEY_REC_HASH = "rec_hash"
    }
}
