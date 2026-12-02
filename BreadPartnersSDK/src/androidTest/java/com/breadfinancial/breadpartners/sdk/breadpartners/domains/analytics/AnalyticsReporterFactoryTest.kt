//------------------------------------------------------------------------------
//  File:          AnalyticsReporterFactoryTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartners.domains.analytics

import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.device.DeviceInformationProvider
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models.AnalyticsEvent
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.analytics.models.AnalyticsModels
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpoint
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.LiveAPIEndpointProvider
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.utilities.TimestampUtils
import com.breadfinancial.breadpartners.sdk.core.models.BreadPartnersEnvironment
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.Date

class AnalyticsReporterFactoryTest {
    private val endpoints = LiveAPIEndpointProvider(BreadPartnersEnvironment.STAGE)
    private val response = PlacementsResponse(placements = null, placementContent = null)
    private val factory = LiveAnalyticsReporterFactory(endpoints)

    @Test
    fun makeReporter_createsLiveAnalyticsReporter() {
        val reporter = factory.makeReporter(RecordingHTTPClient())

        assertTrue(reporter is LiveAnalyticsReporter)
    }

    @Test
    fun reportersUseTheirOwnHTTPClients() =
        runBlocking {
            val viewClient = RecordingHTTPClient()
            val clickClient = RecordingHTTPClient()
            val viewReporter = factory.makeReporter(viewClient)
            val clickReporter = factory.makeReporter(clickClient)

            viewReporter.send(AnalyticsEvent.VIEW_PLACEMENT, response)

            assertEquals(1, viewClient.requests.size)
            assertEquals(0, clickClient.requests.size)

            clickReporter.send(AnalyticsEvent.CLICK_PLACEMENT, response)

            assertEquals(1, viewClient.requests.size)
            assertEquals(1, clickClient.requests.size)
        }

    @Test
    fun failedReportDoesNotPreventAnotherReporterFromSending() =
        runBlocking {
            val failingClient = RecordingHTTPClient(error = IOException("analytics-test"))
            val succeedingClient = RecordingHTTPClient()
            val failingReporter = factory.makeReporter(failingClient)
            val succeedingReporter = factory.makeReporter(succeedingClient)

            failingReporter.send(AnalyticsEvent.VIEW_PLACEMENT, response)
            succeedingReporter.send(AnalyticsEvent.CLICK_PLACEMENT, response)

            assertEquals(1, failingClient.requests.size)
            assertEquals(1, succeedingClient.requests.size)
            assertEquals("click-placement", payload(succeedingClient).name)
        }

    @Test
    fun send_usesExpectedEndpointAndEventName() =
        runBlocking {
            val cases = listOf(
                Triple(AnalyticsEvent.VIEW_PLACEMENT, APIEndpoint.ViewPlacement, "view-placement"),
                Triple(AnalyticsEvent.CLICK_PLACEMENT, APIEndpoint.ClickPlacement, "click-placement"),
            )

            cases.forEach { (event, endpoint, expectedName) ->
                val client = RecordingHTTPClient()

                factory.makeReporter(client).send(event, response)

                assertEquals(1, client.requests.size)
                assertEquals(endpoints.url(endpoint), client.requests.first().url)
                assertEquals(expectedName, payload(client).name)
            }
        }

    @Test
    fun send_preservesTimestampDeviceContextAndPlaceholderValues() =
        runBlocking {
            val cases = listOf(AnalyticsEvent.VIEW_PLACEMENT, AnalyticsEvent.CLICK_PLACEMENT)

            cases.forEach { event ->
                val client = RecordingHTTPClient()
                val reporter = factory.makeReporter(client)
                val expectedUserAgent = DeviceInformationProvider.userAgent
                val earliestTimestamp = TimestampUtils.formattedUTCTimestamp(Date())

                reporter.send(event, response)

                val latestTimestamp = TimestampUtils.formattedUTCTimestamp(Date())
                val context = requireNotNull(payload(client).context)
                val timestamp = requireNotNull(context.timestamp)
                assertTrue(timestamp >= earliestTimestamp)
                assertTrue(timestamp <= latestTimestamp)
                assertEquals(expectedUserAgent, context.browserCtx?.userAgent)
                assertEquals("", context.apiKey)
                assertEquals("ToDO", context.trackingInfo?.sessionTrackingId)
            }
        }

    private fun payload(client: RecordingHTTPClient): AnalyticsModels.Payload {
        val body = requireNotNull(client.requests.first().body)
        return Gson().fromJson(String(body), AnalyticsModels.Payload::class.java)
    }

    /**
     * Records every request. Replies with an empty body, or throws [error] when set.
     */
    private class RecordingHTTPClient(
        private val error: Throwable? = null,
    ) : HTTPClient {
        val requests = mutableListOf<HTTPRequest>()

        override suspend fun request(request: HTTPRequest): String {
            requests += request
            error?.let { throw it }
            return ""
        }
    }
}
