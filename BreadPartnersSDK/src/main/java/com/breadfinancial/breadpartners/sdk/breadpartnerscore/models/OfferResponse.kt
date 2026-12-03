//------------------------------------------------------------------------------
//  File:          OfferResponse.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.models

/**
 * Represents the possible offer response values sent by the WebView.
 *
 * Mirrors the Swift `OfferResponse` raw-value enum in BreadPartnersCore.
 */
internal enum class OfferResponse(
    val value: String,
) {
    /** The user accepted the offer. */
    YES("YES"),

    /** The user declined the offer. */
    NO("NO"),

    /** The user indicated this offer is not for them. */
    NOT_ME("NOT_ME"),

    /** The user abandoned the offer flow. */
    ABANDONED("ABANDONED"),

    /** The user was not eligible for the prescreen offer. */
    PRESCREEN_NO("PRESCREEN_NO"),
    ;

    companion object {
        /** Returns the response for a raw WebView value, or null when unknown. */
        fun fromValue(value: String): OfferResponse? = entries.find { it.value == value }
    }
}
