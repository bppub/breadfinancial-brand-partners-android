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
    companion object {
        private const val CONFIG_KEY = "config"
        private const val UAT_ANDROID_KEY = "rsk_UAT_NATIVE_ANDROID"
        private const val STAGE_ANDROID_KEY = "rsk_STAGE_NATIVE_ANDROID"
        private const val PROD_ANDROID_KEY = "rsk_PROD_NATIVE_ANDROID"
        private const val UAT_ANDROID_VALUE = "uat-android"
        private const val STAGE_ANDROID_VALUE = "stage-android"
        private const val PROD_ANDROID_VALUE = "prod-android"
        private const val UAT_IOS_KEY = "rsk_UAT_NATIVE_IOS"
        private const val STAGE_IOS_KEY = "rsk_STAGE_NATIVE_IOS"
        private const val PROD_IOS_KEY = "rsk_PROD_NATIVE_IOS"
        private const val UAT_IOS_VALUE = "uat-ios"
        private const val STAGE_IOS_VALUE = "stage-ios"
        private const val PROD_IOS_VALUE = "prod-ios"
    }

    private val decoder = LiveBrandConfigurationResponseDecoder()

    private val fullPayload =
        """
        {"$CONFIG_KEY":{
            "$UAT_IOS_KEY":"$UAT_IOS_VALUE",
            "$UAT_ANDROID_KEY":"$UAT_ANDROID_VALUE",
            "$STAGE_IOS_KEY":"$STAGE_IOS_VALUE",
            "$STAGE_ANDROID_KEY":"$STAGE_ANDROID_VALUE",
            "$PROD_IOS_KEY":"$PROD_IOS_VALUE",
            "$PROD_ANDROID_KEY":"$PROD_ANDROID_VALUE"
        }}
        """.trimIndent()

    @Test
    fun decodesAndroidKeysForEachEnvironment() {
        val configuration = decoder.decode(fullPayload)

        assertEquals(UAT_ANDROID_VALUE, configuration.uatRecaptchaSiteKey)
        assertEquals(STAGE_ANDROID_VALUE, configuration.stageRecaptchaSiteKey)
        assertEquals(PROD_ANDROID_VALUE, configuration.productionRecaptchaSiteKey)
    }

    @Test
    fun missingKeysDecodeAsEmptyStrings() {
        val configuration = decoder.decode("""{"$CONFIG_KEY":{}}""")

        assertEquals("", configuration.uatRecaptchaSiteKey)
        assertEquals("", configuration.stageRecaptchaSiteKey)
        assertEquals("", configuration.productionRecaptchaSiteKey)
    }

    @Test
    fun ignoresIOSKeys() {
        val configuration = decoder.decode(
            """{"$CONFIG_KEY":{"rsk_UAT_NATIVE_IOS":"uat-ios","rsk_PROD_NATIVE_IOS":"prod-ios"}}""",
        )

        assertEquals("", configuration.uatRecaptchaSiteKey)
        assertEquals("", configuration.productionRecaptchaSiteKey)
    }

    @Test
    fun explicitNullKeysDecodeAsEmptyStrings() {
        val configuration = decoder.decode(
            """{"$CONFIG_KEY":{"$UAT_ANDROID_KEY":null,"$STAGE_ANDROID_KEY":null,"$PROD_ANDROID_KEY":null}}""",
        )

        assertEquals("", configuration.uatRecaptchaSiteKey)
        assertEquals("", configuration.stageRecaptchaSiteKey)
        assertEquals("", configuration.productionRecaptchaSiteKey)
    }

    @Test
    fun partialPayloadWithAllSwiftKeysDecodes() {
        val configuration = decoder.decode(
            """
            {"$CONFIG_KEY":{
                "AEMContent":"<p>content</p>",
                "OVERRIDE_KEY":"override",
                "clientName":"client",
                "prodAdServerUrl":"https://prod",
                "qaAdServerUrl":"https://qa",
                "recaptchaEnabledQA":"true",
                "recaptchaSiteKeyQA":"qa-key",
                "recaptchaSiteKeyPROD":"prod-key",
                "recaptchaEnabledPROD":"true",
                "$STAGE_ANDROID_KEY":"$STAGE_ANDROID_VALUE",
                "test":"value"
            }}
            """.trimIndent(),
        )

        assertEquals("", configuration.uatRecaptchaSiteKey)
        assertEquals(STAGE_ANDROID_VALUE, configuration.stageRecaptchaSiteKey)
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
