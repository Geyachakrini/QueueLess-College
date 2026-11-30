package com.queueless.college

import com.queueless.college.core.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `hash and verify succeed for matching password and email salt`() {
        val hash = PasswordHasher.hash("campusPass99", "Student@College.Edu")
        assertNotEquals("campusPass99", hash)
        assertTrue(PasswordHasher.verify("campusPass99", "student@college.edu", hash))
        assertFalse(PasswordHasher.verify("wrongPass", "student@college.edu", hash))
    }
}
