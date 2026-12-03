//------------------------------------------------------------------------------
//  File:          AnalyticsServiceTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models.AnalyticsEvent
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpoint
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpointProviding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.HTTPClientSpy
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse
import com.breadfinancial.breadpartners.sdk.utilities.Constants
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.URL

class AnalyticsServiceTest {
    private val endpointProvider = object : APIEndpointProviding {
        override fun url(endpoint: APIEndpoint): URL = URL("https://example.test/${endpoint::class.simpleName}")
    }

    @Test
    fun sendsExpectedEventToInjectedEndpointWithLegacyMethodHeadersAndPayload() {
        val httpClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))
        val service = AnalyticsService(endpointProvider)

        runBlocking {
            service.send(
                event = AnalyticsEvent.VIEW_PLACEMENT,
                httpClient = httpClient,
                placementResponse = PlacementsResponse(),
                timestamp = "ts",
                apiKey = "key",
                userAgent = "agent",
            )
        }

        assertEquals(1, httpClient.requestCount)
        val request = httpClient.requests.first()
        assertEquals(HTTPMethod.OPTIONS, request.method)
        assertEquals("https://example.test/ViewPlacement", request.url.toString())
        assertEquals(Constants.headerAuthorityValue, request.headers[Constants.headerAuthorityKey])
        assertEquals(
            Constants.headerAccessControlRequestMethodValue,
            request.headers[Constants.headerAccessControlRequestMethodKey],
        )
        val body = String(requireNotNull(request.body))
        assertTrue(body.contains("\"name\":\"view-placement\""))
        assertTrue(body.contains("\"apiKey\":\"key\""))
    }

    @Test
    fun send_usesClickEndpointForClickEvent() {
        val httpClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))
        val service = AnalyticsService(endpointProvider)

        runBlocking {
            service.send(
                event = AnalyticsEvent.CLICK_PLACEMENT,
                httpClient = httpClient,
                placementResponse = PlacementsResponse(),
                timestamp = "ts",
                apiKey = "key",
                userAgent = null,
            )
        }

        assertEquals(
            "https://example.test/ClickPlacement",
            httpClient.requests
                .first()
                .url
                .toString(),
        )
    }

    @Test
    fun swallowsNonNSErrorTransportFailure() {
        val httpClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Failure(IOException("network down"))))
        val service = AnalyticsService(endpointProvider)

        runBlocking {
            service.send(
                event = AnalyticsEvent.VIEW_PLACEMENT,
                httpClient = httpClient,
                placementResponse = PlacementsResponse(),
                timestamp = "ts",
                apiKey = "key",
                userAgent = null,
            )
        }

        assertEquals(1, httpClient.requestCount)
    }
}
