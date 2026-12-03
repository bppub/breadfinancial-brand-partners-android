//------------------------------------------------------------------------------
//  File:          RecaptchaProviding.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols

/**
 * Executes a reCAPTCHA challenge and returns the resulting token.
 *
 * Mirrors the Swift `RecaptchaProviding` protocol in BreadPartnersCore.
 * An empty token means no reCAPTCHA client was available.
 */
internal interface RecaptchaProviding {
    /**
     * @param siteKey The reCAPTCHA site key.
     * @param action The reCAPTCHA action name.
     * @param timeout The execution timeout in milliseconds.
     * @param debug When true, the token is logged.
     * @return The reCAPTCHA token, or an empty string if no client is available.
     * @throws Exception when client creation or execution fails.
     */
    suspend fun execute(
        siteKey: String,
        action: String,
        timeout: Long,
        debug: Boolean,
    ): String
}
