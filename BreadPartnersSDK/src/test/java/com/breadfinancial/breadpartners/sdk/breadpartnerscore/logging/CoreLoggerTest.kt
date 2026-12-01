//------------------------------------------------------------------------------
//  File:          CoreLoggerTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.logging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreLoggerTest {
    @Test
    fun emitForwardsMessageToSink() {
        val messages = mutableListOf<String>()
        val logger = CoreLogger { messages += it }

        logger.emit("hello")

        assertEquals(listOf("hello"), messages)
    }

    @Test
    fun defaultSinkAcceptsEmittedMessage() {
        CoreLogger().emit("default sink")
    }

    @Test
    fun requestMessageSortsHeadersAndFormatsJSONBody() {
        val message = CoreLogger().requestMessage(
            url = "https://example.com/request",
            method = "POST",
            headers = mapOf("Z-Header" to "last", "A-Header" to "first"),
            body = """{"value":1}""".toByteArray(),
        )

        assertTrue(message.contains("URL     : https://example.com/request"))
        assertTrue(message.contains("Method  : POST"))
        assertTrue(message.indexOf("A-Header") < message.indexOf("Z-Header"))
        assertTrue(message.contains("\"value\": 1"))
    }

    @Test
    fun requestMessageReportsMissingHeadersAndBody() {
        val message = CoreLogger().requestMessage(
            url = "https://example.com/request",
            method = "GET",
            headers = null,
            body = null,
        )

        assertTrue(message.contains("Headers : None"))
        assertTrue(message.contains("Body    : No Body"))
    }

    @Test
    fun requestMessageTreatsPlainTextAsMissingBody() {
        val message = CoreLogger().requestMessage(
            url = "https://example.com/request",
            method = "POST",
            headers = null,
            body = "plain text".toByteArray(),
        )

        assertTrue(message.contains("Body    : No Body"))
    }

    @Test
    fun responseMessageUsesPlainTextBody() {
        val message = CoreLogger().responseMessage(
            url = "https://example.com/response",
            statusCode = 503,
            headers = emptyMap(),
            body = "unavailable".toByteArray(),
        )

        assertTrue(message.contains("Status Code : 503"))
        assertTrue(message.contains("Body        : unavailable"))
    }

    @Test
    fun responseMessageSortsHeadersAndSkipsNullKeys() {
        val message = CoreLogger().responseMessage(
            url = "https://example.com/response",
            statusCode = 200,
            headers = mapOf(
                "Z-Header" to listOf("last"),
                "A-Header" to listOf("first", "second"),
                null to listOf("HTTP/1.1 200 OK"),
            ),
            body = null,
        )

        assertTrue(message.indexOf("A-Header: first, second") < message.indexOf("Z-Header: last"))
        assertFalse(message.contains("HTTP/1.1 200 OK"))
    }

    @Test
    fun responseMessageFormatsJSONBody() {
        val message = CoreLogger().responseMessage(
            url = "https://example.com/response",
            statusCode = 200,
            headers = emptyMap(),
            body = """{"status":"ok"}""".toByteArray(),
        )

        assertTrue(message.contains("\"status\": \"ok\""))
    }

    @Test
    fun responseMessageRejectsInvalidUTF8Body() {
        val message = CoreLogger().responseMessage(
            url = "https://example.com/response",
            statusCode = 200,
            headers = emptyMap(),
            body = byteArrayOf(0xFF.toByte()),
        )

        assertTrue(message.contains("Body        : No Body"))
    }

    @Test
    fun specializedMessagesContainTheirPayloads() {
        val logger = CoreLogger()

        assertTrue(logger.loadingURLMessage("https://example.com/page").contains("https://example.com/page"))
        assertTrue(logger.reCaptchaTokenMessage("token-123").contains("token-123"))
        assertTrue(
            logger
                .applicationResultMessage(mapOf("applicationId" to "app-1"))
                .contains("Application ID     : app-1"),
        )
        assertTrue(
            logger
                .applicationResultMessage(emptyMap())
                .contains("Application ID     : N/A"),
        )
        assertTrue(logger.webAnchorsMessage("anchor-data").contains("anchor-data"))
    }
}
