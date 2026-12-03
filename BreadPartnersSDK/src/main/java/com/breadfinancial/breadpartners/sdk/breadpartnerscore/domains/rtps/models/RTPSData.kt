//------------------------------------------------------------------------------
//  File:          RTPSData.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersFinancingType
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersLocationType
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.Order

/**
 * Represents data for an RTPS call.
 *
 * Mirrors the Swift `RTPSData` model in BreadPartnersCore.
 */
internal data class RTPSData(
    var financingType: BreadPartnersFinancingType? = null,
    var order: Order? = null,
    var locationType: BreadPartnersLocationType? = null,
    var screenName: String? = null,
    var cardType: String? = null,
    var country: String? = null,
    var prescreenId: Long? = null,
    var correlationData: String? = null,
    var customerAcceptedOffer: Boolean? = null,
    var channel: String? = null,
    var subChannel: String? = null,
    var mockResponse: BreadPartnersMockOptions? = null,
)

/**
 * Enum representing mock options for supporting testing and mock configurations.
 */
internal enum class BreadPartnersMockOptions(
    val value: String,
) {
    NO_MOCK(""),
    SUCCESS("success"),
    NO_HIT("noHit"),
    MAKE_OFFER("makeOffer"),
    ACKNOWLEDGE("ackknowledge"),
    EXISTING_ACCOUNT("existingAccount"),
    EXISTING_OFFER("existingOffer"),
    NEW_OFFER("newOffer"),
    ERROR("error"),
}

