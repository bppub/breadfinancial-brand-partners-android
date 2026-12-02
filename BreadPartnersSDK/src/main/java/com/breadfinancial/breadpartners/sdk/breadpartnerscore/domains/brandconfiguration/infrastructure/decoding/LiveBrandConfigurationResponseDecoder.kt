//------------------------------------------------------------------------------
//  File:          LiveBrandConfigurationResponseDecoder.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.models.BrandConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.brandconfiguration.protocols.BrandConfigurationResponseDecoding
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.annotations.SerializedName

/**
 * Decodes the brand configuration JSON using the Android reCAPTCHA keys
 * (`rsk_*_NATIVE_ANDROID`). The iOS keys are intentionally ignored.
 *
 * Missing key values decode as empty strings. A missing `config` object
 * or malformed JSON throws [JsonParseException].
 */
internal class LiveBrandConfigurationResponseDecoder : BrandConfigurationResponseDecoding {
    override fun decode(json: String): BrandConfiguration {
        val response = Gson().fromJson(json, BrandConfigurationResponse::class.java)
            ?: throw JsonParseException("Brand configuration response is empty")
        val config = response.config
            ?: throw JsonParseException("Brand configuration response is missing 'config'")

        return BrandConfiguration(
            uatRecaptchaSiteKey = config.rskUatNativeAndroid.orEmpty(),
            stageRecaptchaSiteKey = config.rskStageNativeAndroid.orEmpty(),
            productionRecaptchaSiteKey = config.rskProdNativeAndroid.orEmpty(),
        )
    }
}

private data class BrandConfigurationResponse(
    val config: BrandConfigurationPayload? = null,
)

// Defaults mirror the Swift decoder: an absent key becomes "". Gson uses the
// no-arg constructor Kotlin generates, so the defaults apply. An explicit JSON
// null still arrives as null, so the mapped fields below call orEmpty().
private data class BrandConfigurationPayload(
    val recaptchaEnabledQA: String? = "",
    val recaptchaSiteKeyQA: String? = "",
    val recaptchaSiteKeyPROD: String? = "",
    val recaptchaEnabledPROD: String? = "",
    @SerializedName(SERIALIZED_AEM_CONTENT)
    val aemContent: String? = "",
    @SerializedName(SERIALIZED_OVERRIDE_KEY)
    val overrideKey: String? = "",
    val clientName: String? = "",
    val prodAdServerUrl: String? = "",
    val qaAdServerUrl: String? = "",
    @SerializedName(SERIALIZED_RSK_UAT_NATIVE_IOS)
    val rskUatNativeIos: String? = "",
    @SerializedName(SERIALIZED_RSK_UAT_NATIVE_ANDROID)
    val rskUatNativeAndroid: String? = "",
    @SerializedName(SERIALIZED_RSK_STAGE_NATIVE_IOS)
    val rskStageNativeIos: String? = "",
    @SerializedName(SERIALIZED_RSK_STAGE_NATIVE_ANDROID)
    val rskStageNativeAndroid: String? = "",
    @SerializedName(SERIALIZED_RSK_PROD_NATIVE_IOS)
    val rskProdNativeIos: String? = "",
    @SerializedName(SERIALIZED_RSK_PROD_NATIVE_ANDROID)
    val rskProdNativeAndroid: String? = "",
    val test: String? = "",
) {
    private companion object {
        const val SERIALIZED_AEM_CONTENT = "AEMContent"
        const val SERIALIZED_OVERRIDE_KEY = "OVERRIDE_KEY"
        const val SERIALIZED_RSK_UAT_NATIVE_IOS = "rsk_UAT_NATIVE_IOS"
        const val SERIALIZED_RSK_UAT_NATIVE_ANDROID = "rsk_UAT_NATIVE_ANDROID"
        const val SERIALIZED_RSK_STAGE_NATIVE_IOS = "rsk_STAGE_NATIVE_IOS"
        const val SERIALIZED_RSK_STAGE_NATIVE_ANDROID = "rsk_STAGE_NATIVE_ANDROID"
        const val SERIALIZED_RSK_PROD_NATIVE_IOS = "rsk_PROD_NATIVE_IOS"
        const val SERIALIZED_RSK_PROD_NATIVE_ANDROID = "rsk_PROD_NATIVE_ANDROID"
    }
}
