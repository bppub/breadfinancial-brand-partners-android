//------------------------------------------------------------------------------
//  File:          BrandConfigurationServicing.kt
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
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient

/**
 * Fetches the brand configuration for a brand.
 *
 * Returns `null` when the request or decoding fails.
 */
internal interface BrandConfigurationServicing {
    suspend fun fetch(
        brandId: String,
        httpClient: HTTPClient,
    ): BrandConfiguration?
}

