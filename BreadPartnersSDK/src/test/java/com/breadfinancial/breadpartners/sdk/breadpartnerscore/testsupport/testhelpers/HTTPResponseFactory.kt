//------------------------------------------------------------------------------
//  File:          HTTPResponseFactory.kt
//  Author(s):     Bread Financial
//  Date:          30 November 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPResponse

/**
 * Builds an [HTTPResponse] with a successful JSON default, so tests only specify what they vary.
 */
fun makeHTTPResponse(
    body: String = """{"ok":true}""",
    statusCode: Int = 200,
    contentType: String = "application/json",
    headers: Map<String, List<String>> = emptyMap(),
): HTTPResponse =
    HTTPResponse(
        statusCode = statusCode,
        headers = headers,
        contentType = contentType,
        body = body,
    )
