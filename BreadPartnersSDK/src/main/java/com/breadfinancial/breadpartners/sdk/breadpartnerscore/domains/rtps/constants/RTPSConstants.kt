//------------------------------------------------------------------------------
//  File:          RTPSConstants.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.constants

/**
 * HTTP headers used for RTPS requests.
 */
internal object RTPSRequestHeaders {
    const val clientKey = "X-Client-Key"
    const val requestedWith = "X-Requested-With"
    const val xmlHttpRequest = "XMLHttpRequest"
}

/**
 * reCAPTCHA settings used before RTPS requests.
 */
internal object RTPSRecaptcha {
    const val action = "checkout"
    const val timeout: Long = 10000L
}

/**
 * Error messages and helpers used by the RTPS flow.
 */
internal object RTPSConstants {
    const val error = "Error:"

    fun apiError(message: String): String = "$error $message"

    fun catchError(message: String): String = apiError(message = message)

    const val prescreenRequiredFieldsError =
        "Error: Prescreen requires customer information: firstname, lastname, and complete billing address must be provided in MerchantConfiguration."
}

