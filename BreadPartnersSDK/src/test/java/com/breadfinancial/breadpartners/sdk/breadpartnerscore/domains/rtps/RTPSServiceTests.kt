//------------------------------------------------------------------------------
//  File:          RTPSServiceTests.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service.RTPSOutcome
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service.RTPSServiceFailure
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPError
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.SecurityChallengeException
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.HTTPClientSpy
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.LogCapture
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.RTPSFixtures
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.StubRTPSRequestBuilder
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.StubRTPSResponseDecoder
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers.StubRecaptchaProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Port of the Swift `RTPSServiceTests`.
 *
 * Deviation: the Swift incapsula tests for a missing HTML body or URL are not ported,
 * because [SecurityChallengeException] requires both values.
 */
class RTPSServiceTests {
    private fun service(
        recaptcha: StubRecaptchaProvider = StubRecaptchaProvider(),
        builder: StubRTPSRequestBuilder = StubRTPSRequestBuilder(),
        decoder: StubRTPSResponseDecoder = StubRTPSResponseDecoder(),
    ) = RTPSService(RTPSFixtures.dependencies(recaptcha, builder, decoder))

    // MARK: - Flow selection

    @Test
    fun batchPrescreenSkipsRecaptchaAndNetwork() =
        runBlocking {
            val recaptcha = StubRecaptchaProvider()
            val http = HTTPClientSpy()

            val outcome = service(recaptcha = recaptcha).execute(
                RTPSFixtures.input(httpClient = http, rtpsData = RTPSData(customerAcceptedOffer = true)),
            )

            assertEquals(RTPSOutcome.SkipToPlacements, outcome)
            assertEquals(0, recaptcha.callCount)
            assertEquals(0, http.requestCount)
        }

    @Test
    fun virtualLookupSkipsRecaptcha() =
        runBlocking {
            val recaptcha = StubRecaptchaProvider()
            val builder = StubRTPSRequestBuilder()

            service(recaptcha = recaptcha, builder = builder).execute(
                RTPSFixtures.input(rtpsData = RTPSData(prescreenId = 42L)),
            )

            assertEquals(0, recaptcha.callCount)
            assertEquals(listOf<String?>(null), builder.receivedTokens)
        }

    @Test
    fun prescreenRequestsTokenOnceAndForwardsItToTheBuilder() =
        runBlocking {
            val recaptcha = StubRecaptchaProvider(token = "token-123")
            val builder = StubRTPSRequestBuilder()

            service(recaptcha = recaptcha, builder = builder).execute(
                RTPSFixtures.input(rtpsData = RTPSData(), siteKey = "site-abc", isLoggingEnabled = true),
            )

            assertEquals(1, recaptcha.callCount)
            assertEquals("site-abc", recaptcha.lastSiteKey)
            assertEquals("checkout", recaptcha.lastAction)
            assertEquals(10000L, recaptcha.lastTimeout)
            assertEquals(true, recaptcha.lastDebug)
            assertEquals(listOf<String?>("token-123"), builder.receivedTokens)
        }

    @Test
    fun virtualLookupLogsThatRecaptchaWasSkipped() =
        runBlocking {
            val log = LogCapture()

            service(decoder = StubRTPSResponseDecoder(RTPSFixtures.Response.model(returnCode = "01"))).execute(
                RTPSFixtures.input(rtpsData = RTPSData(prescreenId = 42L), log = log::record),
            )

            assertEquals(
                listOf(
                    "Skipping reCaptcha token generation for virtual lookup call.",
                    "No Cookies",
                    "PreScreenID:Result: approved",
                ),
                log.recordedMessages,
            )
        }

    // MARK: - Validation

    @Test
    fun missingRequiredFieldPreventsNetworkCall() =
        runBlocking {
            RTPSFixtures.RequiredField.entries.forEach { field ->
                val log = LogCapture()
                val recaptcha = StubRecaptchaProvider()
                val http = HTTPClientSpy()

                val outcome = service(recaptcha = recaptcha).execute(
                    RTPSFixtures.input(
                        httpClient = http,
                        merchantConfiguration = RTPSFixtures.merchantConfiguration(missing = field),
                        rtpsData = RTPSData(),
                        log = log::record,
                    ),
                )

                assertEquals("Field $field", RTPSOutcome.Failure(RTPSServiceFailure.MissingRequiredFields), outcome)
                assertEquals("Field $field", 0, recaptcha.callCount)
                assertEquals("Field $field", 0, http.requestCount)
                assertEquals(listOf("Buyer information is missing or wrong."), log.recordedMessages)
            }
        }

