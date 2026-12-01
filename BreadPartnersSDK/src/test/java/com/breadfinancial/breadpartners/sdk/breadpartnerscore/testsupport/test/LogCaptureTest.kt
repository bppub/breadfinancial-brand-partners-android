//------------------------------------------------------------------------------
//  File:          LogCaptureTest.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.LogCapture
import org.junit.Assert.assertEquals
import org.junit.Test

class LogCaptureTest {
    @Test
    fun recordsMessagesInOrder() {
        val log = LogCapture()

        log.record("headers")
        log.record("request")
        log.record("response")

        assertEquals(listOf("headers", "request", "response"), log.recordedMessages)
    }

    @Test
    fun returnsSnapshotUnaffectedByLaterRecords() {
        val log = LogCapture()
        log.record("a")
        val snapshot = log.recordedMessages

        log.record("b")

        assertEquals(listOf("a"), snapshot)
        assertEquals(listOf("a", "b"), log.recordedMessages)
    }

    @Test
    fun isThreadSafe() {
        val log = LogCapture()
        val threads = (1..8).map { t ->
            Thread { repeat(100) { log.record("$t-$it") } }
        }

        threads.forEach { it.start() }
        threads.forEach { it.join() }

        assertEquals(800, log.recordedMessages.size)
    }
}
