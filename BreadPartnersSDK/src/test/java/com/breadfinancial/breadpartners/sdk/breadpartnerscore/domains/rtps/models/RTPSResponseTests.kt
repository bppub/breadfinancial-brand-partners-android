//------------------------------------------------------------------------------
//  File:          RTPSResponseTests.kt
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

class RTPSResponseTests {
    @Test
    fun initializesAllResponseProperties() {
        val response = RTPSResponse(
            returnCode = "01",
            prescreenId = 42L,
            firstName = "Ada",
            middleInitial = "L",
            lastName = "Lovelace",
            address1 = "1 Main St",
            address2 = "Suite 2",
            city = "Columbus",
            state = "OH",
            zip = "43004",
            cardType = "storeCard",
            isExpired = false,
            hasExistingAccount = true,
            errorMessage = "message",
            errorCode = 7,
        )

        assertEquals("01", response.returnCode)
        assertEquals(42L, response.prescreenId)
        assertEquals("Ada", response.firstName)
        assertEquals("L", response.middleInitial)
        assertEquals("Lovelace", response.lastName)
        assertEquals("1 Main St", response.address1)
        assertEquals("Suite 2", response.address2)
        assertEquals("Columbus", response.city)
        assertEquals("OH", response.state)
        assertEquals("43004", response.zip)
        assertEquals("storeCard", response.cardType)
        assertEquals(false, response.isExpired)
        assertEquals(true, response.hasExistingAccount)
        assertEquals("message", response.errorMessage)
        assertEquals(7, response.errorCode)
    }
}

