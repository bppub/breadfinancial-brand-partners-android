//------------------------------------------------------------------------------
//  File:          RTPSOutcome.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSResponse

/**
 * The result of a single RTPS workflow execution.
 *
 * Callers own presentation and event translation; the service only reports what happened.
 *
 * Mirrors the Swift `RTPSOutcome` in BreadPartnersCore.
 */
internal sealed interface RTPSOutcome {
    /** Batch prescreen: skip the RTPS call and fetch placement data directly. */
    data object SkipToPlacements : RTPSOutcome

    /** Approved or account found with a usable prescreen id. */
    data class ProceedToPlacements(
        val response: RTPSResponse,
    ) : RTPSOutcome

    /** A non-approved outcome that intentionally produces no user-visible behavior. */
    data object NoAction : RTPSOutcome

    /** A reCAPTCHA or bot-protection challenge page must be presented. */
    data class Challenge(
        val htmlContent: String,
        val originalURL: String,
    ) : RTPSOutcome

    /** The workflow failed with the given typed failure. */
    data class Failure(
        val failure: RTPSServiceFailure,
    ) : RTPSOutcome
}
