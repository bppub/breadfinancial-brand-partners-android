//------------------------------------------------------------------------------
//  File:          SDKDependenciesTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartners

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.breadfinancial.breadpartners.sdk.breadpartners.domains.analytics.LiveAnalyticsReporterFactory
import com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.networking.LiveHTTPClientFactory
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.BrandConfigurationService
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.service.BrandConfigurationDependencies
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersEnvironment
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpoint
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.LiveAPIEndpointProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SDKDependenciesTest {
    @Test
    fun initializerPreservesDependencies() {
        val endpointProvider = LiveAPIEndpointProvider(BreadPartnersEnvironment.STAGE)
        val httpClientFactory = LiveHTTPClientFactory()
        val brandConfigurationService = BrandConfigurationService(
            dependencies = BrandConfigurationDependencies(endpointProvider = endpointProvider),
        )
        val analyticsReporterFactory = LiveAnalyticsReporterFactory(endpointProvider)
        val dependencies = SDKDependencies(
            environment = BreadPartnersEnvironment.STAGE,
            httpClientFactory = httpClientFactory,
            endpointProvider = endpointProvider,
            brandConfigurationService = brandConfigurationService,
            analyticsReporterFactory = analyticsReporterFactory,
        )
        assertEquals(BreadPartnersEnvironment.STAGE, dependencies.environment)
        assertSame(httpClientFactory, dependencies.httpClientFactory)
        assertSame(endpointProvider, dependencies.endpointProvider)
        assertSame(brandConfigurationService, dependencies.brandConfigurationService)
        assertSame(analyticsReporterFactory, dependencies.analyticsReporterFactory)
        assertEquals(
            endpointProvider.url(APIEndpoint.Prescreen),
            dependencies.endpointProvider.url(APIEndpoint.Prescreen),
        )
    }

    @Test
    fun liveBuildsExpectedDependenciesForEnvironment() {
        val dependencies = SDKDependencies.live(BreadPartnersEnvironment.UAT)
        assertEquals(BreadPartnersEnvironment.UAT, dependencies.environment)
        assertTrue(dependencies.httpClientFactory is LiveHTTPClientFactory)
        assertTrue(dependencies.endpointProvider is LiveAPIEndpointProvider)
        assertTrue(dependencies.brandConfigurationService is BrandConfigurationService)
        assertTrue(dependencies.analyticsReporterFactory is LiveAnalyticsReporterFactory)
        assertEquals(
            "https://acquire1uat.comenity.net/api/prescreen",
            dependencies.endpointProvider.url(APIEndpoint.Prescreen).toString(),
        )
    }
}
