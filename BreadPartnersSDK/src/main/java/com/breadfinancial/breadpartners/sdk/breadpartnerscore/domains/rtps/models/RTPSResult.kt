//------------------------------------------------------------------------------
//  File:          RTPSResult.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models

/**
 * Result of an RTPS check, derived from the API return code.
 *
 * Mirrors the Swift `RTPSResult` enum in BreadPartnersCore.
 */
internal enum class RTPSResult {
    /** Account found from virtual lookup. */
    ACCOUNT_FOUND,

    /** Has been pre-approved. */
    APPROVED,

    /** No match, or an unrecognized return code. */
    NO_HIT,

    /** Not pre-approved but should/could apply. */
    MAKE_OFFER,

    /** Not pre-approved, acknowledgement required. */
    ACKNOWLEDGE,
    ;

    companion object {
        private val returnCodeMap: Map<String, RTPSResult> = mapOf(
            "0" to ACCOUNT_FOUND,
            "01" to APPROVED,
            "10" to NO_HIT,
            "11" to MAKE_OFFER,
            "12" to ACKNOWLEDGE,
        )

        /** Maps an API return code to a result. Null, blank, and unknown codes map to [NO_HIT]. */
        fun fromReturnCode(returnCode: String?): RTPSResult {
            if (returnCode.isNullOrBlank()) return NO_HIT
            return returnCodeMap[returnCode] ?: NO_HIT
        }
    }
}

