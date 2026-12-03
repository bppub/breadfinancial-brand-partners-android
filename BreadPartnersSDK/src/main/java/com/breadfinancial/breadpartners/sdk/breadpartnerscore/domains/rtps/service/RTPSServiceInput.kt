//------------------------------------------------------------------------------
//  File:          RTPSServiceInput.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import java.net.URL

/**
 * Everything the RTPS service needs for one execution, supplied by the caller.
 *
 * Endpoints and the reCAPTCHA site key are resolved by the SDK target so the core stays platform-neutral.
 *
 * Mirrors the Swift `RTPSServiceInput` in BreadPartnersCore.
 *
 * @property log Caller-supplied sink; the SDK logger already gates on its own logging flag.
 */
internal class RTPSServiceInput(
    val httpClient: HTTPClient,
    val merchantConfiguration: MerchantConfiguration,
    val rtpsData: RTPSData,
    val integrationKey: String,
    val siteKey: String,
    val prescreenURL: URL,
    val virtualLookupURL: URL,
    val cookies: String? = null,
    val isLoggingEnabled: Boolean = false,
    val log: (String) -> Unit = {},
)
