//------------------------------------------------------------------------------
//  File:          AssertThrows.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers

import org.junit.Assert.fail

/**
 * Asserts that [block] throws a [RuntimeException]. Fails the test otherwise.
 */
fun assertThrows(block: () -> Unit) {
    try {
        block()
    } catch (expected: RuntimeException) {
        return
    }
    fail("Expected an exception to be thrown")
}

