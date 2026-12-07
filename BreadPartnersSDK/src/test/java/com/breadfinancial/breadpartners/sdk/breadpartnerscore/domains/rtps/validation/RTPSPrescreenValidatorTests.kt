//------------------------------------------------------------------------------
//  File:          RTPSPrescreenValidatorTests.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersAddress
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersBuyer
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RTPSPrescreenValidatorTests {
    private enum class RequiredField {
        GIVEN_NAME,
        FAMILY_NAME,
        ADDRESS1,
        COUNTRY,
        LOCALITY,
        REGION,
        POSTAL_CODE,
    }

    private fun completeConfiguration() =
        MerchantConfiguration(
            buyer = BreadPartnersBuyer(
                givenName = "Ada",
                familyName = "Lovelace",
                billingAddress = BreadPartnersAddress(
                    address1 = "1 Main St",
                    country = "US",
                    locality = "Columbus",
                    region = "OH",
                    postalCode = "43004",
                ),
            ),
        )

    private fun configurationMissing(
        field: RequiredField,
        value: String?,
    ): MerchantConfiguration {
        val config = completeConfiguration()
        val buyer = requireNotNull(config.buyer)
        val address = requireNotNull(buyer.billingAddress)
        when (field) {
            RequiredField.GIVEN_NAME -> buyer.givenName = value
            RequiredField.FAMILY_NAME -> buyer.familyName = value
            RequiredField.ADDRESS1 -> address.address1 = value.orEmpty()
            RequiredField.COUNTRY -> address.country = value
            RequiredField.LOCALITY -> address.locality = value
            RequiredField.REGION -> address.region = value
            RequiredField.POSTAL_CODE -> address.postalCode = value
        }
        return config
    }

    @Test
    fun hasRequiredFields_acceptsCompleteBuyerInformation() {
        assertTrue(RTPSPrescreenValidator.hasRequiredFields(completeConfiguration()))
    }

    @Test
    fun hasRequiredFields_rejectsNullRequiredField() {
        RequiredField.values().forEach { field ->
            val config = configurationMissing(field, null)
            assertFalse("Expected rejection when $field is null", RTPSPrescreenValidator.hasRequiredFields(config))
        }
    }

    @Test
    fun hasRequiredFields_rejectsEmptyRequiredField() {
        RequiredField.entries.forEach { field ->
            val config = configurationMissing(field, "")
            assertFalse("Expected rejection when $field is empty", RTPSPrescreenValidator.hasRequiredFields(config))
        }
    }

    @Test
    fun hasRequiredFields_rejectsMissingBuyer() {
        assertFalse(RTPSPrescreenValidator.hasRequiredFields(MerchantConfiguration()))
    }

    @Test
    fun hasRequiredFields_rejectsMissingBillingAddress() {
        val config = MerchantConfiguration(
            buyer = BreadPartnersBuyer(givenName = "Ada", familyName = "Lovelace"),
        )
        assertFalse(RTPSPrescreenValidator.hasRequiredFields(config))
    }
}
