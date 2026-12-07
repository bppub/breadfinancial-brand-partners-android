//------------------------------------------------------------------------------
//  File:          BrandConfigurationTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartnersSDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.models

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class BrandConfigurationTest {
    private val configuration = BrandConfiguration(
        uatRecaptchaSiteKey = "uat-key",
        stageRecaptchaSiteKey = "stage-key",
        productionRecaptchaSiteKey = "prod-key",
    )

    @Test
    fun recaptchaSiteKeyReturnsKeyForEachEnvironment() {
        assertEquals("uat-key", configuration.recaptchaSiteKey(BreadPartnersEnvironment.UAT))
        assertEquals("stage-key", configuration.recaptchaSiteKey(BreadPartnersEnvironment.STAGE))
        assertEquals("prod-key", configuration.recaptchaSiteKey(BreadPartnersEnvironment.PROD))
    }

    @Test
    fun equalConfigurationsWithSameValuesAreEqual() {
        val same = BrandConfiguration(
            uatRecaptchaSiteKey = "uat-key",
            stageRecaptchaSiteKey = "stage-key",
            productionRecaptchaSiteKey = "prod-key",
        )

        assertEquals(configuration, same)
    }

    @Test
    fun configurationsWithDifferentValuesAreNotEqual() {
        val different = configuration.copy(productionRecaptchaSiteKey = "other-key")

        assertNotEquals(configuration, different)
    }
}
