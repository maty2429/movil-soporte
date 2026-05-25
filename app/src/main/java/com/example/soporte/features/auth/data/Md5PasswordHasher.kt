package com.example.soporte.features.auth.data

import java.security.MessageDigest

object Md5PasswordHasher {
    fun hash(value: String): String {
        val digest = MessageDigest.getInstance("MD5").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { byte ->
            "%02x".format(byte.toInt() and 0xff)
        }
    }
}
