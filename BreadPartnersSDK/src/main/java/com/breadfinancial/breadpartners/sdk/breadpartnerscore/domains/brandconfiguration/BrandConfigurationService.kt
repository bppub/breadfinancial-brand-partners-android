package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.models.BrandConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.protocols.BrandConfigurationServicing
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.service.BrandConfigurationDependencies
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpoint
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import kotlinx.coroutines.CancellationException

/**
 * Fetches and decodes the brand configuration.
 *
 * Returns `null` on any failure except cancellation, which is rethrown so
 * coroutine cancellation still propagates.
 */
internal class BrandConfigurationService(
    private val dependencies: BrandConfigurationDependencies,
) : BrandConfigurationServicing {
    override suspend fun fetch(
        brandId: String,
        httpClient: HTTPClient,
    ): BrandConfiguration? =
        try {
            val body = httpClient.request(
                HTTPRequest(
                    url = dependencies.endpointProvider.url(APIEndpoint.BrandConfig(brandId)),
                    method = HTTPMethod.GET,
                ),
            )
            dependencies.responseDecoder.decode(body)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
}
