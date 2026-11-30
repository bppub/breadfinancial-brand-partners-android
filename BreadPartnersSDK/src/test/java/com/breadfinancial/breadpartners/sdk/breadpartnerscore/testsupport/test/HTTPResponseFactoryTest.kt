//------------------------------------------------------------------------------
//  File:          HTTPResponseFactoryTest.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.makeHTTPResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HTTPResponseFactoryTest {
    @Test
    fun makeHTTPResponseDefaultsToSuccessfulJSON() {
        val response = makeHTTPResponse()

        assertEquals(200, response.statusCode)
        assertEquals("application/json", response.contentType)
        assertEquals("""{"ok":true}""", response.body)
        assertTrue(response.headers.isEmpty())
    }

    @Test
    fun makeHTTPResponseAppliesOverrides() {
        val response = makeHTTPResponse(
            body = "<html/>",
            statusCode = 503,
            contentType = "text/html",
            headers = mapOf("X-Test" to listOf("1")),
        )

        assertEquals(503, response.statusCode)
        assertEquals("text/html", response.contentType)
        assertEquals("<html/>", response.body)
        assertEquals(listOf("1"), response.headers["X-Test"])
    }
}
