//------------------------------------------------------------------------------
//  File:          RTPSRequestBuilding.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration

/**
 * Builds the RTPS request for a placement.
 *
 * Mirrors the Swift `RTPSRequestBuilding` protocol in BreadPartnersCore.
 */
internal interface RTPSRequestBuilding {
    fun build(
        merchantConfiguration: MerchantConfiguration,
        rtpsData: RTPSData,
        recaptchaToken: String?,
    ): RTPSRequest
}
