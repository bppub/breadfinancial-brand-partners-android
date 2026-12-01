//------------------------------------------------------------------------------
//  File:          BrandConfigurationServiceTest.kt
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
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.models.BrandConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.protocols.BrandConfigurationResponseDecoding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpoint
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpointProviding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import java.net.URL

class BrandConfigurationServiceTest {
    private val configuration = BrandConfiguration(
        uatRecaptchaSiteKey = "uat-key",
        stageRecaptchaSiteKey = "stage-key",
        productionRecaptchaSiteKey = "prod-key",
    )

    private val endpointProvider = FakeEndpointProvider()

    @Test
    fun fetchRequestsBrandConfigWithGetAndDecodesBody() =
        runBlocking {
            val client = FakeHTTPClient(response = "body")
            val decoder = FakeDecoder(result = configuration)
            val service = service(decoder = decoder)

            val result = service.fetch("brand-1", client)

            assertSame(configuration, result)
            assertEquals("https://brands.test/brands/brand-1/config", client.lastRequest?.url.toString())
            assertEquals(HTTPMethod.GET, client.lastRequest?.method)
            assertEquals("body", decoder.lastInput)
        }

    @Test
    fun fetchReturnsNullWhenRequestFails() =
        runBlocking {
            val service = service(decoder = FakeDecoder(result = configuration))

            assertNull(service.fetch("brand-1", FailingHTTPClient()))
        }

    @Test
    fun fetchReturnsNullWhenDecodingFails() =
        runBlocking {
            val service = service(decoder = FailingDecoder())

            assertNull(service.fetch("brand-1", FakeHTTPClient(response = "bad")))
        }

    @Test
    fun fetchRethrowsCancellation() {
        val service = service(decoder = FakeDecoder(result = configuration))
        try {
            runBlocking { service.fetch("brand-1", CancellingHTTPClient()) }
        } catch (expected: CancellationException) {
            return
        }
        fail("Expected CancellationException to be rethrown")
    }

    private fun service(decoder: BrandConfigurationResponseDecoding) =
        BrandConfigurationService(
            BrandConfigurationDependencies(
                endpointProvider = endpointProvider,
                responseDecoder = decoder,
            ),
        )

    private class FakeEndpointProvider : APIEndpointProviding {
        override fun url(endpoint: APIEndpoint): URL =
            URL("https://brands.test/brands/${(endpoint as APIEndpoint.BrandConfig).brandId}/config")
    }

    private class FakeHTTPClient(
        private val response: String,
    ) : HTTPClient {
        var lastRequest: HTTPRequest? = null

        override suspend fun request(request: HTTPRequest): String {
            lastRequest = request
            return response
        }
    }

    private class FailingHTTPClient : HTTPClient {
        override suspend fun request(request: HTTPRequest): String = throw IOException("network down")
    }

    private class CancellingHTTPClient : HTTPClient {
        override suspend fun request(request: HTTPRequest): String = throw CancellationException("cancelled")
    }

    private class FakeDecoder(
        private val result: BrandConfiguration,
    ) : BrandConfigurationResponseDecoding {
        var lastInput: String? = null

        override fun decode(json: String): BrandConfiguration {
            lastInput = json
            return result
        }
    }

    private class FailingDecoder : BrandConfigurationResponseDecoding {
        override fun decode(json: String): BrandConfiguration = throw IllegalArgumentException("bad json")
    }
}
