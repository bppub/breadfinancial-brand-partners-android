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
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.HTTPClientSpy
import com.breadfinancial.breadpartners.sdk.networking.models.MetadataModel
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementContentModel
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsModel
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse
import com.breadfinancial.breadpartners.sdk.networking.models.RenderContextModel
import com.breadfinancial.breadpartners.sdk.utilities.Constants
import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Ignore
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

    @Test
    fun sendsEachEventToItsEndpointWithWireName() {
        AnalyticsEvent.values().forEach { event ->
            val httpClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))

            send(httpClient, event)

            val request = httpClient.requests.first()
            assertEquals("https://example.test/${event.endpoint::class.simpleName}", request.url.toString())
            val name = JsonParser
                .parseString(String(requireNotNull(request.body)))
                .asJsonObject
                .get("name")
                .asString
            assertEquals(event.value, name)
        }
    }

    @Test
    fun sendsExactHeaderSet() {
        val httpClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))

        send(httpClient, AnalyticsEvent.VIEW_PLACEMENT)

        assertEquals(
            mapOf(
                "authority" to "metrics.kmsmep.com",
                "Accept" to "*/*",
                "Accept-Encoding" to "gzip, deflate, br, zstd",
                "Accept-Language" to "en-GB,en-US;q=0.9,en;q=0.8",
                "Access-Control-Request-Headers" to "content-type",
                "Access-Control-Request-Method" to "POST",
            ),
            httpClient.requests.first().headers,
        )
    }

    @Test
    fun payloadBodyMatchesBuilderOutput() {
        val httpClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))
        val response = placementResponse()

        runBlocking {
            AnalyticsService(endpointProvider).send(
                event = AnalyticsEvent.CLICK_PLACEMENT,
                httpClient = httpClient,
                placementResponse = response,
                timestamp = "timestamp",
                apiKey = "key",
                userAgent = "device",
            )
        }

        val expected = AnalyticsPayloadBuilder().build(
            name = "click-placement",
            placementResponse = response,
            timestamp = "timestamp",
            apiKey = "key",
            userAgent = "device",
        )
        val body = String(requireNotNull(httpClient.requests.first().body))
        assertEquals(JsonParser.parseString(Gson().toJson(expected)), JsonParser.parseString(body))
    }

    @Test
    fun swallowsEveryFailureTypeAndAllowsSubsequentEvents() {
        val errors = listOf(IOException("network down"), IllegalStateException("bad state"), RuntimeException("boom"))
        errors.forEach { error ->
            val httpClient = HTTPClientSpy(
                listOf(HTTPClientSpy.Outcome.Failure(error), HTTPClientSpy.Outcome.Success("")),
            )

            send(httpClient, AnalyticsEvent.CLICK_PLACEMENT, timestamp = "first")
            send(httpClient, AnalyticsEvent.VIEW_PLACEMENT, timestamp = "second", apiKey = "next-key")

            assertEquals(2, httpClient.requestCount)
            val payload = JsonParser
                .parseString(String(requireNotNull(httpClient.requests.last().body)))
                .asJsonObject
            assertEquals("view-placement", payload.get("name").asString)
            assertEquals(
                "next-key",
                payload.getAsJsonObject("context").get("apiKey").asString,
            )
        }
    }

    @Test
    fun ignoresResponseBodyWithoutAdditionalRequests() {
        listOf("", "not JSON", "[]", "null").forEach { responseBody ->
            val httpClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success(responseBody)))

            send(httpClient, AnalyticsEvent.VIEW_PLACEMENT)

            assertEquals(1, httpClient.requestCount)
        }
    }

    @Test
    fun sharedServiceUsesTheClientSuppliedForEachOperation() {
        val service = AnalyticsService(endpointProvider)
        val viewClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))
        val clickClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))

        send(viewClient, AnalyticsEvent.VIEW_PLACEMENT, service = service)
        send(clickClient, AnalyticsEvent.CLICK_PLACEMENT, service = service)

        assertEquals(1, viewClient.requestCount)
        assertEquals(1, clickClient.requestCount)
        assertEquals(
            "https://example.test/ViewPlacement",
            viewClient.requests
                .first()
                .url
                .toString(),
        )
        assertEquals(
            "https://example.test/ClickPlacement",
            clickClient.requests
                .first()
                .url
                .toString(),
        )
    }

    @Test
    fun eventWireValuesAreExact() {
        assertEquals(
            setOf("view-placement", "click-placement"),
            AnalyticsEvent.values().map { it.value }.toSet(),
        )
    }

    private fun send(
        httpClient: HTTPClient,
        event: AnalyticsEvent,
        timestamp: String = "ts",
        apiKey: String = "key",
        service: AnalyticsService = AnalyticsService(endpointProvider),
    ) {
        runBlocking {
            service.send(
                event = event,
                httpClient = httpClient,
                placementResponse = PlacementsResponse(),
                timestamp = timestamp,
                apiKey = apiKey,
                userAgent = null,
            )
        }
    }

    private fun placementResponse() =
        PlacementsResponse(
            placements = listOf(
                PlacementsModel(
                    id = "placement-1",
                    renderContext = RenderContextModel(LOCATION = "home", SDK_TID = "tid-1"),
                ),
            ),
            placementContent = listOf(
                PlacementContentModel(
                    id = "content-1",
                    contentType = "html",
                    metadata = MetadataModel(placementId = "placement-1", templateId = "template"),
                ),
            ),
        )
}
