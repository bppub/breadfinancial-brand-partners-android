//------------------------------------------------------------------------------
//  File:          BrandConfigurationDependencies.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.service

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.infrastructure.decoding.LiveBrandConfigurationResponseDecoder
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.protocols.BrandConfigurationResponseDecoding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpointProviding

internal class BrandConfigurationDependencies(
    val endpointProvider: APIEndpointProviding,
    val responseDecoder: BrandConfigurationResponseDecoding = LiveBrandConfigurationResponseDecoder(),
)

