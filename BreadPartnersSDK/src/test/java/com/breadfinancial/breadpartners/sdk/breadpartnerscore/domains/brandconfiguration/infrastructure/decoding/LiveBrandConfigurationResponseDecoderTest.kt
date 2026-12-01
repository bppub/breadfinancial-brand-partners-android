//------------------------------------------------------------------------------
//  File:          LiveBrandConfigurationResponseDecoderTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.infrastructure.decoding

import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class LiveBrandConfigurationResponseDecoderTest {
    private val decoder = LiveBrandConfigurationResponseDecoder()

    private val fullPayload =
        """
        {"config":{
            "rsk_UAT_NATIVE_IOS":"uat-ios",
            "rsk_UAT_NATIVE_ANDROID":"uat-android",
            "rsk_STAGE_NATIVE_IOS":"stage-ios",
            "rsk_STAGE_NATIVE_ANDROID":"stage-android",
            "rsk_PROD_NATIVE_IOS":"prod-ios",
            "rsk_PROD_NATIVE_ANDROID":"prod-android"
        }}
        """.trimIndent()

    @Test
    fun decodesAndroidKeysForEachEnvironment() {
        val configuration = decoder.decode(fullPayload)

        assertEquals("uat-android", configuration.uatRecaptchaSiteKey)
        assertEquals("stage-android", configuration.stageRecaptchaSiteKey)
        assertEquals("prod-android", configuration.productionRecaptchaSiteKey)
    }

    @Test
    fun missingKeysDecodeAsEmptyStrings() {
        val configuration = decoder.decode("""{"config":{}}""")

        assertEquals("", configuration.uatRecaptchaSiteKey)
        assertEquals("", configuration.stageRecaptchaSiteKey)
        assertEquals("", configuration.productionRecaptchaSiteKey)
    }

    @Test
    fun ignoresIOSKeys() {
        val configuration = decoder.decode(
            """{"config":{"rsk_UAT_NATIVE_IOS":"uat-ios","rsk_PROD_NATIVE_IOS":"prod-ios"}}""",
        )

        assertEquals("", configuration.uatRecaptchaSiteKey)
        assertEquals("", configuration.productionRecaptchaSiteKey)
    }

    @Test
    fun explicitNullKeysDecodeAsEmptyStrings() {
        val configuration = decoder.decode(
            """{"config":{"rsk_UAT_NATIVE_ANDROID":null,"rsk_STAGE_NATIVE_ANDROID":null,"rsk_PROD_NATIVE_ANDROID":null}}""",
        )

        assertEquals("", configuration.uatRecaptchaSiteKey)
        assertEquals("", configuration.stageRecaptchaSiteKey)
        assertEquals("", configuration.productionRecaptchaSiteKey)
    }

    @Test
    fun partialPayloadWithAllSwiftKeysDecodes() {
        val configuration = decoder.decode(
            """
            {"config":{
                "AEMContent":"<p>content</p>",
                "OVERRIDE_KEY":"override",
                "clientName":"client",
                "prodAdServerUrl":"https://prod",
                "qaAdServerUrl":"https://qa",
                "recaptchaEnabledQA":"true",
                "recaptchaSiteKeyQA":"qa-key",
                "recaptchaSiteKeyPROD":"prod-key",
                "recaptchaEnabledPROD":"true",
                "rsk_STAGE_NATIVE_ANDROID":"stage-android",
                "test":"value"
            }}
            """.trimIndent(),
        )

        assertEquals("", configuration.uatRecaptchaSiteKey)
        assertEquals("stage-android", configuration.stageRecaptchaSiteKey)
        assertEquals("", configuration.productionRecaptchaSiteKey)
    }

    @Test
    fun missingConfigThrows() {
        assertThrows { decoder.decode("""{"other":{}}""") }
    }

    @Test
    fun emptyResponseThrows() {
        assertThrows { decoder.decode("null") }
    }

    @Test
    fun malformedJSONThrows() {
        assertThrows { decoder.decode("{not json") }
    }

    private fun assertThrows(block: () -> Unit) {
        try {
            block()
        } catch (expected: RuntimeException) {
            return
        }
        fail("Expected an exception to be thrown")
    }
}
