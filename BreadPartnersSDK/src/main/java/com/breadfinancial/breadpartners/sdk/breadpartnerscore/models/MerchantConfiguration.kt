//------------------------------------------------------------------------------
//  File:          MerchantConfiguration.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.utilities.CoreDefaults
import com.breadfinancial.breadpartners.sdk.core.models.BreadPartnersEnvironment

/**
 * Data model representing merchant-related configuration
 */
data class MerchantConfiguration(
    var buyer: BreadPartnersBuyer? = null,
    var loyaltyID: String? = null,
    var campaignID: String? = null,
    var storeNumber: String = CoreDefaults.DEFAULT_STORE_NUMBER,
    var departmentId: String? = null,
    var existingCardHolder: Boolean? = null,
    var cardholderTier: String? = null,
    var env: BreadPartnersEnvironment? = null,
    var cardEnv: String? = null,
    var channel: String? = null,
    var subchannel: String? = null,
    var clerkId: String? = null,
    var cardChoiceCode: String? = null,
    var overrideKey: String? = null,
    var clientVariable1: String? = null,
    var clientVariable2: String? = null,
    var clientVariable3: String? = null,
    var clientVariable4: String? = null,
    var accountId: String? = null,
    var applicationId: String? = null,
    var invoiceNumber: String? = null,
    var paymentMode: PaymentMode? = null,
    var providerConfig: Map<String, Any>? = null,
    var skipVerification: Boolean? = null,
    var custom: Map<String, Any>? = null,
) {
    init {
        if (storeNumber.isEmpty()) storeNumber = CoreDefaults.DEFAULT_STORE_NUMBER
    }

    enum class PaymentMode {
        FULL,
        SPLIT,
    }
}

/**
 * Data model representing the buyer details.
 */
data class BreadPartnersBuyer(
    var givenName: String? = null,
    var familyName: String? = null,
    var additionalName: String? = null,
    var birthDate: String? = null,
    var email: String? = null,
    var phone: String? = null,
    var alternativePhone: String? = null,
    var billingAddress: BreadPartnersAddress? = null,
    var shippingAddress: BreadPartnersAddress? = null,
)

/**
 * Data model representing a postal address.
 */
data class BreadPartnersAddress(
    var address1: String,
    var address2: String? = null,
    var country: String? = null,
    var locality: String? = null,
    var region: String? = null,
    var postalCode: String? = null,
)
