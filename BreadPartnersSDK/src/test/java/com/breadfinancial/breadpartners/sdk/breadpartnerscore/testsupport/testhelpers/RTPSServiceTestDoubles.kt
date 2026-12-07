//------------------------------------------------------------------------------
//  File:          RTPSServiceTestDoubles.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSResponse
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RTPSRequestBuilding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RTPSResponseDecoding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RecaptchaProviding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service.RTPSDependencies
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service.RTPSServiceInput
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersAddress
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersBuyer
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import java.net.URL

/** Records reCAPTCHA calls and returns a configured token or throws a configured error. */
internal class StubRecaptchaProvider(
    private val token: String = "recaptcha-token",
    private val error: Exception? = null,
) : RecaptchaProviding {
    var callCount = 0
        private set
    var lastSiteKey: String? = null
        private set
    var lastAction: String? = null
        private set
    var lastTimeout: Long? = null
        private set
    var lastDebug: Boolean? = null
        private set

    override suspend fun execute(
        siteKey: String,
        action: String,
        timeout: Long,
        debug: Boolean,
    ): String {
        callCount++
        lastSiteKey = siteKey
        lastAction = action
        lastTimeout = timeout
        lastDebug = debug

        error?.let { throw it }
        return token
    }
}

/** Records the recaptcha token received by each build call. */
internal class StubRTPSRequestBuilder(
    private val request: RTPSRequest = RTPSRequest(),
) : RTPSRequestBuilding {
    private val lock = Any()
    private val tokens = mutableListOf<String?>()

    val receivedTokens: List<String?>
        get() = synchronized(lock) { tokens.toList() }

    override fun build(
        merchantConfiguration: MerchantConfiguration,
        rtpsData: RTPSData,
        recaptchaToken: String?,
    ): RTPSRequest {
        synchronized(lock) { tokens += recaptchaToken }
        return request
    }
}

/** Returns a configured response model, or throws a configured error. */
internal class StubRTPSResponseDecoder(
    private val response: RTPSResponse = RTPSFixtures.Response.neutral(),
    private val error: Exception? = null,
) : RTPSResponseDecoding {
    override fun <T> decode(
        type: Class<T>,
        from: String,
    ): T {
        error?.let { throw it }
        if (type != RTPSResponse::class.java) {
            throw IllegalArgumentException("No response configured")
        }
        return type.cast(response)!!
    }
}

internal object RTPSFixtures {
    val prescreenURL: URL = URL("https://rtps.test/api/prescreen")
    val virtualLookupURL: URL = URL("https://rtps.test/api/virtual_lookup")

    enum class RequiredField { GIVEN_NAME, FAMILY_NAME, ADDRESS1, COUNTRY, LOCALITY, REGION, POSTAL_CODE }

    /** A complete merchant configuration, or one with [missing] blanked out. */
    fun merchantConfiguration(missing: RequiredField? = null): MerchantConfiguration {
        fun value(
            field: RequiredField,
            present: String,
        ): String = if (field == missing) "" else present

        return MerchantConfiguration(
            buyer = BreadPartnersBuyer(
                givenName = value(RequiredField.GIVEN_NAME, "Ada"),
                familyName = value(RequiredField.FAMILY_NAME, "Lovelace"),
                billingAddress = BreadPartnersAddress(
                    address1 = value(RequiredField.ADDRESS1, "1 Main St"),
                    country = value(RequiredField.COUNTRY, "US"),
                    locality = value(RequiredField.LOCALITY, "Columbus"),
                    region = value(RequiredField.REGION, "OH"),
                    postalCode = value(RequiredField.POSTAL_CODE, "43004"),
                ),
            ),
        )
    }

    object Response {
        fun neutral(): RTPSResponse = RTPSResponse()

        fun model(
            returnCode: String? = "01",
            prescreenId: Long? = 9001L,
            cardType: String? = "storeCard",
        ): RTPSResponse =
            RTPSResponse(
                returnCode = returnCode,
                prescreenId = prescreenId,
                cardType = cardType,
            )
    }

    fun input(
        httpClient: HTTPClient = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success(""))),
        merchantConfiguration: MerchantConfiguration = merchantConfiguration(),
        rtpsData: RTPSData,
        integrationKey: String = "integration-key",
        siteKey: String = "site-key",
        cookies: String? = null,
        isLoggingEnabled: Boolean = false,
        log: (String) -> Unit = {},
    ): RTPSServiceInput =
        RTPSServiceInput(
            httpClient = httpClient,
            merchantConfiguration = merchantConfiguration,
            rtpsData = rtpsData,
            integrationKey = integrationKey,
            siteKey = siteKey,
            prescreenURL = prescreenURL,
            virtualLookupURL = virtualLookupURL,
            cookies = cookies,
            isLoggingEnabled = isLoggingEnabled,
            log = log,
        )

    fun dependencies(
        recaptcha: StubRecaptchaProvider = StubRecaptchaProvider(),
        requestBuilder: StubRTPSRequestBuilder = StubRTPSRequestBuilder(),
        responseDecoder: StubRTPSResponseDecoder = StubRTPSResponseDecoder(),
    ): RTPSDependencies =
        RTPSDependencies(
            recaptcha = recaptcha,
            requestBuilder = requestBuilder,
            responseDecoder = responseDecoder,
        )
}
