//------------------------------------------------------------------------------
//  File:          RTPSConstantsTests.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.constants

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.NetworkChallengeConstants
import org.junit.Assert.assertEquals
import org.junit.Test

class RTPSConstantsTests {
    @Test
    fun preservesRTPSRequestHeadersAndRecaptchaConfiguration() {
        assertEquals("X-Client-Key", RTPSRequestHeaders.CLIENT_KEY)
        assertEquals("X-Requested-With", RTPSRequestHeaders.REQUESTED_WITH)
        assertEquals("XMLHttpRequest", RTPSRequestHeaders.XML_HTTP_REQUEST)
        assertEquals("checkout", RTPSRecaptcha.ACTION)
        assertEquals(10000L, RTPSRecaptcha.TIMEOUT)
    }

    @Test
    fun formatsRTPSApiErrors() {
        assertEquals("Error:", RTPSConstants.ERROR)
        assertEquals("Error: request failed", RTPSConstants.apiError(message = "request failed"))
        assertEquals("Error: decoding failed", RTPSConstants.catchError(message = "decoding failed"))
    }

    @Test
    fun preservesPrescreenRequiredFieldsError() {
        assertEquals(
            "Error: Prescreen requires customer information: firstname, lastname, and complete billing address must be provided in MerchantConfiguration.",
            RTPSConstants.PRESCREEN_REQUIRED_FIELDS_ERROR,
        )
    }

    @Test
    fun preservesIncapsulaChallengeMetadata() {
        assertEquals("IncapsulaChallenge", NetworkChallengeConstants.DOMAIN)
        assertEquals("htmlContent", NetworkChallengeConstants.HTML_CONTENT_KEY)
        assertEquals("url", NetworkChallengeConstants.URL_KEY)
    }
}
