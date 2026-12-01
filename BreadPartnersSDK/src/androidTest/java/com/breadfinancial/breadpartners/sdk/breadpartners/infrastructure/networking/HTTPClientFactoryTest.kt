//------------------------------------------------------------------------------
//  File:          HTTPClientFactoryTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//   2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.networking

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.logging.Logger
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPDataLoading
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPResponse
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HttpURLConnectionDataLoader
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HTTPClientFactoryTest {
    @Test
    fun liveFactoryMakesHTTPClient() {
        val client = LiveHTTPClientFactory().makeClient(logger = Logger())

        assertTrue(client is LiveHTTPClient)
    }

    @Test
    fun liveFactoryDefaultsToHttpURLConnectionDataLoader() {
        val factory = LiveHTTPClientFactory()

        assertTrue(factory.dataLoader is HttpURLConnectionDataLoader)
    }

    @Test
    fun liveFactoryPersistsInjectedDataLoader() {
        val dataLoader = object : HTTPDataLoading {
            override suspend fun data(request: HTTPRequest): HTTPResponse = throw UnsupportedOperationException()
        }
        val factory = LiveHTTPClientFactory(dataLoader)

        assertSame(dataLoader, factory.dataLoader)
    }
}
