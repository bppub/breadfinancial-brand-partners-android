//------------------------------------------------------------------------------
//  File:          HTTPClientSpyTest.kt
//  Author(s):     Bread Financial
//  Date:          30 November 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.test

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.HTTPClientSpy
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import java.net.URL

class HTTPClientSpyTest {
    private val url = URL("https://example.com/api")

    @Test
    fun repliesWithQueuedOutcomesInOrderAndRecordsRequests() {
        val error = IOException("boom")
        val spy = HTTPClientSpy(
            listOf(
                HTTPClientSpy.Outcome.Success("one"),
                HTTPClientSpy.Outcome.Failure(error),
                HTTPClientSpy.Outcome.Success("three"),
            ),
        )
        val first = HTTPRequest(url, HTTPMethod.GET)
        val second = HTTPRequest(url, HTTPMethod.POST)
        val third = HTTPRequest(url, HTTPMethod.PUT)

        assertEquals("one", runBlocking { spy.request(first) })
        try {
            runBlocking { spy.request(second) }
            fail("Expected queued failure")
        } catch (e: IOException) {
            assertSame(error, e)
        }
        assertEquals("three", runBlocking { spy.request(third) })

        assertEquals(3, spy.requestCount)
        assertEquals(listOf(first, second, third), spy.requests)
    }

    @Test
    fun throwsWhenNoOutcomesRemainButStillRecordsRequest() {
        val spy = HTTPClientSpy()
        val request = HTTPRequest(url, HTTPMethod.DELETE)

        try {
            runBlocking { spy.request(request) }
            fail("Expected unexpected request failure")
        } catch (e: HTTPClientSpy.UnexpectedRequestException) {
            assertEquals(
                "HTTPClientSpy received an unexpected DELETE request to https://example.com/api: no outcomes remain.",
                e.message,
            )
        }
        assertEquals(1, spy.requestCount)
        assertSame(request, spy.requests.single())
    }
}
