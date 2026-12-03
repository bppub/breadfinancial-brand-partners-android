//------------------------------------------------------------------------------
//  File:          RTPSResponseExtension.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.extensions

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersAddress
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersBuyer
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.networking.models.RTPSResponse

/**
 * Updates a MerchantConfiguration with buyer information from the RTPS response.
 *
 * Buyer name and billing address fields are populated only when the response
 * provides a non-null value. Existing values are otherwise preserved.
 *
 * @param merchantConfiguration The original merchant configuration.
 * @return The updated MerchantConfiguration with buyer data from the response.
 */
internal fun RTPSResponse.updateMerchantConfiguration(
    merchantConfiguration: MerchantConfiguration,
): MerchantConfiguration {
    val buyer = merchantConfiguration.buyer ?: BreadPartnersBuyer()

    this.firstName?.let { buyer.givenName = it }
    this.lastName?.let { buyer.familyName = it }
    this.middleInitial?.let { buyer.additionalName = it }

    if (this.address1 != null || this.city != null || this.state != null || this.zip != null) {
        val billingAddress = buyer.billingAddress ?: BreadPartnersAddress("")

        this.address1?.let { billingAddress.address1 = it }
        this.address2?.let { billingAddress.address2 = it }
        this.city?.let { billingAddress.locality = it }
        this.state?.let { billingAddress.region = it }
        this.zip?.let { billingAddress.postalCode = it }

        buyer.billingAddress = billingAddress
    }
    merchantConfiguration.buyer = buyer

    return merchantConfiguration
}

