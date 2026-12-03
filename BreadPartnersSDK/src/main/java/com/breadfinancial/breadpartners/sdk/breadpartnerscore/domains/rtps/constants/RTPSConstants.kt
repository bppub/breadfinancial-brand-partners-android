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
    const val CLIENT_KEY = "X-Client-Key"
    const val REQUESTED_WITH = "X-Requested-With"
    const val XML_HTTP_REQUEST = "XMLHttpRequest"
}

/**
 * reCAPTCHA settings used before RTPS requests.
 */
internal object RTPSRecaptcha {
    const val ACTION = "checkout"
    const val TIMEOUT: Long = 10000L
}

/**
 * Error messages and helpers used by the RTPS flow.
 */
internal object RTPSConstants {
    const val ERROR = "Error:"

    fun apiError(message: String): String = "$ERROR $message"

    fun catchError(message: String): String = apiError(message = message)

    const val PRESCREEN_REQUIRED_FIELDS_ERROR =
        "Error: Prescreen requires customer information: firstname, lastname, and complete billing address must be provided in MerchantConfiguration."
}
