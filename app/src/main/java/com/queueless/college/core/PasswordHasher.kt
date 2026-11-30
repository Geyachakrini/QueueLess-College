package com.queueless.college.core

import java.security.MessageDigest

/**
 * Utility for hashing passwords locally with SHA-256 so plaintext passwords
 * are never stored in Room SQLite.
 */
object PasswordHasher {
    fun hash(password: String, salt: String): String {
        val input = "${salt.lowercase().trim()}:$password"
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verify(password: String, salt: String, expectedHash: String): Boolean {
        return hash(password, salt) == expectedHash
    }
}
