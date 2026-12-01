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

import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.networking.HTTPClientFactory
import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.networking.LiveHTTPClientFactory
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpointProviding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.LiveAPIEndpointProvider
import com.breadfinancial.breadpartners.sdk.core.models.BreadPartnersEnvironment

/**
 * Holds the SDK's injectable dependencies.
 * Includes the active [environment] and networking-related dependencies.
 */
internal class SDKDependencies(
    val environment: BreadPartnersEnvironment,
    val httpClientFactory: HTTPClientFactory,
    val endpointProvider: APIEndpointProviding,
) {
    companion object {
        /**
         * Builds the production dependency graph for the given [environment].
         */
        fun live(environment: BreadPartnersEnvironment): SDKDependencies =
            SDKDependencies(
                environment = environment,
                httpClientFactory = LiveHTTPClientFactory(),
                endpointProvider = LiveAPIEndpointProvider(environment),
            )
    }
}
