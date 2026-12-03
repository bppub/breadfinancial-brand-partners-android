//------------------------------------------------------------------------------
//  File:          RTPSPrescreenValidator.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.validation

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration

/**
 * Validates that a MerchantConfiguration contains the data required for an RTPS prescreen.
 *
 * Mirrors the Swift `RTPSPrescreenValidator` in BreadPartnersCore.
 */
internal object RTPSPrescreenValidator {
    /**
     * Prescreen requires first name, last name, and a complete billing address.
     *
     * @param merchantConfiguration The configuration to validate.
     * @return true when all required fields are present and non-empty.
     */
    internal fun hasRequiredFields(merchantConfiguration: MerchantConfiguration): Boolean {
        val buyer = merchantConfiguration.buyer ?: return false
        val billingAddress = buyer.billingAddress ?: return false

        return !buyer.givenName.isNullOrEmpty() &&
            !buyer.familyName.isNullOrEmpty() &&
            billingAddress.address1.isNotEmpty() &&
            !billingAddress.country.isNullOrEmpty() &&
            !billingAddress.locality.isNullOrEmpty() &&
            !billingAddress.region.isNullOrEmpty() &&
            !billingAddress.postalCode.isNullOrEmpty()
    }
}
