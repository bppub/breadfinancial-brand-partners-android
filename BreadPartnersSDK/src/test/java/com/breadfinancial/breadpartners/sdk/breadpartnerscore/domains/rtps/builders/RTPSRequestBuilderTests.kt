//------------------------------------------------------------------------------
//  File:          RTPSRequestBuilderTests.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.builders

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersBuyer
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RTPSRequestBuilderTests {
    @Test
    fun buildsPrescreenRequestWithToken() {
        val buyer = BreadPartnersBuyer(
            givenName = "Ada",
            familyName = "Lovelace",
            email = "ada@example.com",
        )
        val merchant = MerchantConfiguration(buyer = buyer)
        val data = RTPSData(screenName = "checkout")

        val request = RTPSRequestBuilder().build(
            merchantConfiguration = merchant,
            rtpsData = data,
            recaptchaToken = "token",
        )

        assertEquals("Ada", request.firstName)
        assertEquals("Lovelace", request.lastName)
        assertEquals("ada@example.com", request.emailAddress)
        assertEquals("token", request.reCaptchaToken)
        assertNull(request.prescreenId)
    }

    @Test
    fun buildsVirtualLookupWithoutPrescreenFields() {
        val merchant = MerchantConfiguration(
            buyer = BreadPartnersBuyer(givenName = "Ada"),
            channel = "online",
        )
        val data = RTPSData(prescreenId = 42L)

        val request = RTPSRequestBuilder().build(
            merchantConfiguration = merchant,
            rtpsData = data,
            recaptchaToken = "ignored",
        )

        assertEquals("42", request.prescreenId)
        assertNull(request.firstName)
        assertNull(request.reCaptchaToken)
        assertEquals("online", request.channel)
    }

    @Test
    fun emptyStoreNumberFallsBackToDefault() {
        val merchant = MerchantConfiguration(storeNumber = "")

        val request = RTPSRequestBuilder().build(
            merchantConfiguration = merchant,
            rtpsData = RTPSData(),
            recaptchaToken = "token",
        )

        assertEquals("8883", request.storeNumber)
    }
}
