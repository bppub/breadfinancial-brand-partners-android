//------------------------------------------------------------------------------
//  File:          RTPSService.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.constants.RTPSRecaptcha
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.constants.RTPSRequestHeaders
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSResponse
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSResult
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service.RTPSDependencies
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service.RTPSOutcome
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service.RTPSServiceFailure
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service.RTPSServiceInput
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.validation.RTPSPrescreenValidator
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.SecurityChallengeException
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException

internal class RTPSService(
    private val dependencies: RTPSDependencies,
) {
    suspend fun execute(input: RTPSServiceInput): RTPSOutcome {
        // Batch prescreen enters with an offer already accepted, so RTPS is skipped entirely.
        if (input.rtpsData.customerAcceptedOffer == true) {
            return RTPSOutcome.SkipToPlacements
        }

        val isPrescreen = input.rtpsData.prescreenId == null

        if (isPrescreen && !RTPSPrescreenValidator.hasRequiredFields(input.merchantConfiguration)) {
            input.log("Buyer information is missing or wrong.")
            return RTPSOutcome.Failure(RTPSServiceFailure.MissingRequiredFields)
        }

        return try {
            val recaptchaToken = recaptchaToken(input, isPrescreen)

            input.log(
                input.cookies?.let { "Attaching cookies to RTPS request: $it" } ?: "No Cookies",
            )

            val request = dependencies.requestBuilder.build(
                merchantConfiguration = input.merchantConfiguration,
                rtpsData = input.rtpsData,
                recaptchaToken = recaptchaToken,
            )

            val data = input.httpClient.request(
                HTTPRequest(
                    url = if (isPrescreen) input.prescreenURL else input.virtualLookupURL,
                    method = HTTPMethod.POST,
                    headers = mapOf(
                        RTPSRequestHeaders.CLIENT_KEY to input.integrationKey,
                        RTPSRequestHeaders.REQUESTED_WITH to RTPSRequestHeaders.XML_HTTP_REQUEST,
                    ),
                    cookies = input.cookies,
                    body = Gson().toJson(request).toByteArray(),
                ),
            )

            val response = dependencies.responseDecoder.decode(RTPSResponse::class.java, data)

            val result = RTPSResult.fromReturnCode(response.returnCode)

            input.log("PreScreenID:Result: ${logName(result)}")

            // A silent flow: anything other than an approval with a prescreen id produces no UI.
            val isProceedable = result == RTPSResult.APPROVED || result == RTPSResult.ACCOUNT_FOUND
            if (!isProceedable || response.prescreenId == null) {
                RTPSOutcome.NoAction
            } else {
                RTPSOutcome.ProceedToPlacements(response)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            mapErrorToOutcome(error)
        }
    }

    private suspend fun recaptchaToken(
        input: RTPSServiceInput,
        isPrescreen: Boolean,
    ): String? {
        if (!isPrescreen) {
            input.log("Skipping reCaptcha token generation for virtual lookup call.")
            return null
        }

        return dependencies.recaptcha.execute(
            siteKey = input.siteKey,
            action = RTPSRecaptcha.ACTION,
            timeout = RTPSRecaptcha.TIMEOUT,
            debug = input.isLoggingEnabled,
        )
    }

    private fun logName(result: RTPSResult): String =
        when (result) {
            RTPSResult.ACCOUNT_FOUND -> "accountFound"
            RTPSResult.APPROVED -> "approved"
            RTPSResult.NO_HIT -> "noHit"
            RTPSResult.MAKE_OFFER -> "makeOffer"
            RTPSResult.ACKNOWLEDGE -> "acknowledge"
        }

    private fun mapErrorToOutcome(error: Exception): RTPSOutcome {
        if (error is SecurityChallengeException) {
            return RTPSOutcome.Challenge(htmlContent = error.htmlContent, originalURL = error.url)
        }

        val message = error.message
            ?: return RTPSOutcome.Failure(RTPSServiceFailure.Underlying(error))

        return RTPSOutcome.Failure(RTPSServiceFailure.Api(message))
    }
}
