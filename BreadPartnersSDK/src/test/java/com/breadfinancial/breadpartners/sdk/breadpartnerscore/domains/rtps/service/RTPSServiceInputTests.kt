//------------------------------------------------------------------------------
//  File:          RTPSServiceInputTests.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersAddress
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersBuyer
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URL

class RTPSServiceInputTests {
    private class FakeHTTPClient : HTTPClient {
        override suspend fun request(request: HTTPRequest): String = ""
    }

    private fun completeConfiguration() =
        MerchantConfiguration(
            buyer = BreadPartnersBuyer(
                givenName = "Ada",
                familyName = "Lovelace",
                billingAddress = BreadPartnersAddress(
                    address1 = "1 Main St",
                    country = "US",
                    locality = "Columbus",
                    region = "OH",
                    postalCode = "43004",
                ),
            ),
        )

    private val prescreenURL = URL("https://prescreen.test")
    private val virtualLookupURL = URL("https://lookup.test")

    @Test
    fun initializesAllValues() {
        val messages = mutableListOf<String>()
        val httpClient = FakeHTTPClient()
        val merchantConfiguration = completeConfiguration()
        val rtpsData = RTPSData(prescreenId = 42L)

        val input = RTPSServiceInput(
            httpClient = httpClient,
            merchantConfiguration = merchantConfiguration,
            rtpsData = rtpsData,
            integrationKey = "integration-key",
            siteKey = "site-key",
            prescreenURL = prescreenURL,
            virtualLookupURL = virtualLookupURL,
            cookies = "visid=abc",
            isLoggingEnabled = true,
            log = { messages.add(it) },
        )

        assertSame(httpClient, input.httpClient)
        assertSame(merchantConfiguration, input.merchantConfiguration)
        assertSame(rtpsData, input.rtpsData)
        assertEquals("integration-key", input.integrationKey)
        assertEquals("site-key", input.siteKey)
        assertEquals(prescreenURL, input.prescreenURL)
        assertEquals(virtualLookupURL, input.virtualLookupURL)
        assertEquals("visid=abc", input.cookies)
        assertTrue(input.isLoggingEnabled)

        input.log("message")

        assertEquals(listOf("message"), messages)
    }

    @Test
    fun defaultsOptionalValuesAndLog() {
        val input = RTPSServiceInput(
            httpClient = FakeHTTPClient(),
            merchantConfiguration = MerchantConfiguration(),
            rtpsData = RTPSData(),
            integrationKey = "integration-key",
            siteKey = "site-key",
            prescreenURL = prescreenURL,
            virtualLookupURL = virtualLookupURL,
        )

        input.log("confirm default no-op log is initialized")

        assertFalse(input.isLoggingEnabled)
        assertNull(input.cookies)
    }
}
