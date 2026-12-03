//------------------------------------------------------------------------------
//  File:          RTPSResultTests.kt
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

class RTPSResultTests {
    @Test
    fun mapsReturnCodes() {
        assertEquals(RTPSResult.ACCOUNT_FOUND, RTPSResult.fromReturnCode("0"))
        assertEquals(RTPSResult.APPROVED, RTPSResult.fromReturnCode("01"))
        assertEquals(RTPSResult.NO_HIT, RTPSResult.fromReturnCode("10"))
        assertEquals(RTPSResult.MAKE_OFFER, RTPSResult.fromReturnCode("11"))
        assertEquals(RTPSResult.ACKNOWLEDGE, RTPSResult.fromReturnCode("12"))
        assertEquals(RTPSResult.NO_HIT, RTPSResult.fromReturnCode("unknown"))
    }

    @Test
    fun missingReturnCodeIsNoHit() {
        assertEquals(RTPSResult.NO_HIT, RTPSResult.fromReturnCode(null))
    }

    @Test
    fun blankReturnCodeIsNoHit() {
        assertEquals(RTPSResult.NO_HIT, RTPSResult.fromReturnCode(""))
    }
}

