//------------------------------------------------------------------------------
//  File:          AssertThrowsTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.test

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.assertThrows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssertThrowsTest {
    @Test
    fun passesWhenBlockThrowsRuntimeException() {
        assertThrows { throw IllegalStateException("expected") }
    }

    @Test
    fun failsWhenBlockDoesNotThrow() {
        val failure = runCatching { assertThrows {} }.exceptionOrNull()

        assertTrue(failure is AssertionError)
        assertEquals("Expected an exception to be thrown", failure?.message)
    }

    @Test
    fun propagatesNonRuntimeErrors() {
        val failure = runCatching { assertThrows { throw Error("boom") } }.exceptionOrNull()

        assertEquals("boom", failure?.message)
    }
}

