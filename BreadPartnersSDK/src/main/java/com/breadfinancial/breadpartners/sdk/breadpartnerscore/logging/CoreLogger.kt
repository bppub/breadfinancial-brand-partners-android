//------------------------------------------------------------------------------
//  File:          CoreLogger.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.logging

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

/**
 * Platform-independent log message builder. Mirrors the iOS `CoreLogger`.
 * Messages are delivered to [sink]; printing is the responsibility of the Android layer.
 *
 * Intentional deviation from Swift: JSON is pretty-printed with Gson (2-space indent, `"key": value`).
 */
internal class CoreLogger(
    private val sink: (String) -> Unit = {},
) {
    fun emit(message: String) {
        sink(message)
    }

    fun requestMessage(
        url: String,
        method: String,
        headers: Map<String, String>?,
        body: ByteArray?,
    ): String {
        val lines = mutableListOf(
            "\n--------------- Request Details ---------------",
            "URL     : $url",
            "Method  : $method",
        )
        if (headers != null) {
            lines += "Headers :"
            lines += headers.map { (key, value) -> "  $key: $value" }.sorted()
        } else {
            lines += "Headers : None"
        }
        lines += "Body    : ${formattedRequestBody(body)}"
        lines += "--------------------------------------------------\n"
        return lines.joinToString("\n")
    }

    fun responseMessage(
        url: String,
        statusCode: Int,
        headers: Map<out String?, List<String>>,
        body: ByteArray?,
    ): String {
        val lines = mutableListOf(
            "\n--------------- Response Details ---------------",
            "URL         : $url",
            "Status Code : $statusCode",
            "Headers :",
        )
        lines += headers
            .mapNotNull { (key, values) ->
                key?.let { "  $it: ${values.joinToString(", ")}" }
            }.sorted()
        lines += "Body        : ${formattedResponseBody(body)}"
        lines += "--------------------------------------------------\n"
        return lines.joinToString("\n")
    }

    fun loadingURLMessage(url: String): String =
        listOf(
            "--------------- WebView URL ---------------",
            url.trim(),
            "--------------------------------------------------",
        ).joinToString("\n")

    fun reCaptchaTokenMessage(token: String): String =
        listOf(
            "--------------- ReCAPTCHA TOKEN ---------------",
            token,
            "--------------------------------------------------",
        ).joinToString("\n")

    fun applicationResultMessage(payload: Map<String, Any?>): String {
        fun field(key: String): String = payload[key]?.toString() ?: "N/A"
        return listOf(
            "\n---------- Application Result Details ----------",
            "Application ID     : ${field("applicationId")}",
            "Call ID            : ${field("callId")}",
            "Card Type          : ${field("cardType")}",
            "Email Address      : ${field("emailAddress")}",
            "Message            : ${field("message")}",
            "Mobile Phone       : ${field("mobilePhone")}",
            "Result             : ${field("result")}",
            "Status             : ${field("status")}",
            "--------------------------------------------------\n",
        ).joinToString("\n")
    }

    fun webAnchorsMessage(data: String): String =
        listOf(
            "\n--------------- Anchors List ---------------",
            data,
            "--------------------------------------------------\n",
        ).joinToString("\n")

    private fun formattedRequestBody(body: ByteArray?): String {
        if (body == null) return NO_BODY
        val text = decodeUtf8Strict(body) ?: return NO_BODY
        val element = runCatching { JsonParser.parseString(text) }.getOrNull()
        return when (element) {
            is JsonObject, is JsonArray -> PRETTY_GSON.toJson(element)
            else -> NO_BODY
        }
    }

    private fun formattedResponseBody(body: ByteArray?): String {
        val requestFormatted = formattedRequestBody(body)
        if (requestFormatted != NO_BODY) return requestFormatted
        if (body == null) return NO_BODY
        return decodeUtf8Strict(body) ?: NO_BODY
    }

    private fun decodeUtf8Strict(bytes: ByteArray): String? =
        try {
            StandardCharsets.UTF_8
                .newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes))
                .toString()
        } catch (_: CharacterCodingException) {
            null
        }

    private companion object {
        const val NO_BODY = "No Body"
        val PRETTY_GSON = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()
    }
}
