//------------------------------------------------------------------------------
//  File:          BrandConfigurationResponseDecoding.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartnersSDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.protocols

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.models.BrandConfiguration

/**
 * Decodes a raw brand configuration JSON response into a [BrandConfiguration].
 *
 * Throws an exception when the JSON is malformed or missing required data.
 */
internal interface BrandConfigurationResponseDecoding {
    fun decode(json: String): BrandConfiguration
}

