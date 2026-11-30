package com.queueless.college

import com.queueless.college.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Test

class UserRoleTest {

    @Test
    fun `fromRaw maps valid role strings case-insensitively`() {
        assertEquals(UserRole.STUDENT, UserRole.fromRaw("student"))
        assertEquals(UserRole.STAFF, UserRole.fromRaw("STAFF"))
        assertEquals(UserRole.ADMIN, UserRole.fromRaw(" Admin "))
    }

    @Test
    fun `fromRaw defaults unknown or null roles safely to STUDENT`() {
        assertEquals(UserRole.STUDENT, UserRole.fromRaw(null))
        assertEquals(UserRole.STUDENT, UserRole.fromRaw(""))
        assertEquals(UserRole.STUDENT, UserRole.fromRaw("superuser"))
    }
}
