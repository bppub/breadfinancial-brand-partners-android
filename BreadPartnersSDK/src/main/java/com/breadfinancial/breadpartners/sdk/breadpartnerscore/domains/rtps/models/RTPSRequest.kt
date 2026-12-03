//------------------------------------------------------------------------------
//  File:          RTPSRequest.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.utilities.CoreDefaults

/**
 * Represents the request model for an RTPS call.
 *
 * Mirrors the Swift `RTPSRequest` model in BreadPartnersCore. The platform is
 * sent as an HTTP header on Android, so it is not a field here.
 */
internal data class RTPSRequest(
    val urlPath: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val address1: String? = null,
    val country: String? = null,
    val city: String? = null,
    val state: String? = null,
    val zip: String? = null,
    var storeNumber: String = CoreDefaults.DEFAULT_STORE_NUMBER,
    val location: String? = null,
    val channel: String? = null,
    val subchannel: String? = null,
    var reCaptchaToken: String? = null,
    val mockResponse: String? = null,
    val overrideConfig: OverrideConfig? = null,
    val prescreenId: String? = null,
    val customerAcceptedOffer: Boolean? = null,
    val emailAddress: String? = null,
    val mobilePhone: String? = null,
    val alternativePhone: String? = null,
) {
    init {
        if (storeNumber.isEmpty()) storeNumber = CoreDefaults.DEFAULT_STORE_NUMBER
    }

    data class OverrideConfig(
        val enhancedPresentment: Boolean? = null,
    )
}
