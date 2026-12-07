//------------------------------------------------------------------------------
//  File:          BrandConfiguration.kt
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


/**
 * Platform-independent brand configuration holding the reCAPTCHA site keys per environment.
 */
internal data class BrandConfiguration(
    val uatRecaptchaSiteKey: String,
    val stageRecaptchaSiteKey: String,
    val productionRecaptchaSiteKey: String,
) {
    /**
     * Returns the reCAPTCHA site key that matches the given [environment].
     */
    fun recaptchaSiteKey(environment: BreadPartnersEnvironment): String =
        when (environment) {
            BreadPartnersEnvironment.UAT -> uatRecaptchaSiteKey
            BreadPartnersEnvironment.STAGE -> stageRecaptchaSiteKey
            BreadPartnersEnvironment.PROD -> productionRecaptchaSiteKey
        }
}
