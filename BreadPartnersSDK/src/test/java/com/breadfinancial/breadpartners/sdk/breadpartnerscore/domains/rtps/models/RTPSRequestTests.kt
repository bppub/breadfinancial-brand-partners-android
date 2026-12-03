//------------------------------------------------------------------------------
//  File:          RTPSRequestTests.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models

import org.junit.Assert.assertEquals
import org.junit.Test

class RTPSRequestTests {
    @Test
    fun defaultsStoreNumber() {
        assertEquals("8883", RTPSRequest().storeNumber)
    }

    @Test
    fun emptyStoreNumberFallsBackToDefault() {
        assertEquals("8883", RTPSRequest(storeNumber = "").storeNumber)
    }

    @Test
    fun storesPrescreenFields() {
        val request = RTPSRequest(
            firstName = "Ada",
            lastName = "Lovelace",
            reCaptchaToken = "token",
            overrideConfig = RTPSRequest.OverrideConfig(enhancedPresentment = true),
        )

        assertEquals("Ada", request.firstName)
        assertEquals("Lovelace", request.lastName)
        assertEquals("token", request.reCaptchaToken)
        assertEquals(true, request.overrideConfig?.enhancedPresentment)
    }
}

