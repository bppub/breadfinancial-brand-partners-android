//------------------------------------------------------------------------------
//  File:          RTPSServiceFailure.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service

/**
 * Typed failures returned by the RTPS service so the core does not depend on SDK error strings or events.
 *
 * Mirrors the Swift `RTPSServiceFailure` in BreadPartnersCore. Deviation: Swift's `NSError` is
 * represented as a Kotlin [Throwable].
 */
internal sealed interface RTPSServiceFailure {
    /** Buyer information required for a prescreen is missing or incomplete. */
    data object MissingRequiredFields : RTPSServiceFailure

    /** The API call failed with a message. */
    data class Api(
        val message: String,
    ) : RTPSServiceFailure

    /** An unexpected error occurred. */
    data class Underlying(
        val error: Throwable,
    ) : RTPSServiceFailure
}
