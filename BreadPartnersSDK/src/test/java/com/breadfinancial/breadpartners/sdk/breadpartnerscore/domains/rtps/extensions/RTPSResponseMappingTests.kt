//------------------------------------------------------------------------------
//  File:          RTPSResponseMappingTests.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.mapping.updateMerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersAddress
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersBuyer
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.networking.models.RTPSResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class RTPSResponseMappingTests {
    private fun response(
        firstName: String? = null,
        middleInitial: String? = null,
        lastName: String? = null,
        address1: String? = null,
        address2: String? = null,
        city: String? = null,
        state: String? = null,
        zip: String? = null,
    ) = RTPSResponse(
        returnCode = null,
        prescreenId = null,
        firstName = firstName,
        middleInitial = middleInitial,
        lastName = lastName,
        address1 = address1,
        address2 = address2,
        city = city,
        state = state,
        zip = zip,
        mobilePhone = null,
        emailAddress = null,
        alternativePhone = null,
        cardType = null,
        isExpired = null,
        hasExistingAccount = null,
        errorMessage = null,
        errorCode = null,
    )

    @Test
    fun updateMerchantConfiguration_createsBuyerAndBillingAddress_whenMissing() {
        val config = MerchantConfiguration()

        val result = response(
            firstName = "Ada",
            middleInitial = "L",
            lastName = "Lovelace",
            address1 = "1 Main St",
            address2 = "Suite 2",
            city = "Columbus",
            state = "OH",
            zip = "43004",
        ).updateMerchantConfiguration(config)

        val buyer = result.buyer
        assertEquals("Ada", buyer?.givenName)
        assertEquals("Lovelace", buyer?.familyName)
        assertEquals("L", buyer?.additionalName)
        assertEquals("1 Main St", buyer?.billingAddress?.address1)
        assertEquals("Suite 2", buyer?.billingAddress?.address2)
        assertEquals("Columbus", buyer?.billingAddress?.locality)
        assertEquals("OH", buyer?.billingAddress?.region)
        assertEquals("43004", buyer?.billingAddress?.postalCode)
    }

    @Test
    fun updateMerchantConfiguration_returnsSameInstance() {
        val config = MerchantConfiguration()

        val result = response(firstName = "Ada").updateMerchantConfiguration(config)

        assertSame(config, result)
    }

    @Test
    fun updateMerchantConfiguration_preservesExistingBuyerValues_whenResponseFieldsAreNull() {
        val config = MerchantConfiguration(
            buyer = BreadPartnersBuyer(
                givenName = "Existing",
                familyName = "Buyer",
                additionalName = "X",
            ),
        )

        val result = response().updateMerchantConfiguration(config)

        assertEquals("Existing", result.buyer?.givenName)
        assertEquals("Buyer", result.buyer?.familyName)
        assertEquals("X", result.buyer?.additionalName)
        assertNull(result.buyer?.billingAddress)
    }

    @Test
    fun updateMerchantConfiguration_overwritesOnlyNonNullFields() {
        val config = MerchantConfiguration(
            buyer = BreadPartnersBuyer(
                givenName = "Existing",
                familyName = "Buyer",
                billingAddress = BreadPartnersAddress(
                    address1 = "Old St",
                    address2 = "Old Apt",
                    locality = "Old City",
                    region = "CA",
                    postalCode = "00000",
                ),
            ),
        )

        val result = response(firstName = "New", city = "Columbus")
            .updateMerchantConfiguration(config)

        assertEquals("New", result.buyer?.givenName)
        assertEquals("Buyer", result.buyer?.familyName)
        assertEquals("Old St", result.buyer?.billingAddress?.address1)
        assertEquals("Old Apt", result.buyer?.billingAddress?.address2)
        assertEquals("Columbus", result.buyer?.billingAddress?.locality)
        assertEquals("CA", result.buyer?.billingAddress?.region)
        assertEquals("00000", result.buyer?.billingAddress?.postalCode)
    }

    @Test
    fun updateMerchantConfiguration_createsBillingAddress_whenOnlyZipProvided() {
        val config = MerchantConfiguration()

        val result = response(zip = "43004").updateMerchantConfiguration(config)

        assertEquals("", result.buyer?.billingAddress?.address1)
        assertEquals("43004", result.buyer?.billingAddress?.postalCode)
    }

    @Test
    fun updateMerchantConfiguration_doesNotCreateBillingAddress_whenNoAddressFieldsProvided() {
        val config = MerchantConfiguration()

        val result = response(firstName = "Ada", address2 = "Suite 2")
            .updateMerchantConfiguration(config)

        assertNull(result.buyer?.billingAddress)
    }
}

