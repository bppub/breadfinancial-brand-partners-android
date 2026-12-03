//------------------------------------------------------------------------------
//  File:          RTPSResponseDecoding.kt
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
 * Decodes RTPS response payloads into typed models.
 *
 * Mirrors the Swift `RTPSResponseDecoding` protocol in BreadPartnersCore.
 */
internal interface RTPSResponseDecoding {
    /**
     * @param type The model class to decode into.
     * @param from The JSON payload.
     * @return The decoded model.
     * @throws Exception when the payload cannot be decoded.
     */
    fun <T> decode(
        type: Class<T>,
        from: String,
    ): T
}
