//------------------------------------------------------------------------------
//  File:          RTPSServiceTestDoublesTests.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.test

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSResponse
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.RTPSFixtures
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.StubRTPSRequestBuilder
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.StubRTPSResponseDecoder
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.StubRecaptchaProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.fail
import org.junit.Test

/**
 * Verifies the RTPS test doubles behave as documented, mirroring the Swift `RTPSServiceTestDoublesTests`.
 *
 * Deviation: Swift asserts on `NSError` domain and code; Kotlin asserts on the exception instance and message.
 */
class RTPSServiceTestDoublesTests {
    @Test
    fun stubRecaptchaProviderDefaultsToASuccessfulTokenAndRecordsExecution() =
        runBlocking {
            val recaptcha = StubRecaptchaProvider()

            val token = recaptcha.execute(siteKey = "site-key", action = "checkout", timeout = 10000L, debug = true)

            assertEquals("recaptcha-token", token)
            assertEquals(1, recaptcha.callCount)
            assertEquals("site-key", recaptcha.lastSiteKey)
            assertEquals("checkout", recaptcha.lastAction)
            assertEquals(10000L, recaptcha.lastTimeout)
            assertEquals(true, recaptcha.lastDebug)
        }

    @Test
    fun stubRecaptchaProviderCanReturnAConfiguredToken() =
        runBlocking {
            val recaptcha = StubRecaptchaProvider(token = "custom-token")

            val token = recaptcha.execute(siteKey = "site-key", action = "checkout", timeout = 10000L, debug = false)

            assertEquals("custom-token", token)
        }

    @Test
    fun stubRecaptchaProviderCanThrowAConfiguredFailure() =
        runBlocking {
            val expected = IllegalStateException("recaptcha down")
            val recaptcha = StubRecaptchaProvider(error = expected)

            try {
                recaptcha.execute(siteKey = "site-key", action = "checkout", timeout = 10000L, debug = false)
                fail("Expected the configured reCAPTCHA failure")
            } catch (error: IllegalStateException) {
                assertSame(expected, error)
            }
        }

    @Test
    fun stubRequestBuilderReturnsConfiguredRequestAndRecordsTheToken() {
        val request = RTPSRequest(urlPath = "/custom", reCaptchaToken = "configured-token")
        val builder = StubRTPSRequestBuilder(request = request)

        val result = builder.build(
            merchantConfiguration = MerchantConfiguration(),
            rtpsData = RTPSData(),
            recaptchaToken = "token-123",
        )

        assertEquals(request.urlPath, result.urlPath)
        assertEquals(request.reCaptchaToken, result.reCaptchaToken)
        assertEquals(listOf<String?>("token-123"), builder.receivedTokens)
    }

    @Test
    fun stubResponseDecoderReturnsTheConfiguredResponse() {
        val response = RTPSFixtures.Response.model(returnCode = "01", prescreenId = 42L, cardType = "storeCard")
        val decoder = StubRTPSResponseDecoder(response = response)

        val result = decoder.decode(RTPSResponse::class.java, "")

        assertEquals("01", result.returnCode)
        assertEquals(42L, result.prescreenId)
        assertEquals("storeCard", result.cardType)
    }

    @Test
    fun stubResponseDecoderRejectsUnsupportedResponseTypes() {
        val decoder = StubRTPSResponseDecoder()

        try {
            decoder.decode(String::class.java, "")
            fail("Expected the decoder to reject an unsupported response type")
        } catch (error: IllegalArgumentException) {
            assertEquals("No response configured", error.message)
        }
    }

    @Test
    fun stubResponseDecoderCanThrowAConfiguredFailure() {
        val expected = IllegalStateException("malformed payload")
        val decoder = StubRTPSResponseDecoder(error = expected)

        try {
            decoder.decode(RTPSResponse::class.java, "")
            fail("Expected the configured decoding failure")
        } catch (error: IllegalStateException) {
            assertSame(expected, error)
        }
    }
}
