//------------------------------------------------------------------------------
//  File:          BreadPartnersEnvironmentTests.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BreadPartnersEnvironmentTests {
    @Test
    fun rawValues() {
        assertEquals("STAGE", BreadPartnersEnvironment.STAGE.value)
        assertEquals("PROD", BreadPartnersEnvironment.PROD.value)
        assertEquals("UAT", BreadPartnersEnvironment.UAT.value)
    }

    @Test
    fun initFromRawValue() {
        assertEquals(BreadPartnersEnvironment.STAGE, BreadPartnersEnvironment.fromValue("STAGE"))
        assertEquals(BreadPartnersEnvironment.PROD, BreadPartnersEnvironment.fromValue("PROD"))
        assertEquals(BreadPartnersEnvironment.UAT, BreadPartnersEnvironment.fromValue("UAT"))
    }

    @Test
    fun invalidRawValue() {
        listOf("UNKNOWN", "", "stage", "prod", "uat").forEach { rawValue ->
            assertNull("Expected null for '$rawValue'", BreadPartnersEnvironment.fromValue(rawValue))
        }
    }
}