    @Test
    fun virtualLookupSkipsValidation() =
        runBlocking {
            val http = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))

            val outcome = service().execute(
                RTPSFixtures.input(
                    httpClient = http,
                    merchantConfiguration = MerchantConfiguration(),
                    rtpsData = RTPSData(prescreenId = 42L),
                ),
            )

            assertFalse(outcome == RTPSOutcome.Failure(RTPSServiceFailure.MissingRequiredFields))
            assertEquals(1, http.requestCount)
        }

    // MARK: - Request construction

    @Test
    fun prescreenSelectsPrescreenEndpoint() =
        runBlocking {
            val http = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))

            service().execute(RTPSFixtures.input(httpClient = http, rtpsData = RTPSData()))

            assertEquals(RTPSFixtures.prescreenURL, http.requests.first().url)
        }

    @Test
    fun virtualLookupSelectsLookupEndpoint() =
        runBlocking {
            val http = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))

            service().execute(RTPSFixtures.input(httpClient = http, rtpsData = RTPSData(prescreenId = 42L)))

            assertEquals(RTPSFixtures.virtualLookupURL, http.requests.first().url)
        }

    @Test
    fun sendsIntegrationKeyAndRequestedWithHeaders() =
        runBlocking {
            val http = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))

            service().execute(
                RTPSFixtures.input(httpClient = http, rtpsData = RTPSData(), integrationKey = "key-777"),
            )

            val request = http.requests.first()
            assertEquals(HTTPMethod.POST, request.method)
            assertEquals("key-777", request.headers["X-Client-Key"])
            assertEquals("XMLHttpRequest", request.headers["X-Requested-With"])
            assertNotNull(request.body)
            assertTrue(request.body!!.isNotEmpty())
        }

    @Test
    fun forwardsCookiesWhenPresent() =
        runBlocking {
            val http = HTTPClientSpy(listOf(HTTPClientSpy.Outcome.Success("")))

            service().execute(
                RTPSFixtures.input(httpClient = http, rtpsData = RTPSData(), cookies = "visid=abc"),
            )

            assertEquals("visid=abc", http.requests.first().cookies)
        }

    // MARK: - Response interpretation

    @Test
    fun approvedResponseProceedsToPlacements() =
        runBlocking {
            val response = RTPSFixtures.Response.model(returnCode = "01", prescreenId = 9001L, cardType = "storeCard")

            val outcome = service(decoder = StubRTPSResponseDecoder(response))
                .execute(RTPSFixtures.input(rtpsData = RTPSData()))

            assertEquals(RTPSOutcome.ProceedToPlacements(response), outcome)
            assertEquals(9001L, (outcome as RTPSOutcome.ProceedToPlacements).response.prescreenId)
            assertEquals("storeCard", outcome.response.cardType)
        }

    @Test
    fun accountFoundResponseProceedsToPlacements() =
        runBlocking {
            val response = RTPSFixtures.Response.model(returnCode = "0", prescreenId = 55L)

            val outcome = service(decoder = StubRTPSResponseDecoder(response))
                .execute(RTPSFixtures.input(rtpsData = RTPSData(prescreenId = 55L)))

            assertEquals(55L, (outcome as RTPSOutcome.ProceedToPlacements).response.prescreenId)
        }

    @Test
    fun nonApprovedReturnCodeProducesNoAction() =
        runBlocking {
            listOf("10", "11", "12", "unknown").forEach { code ->
                val outcome = service(
                    decoder = StubRTPSResponseDecoder(
                        RTPSFixtures.Response.model(returnCode = code, prescreenId = 9001L),
                    ),
                ).execute(RTPSFixtures.input(rtpsData = RTPSData()))

                assertEquals("Return code $code", RTPSOutcome.NoAction, outcome)
            }
        }

    @Test
    fun missingReturnCodeDefaultsToNoAction() =
        runBlocking {
            val outcome = service(
                decoder = StubRTPSResponseDecoder(RTPSFixtures.Response.model(returnCode = null, prescreenId = 9001L)),
            ).execute(RTPSFixtures.input(rtpsData = RTPSData()))

            assertEquals(RTPSOutcome.NoAction, outcome)
        }

    @Test
    fun approvedWithoutPrescreenIdProducesNoAction() =
        runBlocking {
            val outcome = service(
                decoder = StubRTPSResponseDecoder(RTPSFixtures.Response.model(returnCode = "01", prescreenId = null)),
            ).execute(RTPSFixtures.input(rtpsData = RTPSData()))

            assertEquals(RTPSOutcome.NoAction, outcome)
        }

    // MARK: - Failure classification

    @Test
    fun networkFailureBecomesTypedApiFailure() =
        runBlocking {
            val outcome = service().execute(
                RTPSFixtures.input(
                    httpClient = HTTPClientSpy(
                        listOf(HTTPClientSpy.Outcome.Failure(HTTPError(500, "request timed out"))),
                    ),
                    rtpsData = RTPSData(),
                ),
            )

            assertEquals(RTPSOutcome.Failure(RTPSServiceFailure.Api("request timed out")), outcome)
        }

    @Test
    fun decodeFailureBecomesTypedApiFailure() =
        runBlocking {
            val outcome = service(
                decoder = StubRTPSResponseDecoder(error = IllegalStateException("malformed payload")),
            ).execute(RTPSFixtures.input(rtpsData = RTPSData()))

            assertEquals(RTPSOutcome.Failure(RTPSServiceFailure.Api("malformed payload")), outcome)
        }

    @Test
    fun recaptchaFailureBecomesTypedApiFailure() =
        runBlocking {
            val http = HTTPClientSpy()

            val outcome = service(
                recaptcha = StubRecaptchaProvider(error = IllegalStateException("token unavailable")),
            ).execute(RTPSFixtures.input(httpClient = http, rtpsData = RTPSData()))

            assertEquals(RTPSOutcome.Failure(RTPSServiceFailure.Api("token unavailable")), outcome)
            assertEquals(0, http.requestCount)
        }

    @Test
    fun incapsulaErrorBecomesChallenge() =
        runBlocking {
            val outcome = service().execute(
                RTPSFixtures.input(
                    httpClient = HTTPClientSpy(
                        listOf(
                            HTTPClientSpy.Outcome.Failure(
                                SecurityChallengeException("<html>challenge</html>", "https://challenge.test"),
                            ),
                        ),
                    ),
                    rtpsData = RTPSData(),
                ),
            )

            assertEquals(
                RTPSOutcome.Challenge(htmlContent = "<html>challenge</html>", originalURL = "https://challenge.test"),
                outcome,
            )
        }
}
