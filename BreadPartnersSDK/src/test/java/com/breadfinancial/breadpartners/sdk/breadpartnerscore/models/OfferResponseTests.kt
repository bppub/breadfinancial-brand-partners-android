//------------------------------------------------------------------------------
//  File:          OfferResponseTests.kt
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

class OfferResponseTests {
    @Test
    fun rawValues() {
        assertEquals("YES", OfferResponse.YES.value)
        assertEquals("NO", OfferResponse.NO.value)
        assertEquals("NOT_ME", OfferResponse.NOT_ME.value)
        assertEquals("ABANDONED", OfferResponse.ABANDONED.value)
        assertEquals("PRESCREEN_NO", OfferResponse.PRESCREEN_NO.value)
    }

    @Test
    fun initFromRawValue() {
        listOf("YES", "NO", "NOT_ME", "ABANDONED", "PRESCREEN_NO").forEach { rawValue ->
            val response = OfferResponse.fromValue(rawValue)
            assertNotNull("Expected a response for $rawValue", response)
            assertEquals(rawValue, response?.value)
        }
    }

    @Test
    fun invalidRawValue() {
        listOf("UNKNOWN", "", "yes", "no", "not_me", "abandoned", "prescreen_no").forEach { rawValue ->
            assertNull("Expected null for '$rawValue'", OfferResponse.fromValue(rawValue))
        }
    }
}
