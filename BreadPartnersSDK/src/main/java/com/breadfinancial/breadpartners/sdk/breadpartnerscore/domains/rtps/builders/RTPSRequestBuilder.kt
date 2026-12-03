//------------------------------------------------------------------------------
//  File:          RTPSRequestBuilder.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.builders

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RTPSRequestBuilding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.utilities.CoreDefaults
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.utilities.takeIfNotEmpty

/**
 * Builds an [RTPSRequest] for the RTPS flow.
 *
 * Mirrors the Swift `RTPSRequestBuilder` struct in BreadPartnersCore.
 */
internal class RTPSRequestBuilder : RTPSRequestBuilding {
    override fun build(
        merchantConfiguration: MerchantConfiguration,
        rtpsData: RTPSData,
        recaptchaToken: String?,
    ): RTPSRequest {
        val buyer = merchantConfiguration.buyer

        if (rtpsData.prescreenId == null) {
            // Fetch PreScreen ID using the prescreen endpoint with buyer info and reCAPTCHA token.
            return RTPSRequest(
                urlPath = rtpsData.screenName.takeIfNotEmpty(),
                firstName = buyer?.givenName.takeIfNotEmpty(),
                lastName = buyer?.familyName.takeIfNotEmpty(),
                address1 = buyer?.billingAddress?.address1.takeIfNotEmpty(),
                city = buyer?.billingAddress?.locality.takeIfNotEmpty(),
                state = buyer?.billingAddress?.region.takeIfNotEmpty(),
                zip = buyer?.billingAddress?.postalCode.takeIfNotEmpty(),
                storeNumber = merchantConfiguration.storeNumber.takeIfNotEmpty() ?: CoreDefaults.DEFAULT_STORE_NUMBER,
                location = rtpsData.locationType?.value.takeIfNotEmpty(),
                channel = merchantConfiguration.channel.takeIfNotEmpty(),
                subchannel = merchantConfiguration.subchannel.takeIfNotEmpty(),
                reCaptchaToken = recaptchaToken.takeIfNotEmpty(),
                mockResponse = rtpsData.mockResponse?.value,
                overrideConfig = RTPSRequest.OverrideConfig(enhancedPresentment = true),
                customerAcceptedOffer = rtpsData.customerAcceptedOffer,
                mobilePhone = buyer?.phone.takeIfNotEmpty(),
                emailAddress = buyer?.email.takeIfNotEmpty(),
                alternativePhone = buyer?.alternativePhone.takeIfNotEmpty(),
            )
        }

        // Validate PreScreen ID using virtual lookup.
        return RTPSRequest(
            urlPath = rtpsData.screenName.takeIfNotEmpty(),
            location = rtpsData.locationType?.value.takeIfNotEmpty(),
            channel = merchantConfiguration.channel.takeIfNotEmpty(),
            subchannel = merchantConfiguration.subchannel.takeIfNotEmpty(),
            mockResponse = rtpsData.mockResponse?.value,
            overrideConfig = RTPSRequest.OverrideConfig(enhancedPresentment = true),
            prescreenId = rtpsData.prescreenId?.toString().takeIfNotEmpty(),
            customerAcceptedOffer = rtpsData.customerAcceptedOffer,
        )
    }
}
