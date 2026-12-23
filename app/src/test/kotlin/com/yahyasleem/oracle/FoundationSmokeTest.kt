package com.yahyasleem.oracle

import org.junit.Assert.assertEquals
import org.junit.Test

class FoundationSmokeTest {
    @Test
    fun applicationIdentity_isApprovedValue() {
        assertEquals("com.yahyasleem.oracle", AppIdentity.APPLICATION_ID)
    }

    @Test
    fun appName_isOracle() {
        assertEquals("ORACLE", AppIdentity.APP_NAME)
    }
}
