//------------------------------------------------------------------------------
//  File:          RTPSResponse.kt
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
 * Represents the response from an RTPS call.
 *
 * Mirrors the Swift `RTPSResponse` model in BreadPartnersCore.
 */
internal data class RTPSResponse(
    val returnCode: String? = null,
    val prescreenId: Long? = null,
    val firstName: String? = null,
    val middleInitial: String? = null,
    val lastName: String? = null,
    val address1: String? = null,
    val address2: String? = null,
    val city: String? = null,
    val state: String? = null,
    val zip: String? = null,
    val cardType: String? = null,
    val isExpired: Boolean? = null,
    val hasExistingAccount: Boolean? = null,
    val errorMessage: String? = null,
    val errorCode: Int? = null,
)

