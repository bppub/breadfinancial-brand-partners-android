//------------------------------------------------------------------------------
//  File:          RTPSDependenciesTests.kt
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
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RTPSRequestBuilding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RTPSResponseDecoding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RecaptchaProviding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import org.junit.Assert.assertSame
import org.junit.Test

class RTPSDependenciesTests {
    private class StubRecaptchaProvider : RecaptchaProviding {
        override suspend fun execute(
            siteKey: String,
            action: String,
            timeout: Long,
            debug: Boolean,
        ): String = ""
    }

    private class StubRTPSRequestBuilder : RTPSRequestBuilding {
        override fun build(
            merchantConfiguration: MerchantConfiguration,
            rtpsData: RTPSData,
            recaptchaToken: String?,
        ): RTPSRequest = RTPSRequest()
    }

    private class StubRTPSResponseDecoder : RTPSResponseDecoding {
        override fun <T> decode(
            type: Class<T>,
            from: String,
        ): T = throw UnsupportedOperationException("Not used in this test")
    }

    @Test
    fun storesInjectedDependencies() {
        val recaptcha = StubRecaptchaProvider()
        val requestBuilder = StubRTPSRequestBuilder()
        val responseDecoder = StubRTPSResponseDecoder()

        val dependencies = RTPSDependencies(
            recaptcha = recaptcha,
            requestBuilder = requestBuilder,
            responseDecoder = responseDecoder,
        )

        assertSame(recaptcha, dependencies.recaptcha)
        assertSame(requestBuilder, dependencies.requestBuilder)
        assertSame(responseDecoder, dependencies.responseDecoder)
    }
}
