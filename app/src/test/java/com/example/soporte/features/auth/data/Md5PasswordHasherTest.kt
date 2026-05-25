package com.example.soporte.features.auth.data

import org.junit.Assert.assertEquals
import org.junit.Test

class Md5PasswordHasherTest {
    @Test
    fun `genera md5 lowercase hex`() {
        assertEquals(
            "5f4dcc3b5aa765d61d8327deb882cf99",
            Md5PasswordHasher.hash("password"),
        )
        assertEquals(
            "d41d8cd98f00b204e9800998ecf8427e",
            Md5PasswordHasher.hash(""),
        )
    }
}
