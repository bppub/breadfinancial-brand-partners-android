//------------------------------------------------------------------------------
//  File:          HTTPDataLoadingSpyTest.kt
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
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.makeHTTPResponse
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.HTTPDataLoadingSpy
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import java.net.URL

class HTTPDataLoadingSpyTest {
    private val url = URL("https://example.com/api")

    @Test
    fun returnsConfiguredResponseAndCapturesRequest() {
        val response = makeHTTPResponse(statusCode = 201)
        val spy = HTTPDataLoadingSpy(response)
        val request = HTTPRequest(url, HTTPMethod.POST, body = """{"id":1}""".toByteArray())

        val result = runBlocking { spy.data(request) }

        assertSame(response, result)
        assertSame(request, spy.request)
    }

    @Test
    fun updatesResponseAndCapturedRequestOnSubsequentCalls() {
        val spy = HTTPDataLoadingSpy(makeHTTPResponse(body = "first"))
        val firstRequest = HTTPRequest(URL("https://example.com/first"), HTTPMethod.GET)
        val secondRequest = HTTPRequest(URL("https://example.com/second"), HTTPMethod.GET)

        val first = runBlocking { spy.data(firstRequest) }
        spy.response = makeHTTPResponse(body = "second")
        val second = runBlocking { spy.data(secondRequest) }

        assertEquals("first", first.body)
        assertEquals("second", second.body)
        assertSame(secondRequest, spy.request)
    }

    @Test
    fun recordsRequestAndThrowsConfiguredFailureUnwrapped() {
        val expected = IOException("timed out")
        val spy = HTTPDataLoadingSpy(failure = expected)
        val request = HTTPRequest(url, HTTPMethod.GET)

        try {
            runBlocking { spy.data(request) }
            fail("Expected configured transport failure")
        } catch (e: IOException) {
            assertSame(expected, e)
        }
        assertSame(request, spy.request)
    }

    @Test
    fun hasNoRequestBeforeFirstCall() {
        assertNull(HTTPDataLoadingSpy().request)
    }
}
