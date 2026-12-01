//------------------------------------------------------------------------------
//  File:          BrandConfigurationDependenciesTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.service

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.BrandConfigurationService
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.infrastructure.decoding.LiveBrandConfigurationResponseDecoder
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpoint
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpointProviding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URL

class BrandConfigurationDependenciesTest {
    private val endpointProvider = object : APIEndpointProviding {
        override fun url(endpoint: APIEndpoint): URL = URL("https://brands.test/config")
    }

    @Test
    fun initializerKeepsEndpointProviderAndDefaultsLiveDecoder() {
        val dependencies = BrandConfigurationDependencies(endpointProvider = endpointProvider)

        assertSame(endpointProvider, dependencies.endpointProvider)
        assertTrue(dependencies.responseDecoder is LiveBrandConfigurationResponseDecoder)
    }

    @Test
    fun serviceWithDefaultDecoderDecodesLivePayload() =
        runBlocking {
            val service = BrandConfigurationService(
                BrandConfigurationDependencies(endpointProvider = endpointProvider),
            )
            val httpClient = object : HTTPClient {
                override suspend fun request(request: HTTPRequest): String =
                    """{"config":{"rsk_STAGE_NATIVE_ANDROID":"stage-key"}}"""
            }

            val configuration = service.fetch("brand-key", httpClient)

            assertEquals("stage-key", configuration?.stageRecaptchaSiteKey)
        }
}
