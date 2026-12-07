//------------------------------------------------------------------------------
//  File:          SDKDependencies.kt
//  Author(s):     Bread Financial
//  Date:          30 November 2026
//
//  Descriptions:  This file is part of the BreadPartnersSDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartners

import com.breadfinancial.breadpartners.sdk.breadpartners.domains.analytics.AnalyticsReporterFactory
import com.breadfinancial.breadpartners.sdk.breadpartners.domains.analytics.LiveAnalyticsReporterFactory
import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.networking.HTTPClientFactory
import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.networking.LiveHTTPClientFactory
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.BrandConfigurationService
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.protocols.BrandConfigurationServicing
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.service.BrandConfigurationDependencies
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersEnvironment
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpointProviding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.LiveAPIEndpointProvider

/**
 * Holds the SDK's injectable dependencies.
 * Includes the active [environment], networking-related dependencies, the brand configuration service,
 * and the analytics reporter factory.
 */
internal class SDKDependencies(
    val environment: BreadPartnersEnvironment,
    val httpClientFactory: HTTPClientFactory,
    val endpointProvider: APIEndpointProviding,
    val brandConfigurationService: BrandConfigurationServicing,
    val analyticsReporterFactory: AnalyticsReporterFactory,
) {
    companion object {
        /**
         * Builds the production dependency graph for the given [environment].
         */
        fun live(environment: BreadPartnersEnvironment): SDKDependencies {
            val endpointProvider = LiveAPIEndpointProvider(environment)
            return SDKDependencies(
                environment = environment,
                httpClientFactory = LiveHTTPClientFactory(),
                endpointProvider = endpointProvider,
                brandConfigurationService = BrandConfigurationService(
                    dependencies = BrandConfigurationDependencies(
                        endpointProvider = endpointProvider,
                    ),
                ),
                analyticsReporterFactory = LiveAnalyticsReporterFactory(endpointProvider),
            )
        }
    }
}
