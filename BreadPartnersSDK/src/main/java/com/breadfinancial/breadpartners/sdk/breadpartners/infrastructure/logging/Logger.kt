//------------------------------------------------------------------------------
//  File:          Logger.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartners.infrastructure.logging

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.logging.CoreLogger
import com.breadfinancial.breadpartners.sdk.core.models.BreadPartnerEvent
import com.breadfinancial.breadpartners.sdk.htmlhandling.uicomponents.models.PopupPlacementModel
import com.breadfinancial.breadpartners.sdk.htmlhandling.uicomponents.models.TextPlacementModel

/**
 * Android logging facade. Mirrors the iOS `Logger`: holds the enabled flag and event callback,
 * delegates message formatting to [CoreLogger], and owns the placement-model logs that read Android types.
 */
internal class Logger {
    companion object {
        val shared: Logger = Logger()
        private val DASH_FIFTY = "-".repeat(50)
        private val DASH_TEN = "-".repeat(10)
    }

    private var isLoggingEnabled: Boolean = false
    private var callback: (BreadPartnerEvent) -> Unit = {}
    private val coreLogger = CoreLogger(sink = ::publish)

    fun setLogging(enabled: Boolean) {
        isLoggingEnabled = enabled
    }

    fun setCallback(newCallback: (BreadPartnerEvent) -> Unit) {
        callback = newCallback
    }

    fun debugPrint(
        vararg items: Any?,
        separator: String = " ",
    ) {
        if (!isLoggingEnabled) return
        coreLogger.emit(items.joinToString(separator))
    }

    fun printLog(message: String) {
        if (!isLoggingEnabled) return
        coreLogger.emit(message)
    }

    fun logRequestDetails(
        url: String,
        method: String,
        headers: Map<String, String>?,
        body: ByteArray?,
    ) {
        if (!isLoggingEnabled) return
        printLog(coreLogger.requestMessage(url, method, headers, body))
    }

    fun logResponseDetails(
        url: String,
        statusCode: Int,
        headers: Map<out String?, List<String>>,
        body: ByteArray?,
    ) {
        if (!isLoggingEnabled) return
        printLog(coreLogger.responseMessage(url, statusCode, headers, body))
    }

    fun logLoadingURL(url: String) {
        if (!isLoggingEnabled) return
        printLog(coreLogger.loadingURLMessage(url))
    }

    fun logReCaptchaToken(token: String) {
        if (!isLoggingEnabled) return
        printLog(coreLogger.reCaptchaTokenMessage(token))
    }

    fun logApplicationResultDetails(payload: Map<String, Any?>) {
        if (!isLoggingEnabled) return
        printLog(coreLogger.applicationResultMessage(payload))
    }

    fun printWebAnchorLogs(data: String) {
        if (!isLoggingEnabled) return
        printLog(coreLogger.webAnchorsMessage(data))
    }

    fun logTextPlacementModelDetails(model: TextPlacementModel) {
        if (!isLoggingEnabled) return
        val lines = mutableListOf<String>()
        lines += "\n$DASH_TEN Text Placement Model Details $DASH_TEN"
        lines += "Action Type       : ${model.actionType ?: "N/A"}"
        lines += "Action Target     : ${model.actionTarget ?: "N/A"}"
        lines += "Content Text      : ${model.contentText ?: "N/A"}"
        lines += "Action Link       : ${model.actionLink ?: "N/A"}"
        lines += "Action Content ID : ${model.actionContentId ?: "N/A"}"
        model.htmlContent?.let { lines += "HTML Content      : $it" }
        lines += "$DASH_FIFTY\n"
        printLog(lines.joinToString("\n"))
    }

    fun logPopupPlacementModelDetails(model: PopupPlacementModel) {
        if (!isLoggingEnabled) return
        val lines = mutableListOf<String>()
        lines += "\n$DASH_TEN Popup Placement Model Details $DASH_TEN"
        lines += "Overlay Type                  : ${model.overlayType}"
        lines += "Location                      : ${model.location}"
        lines += "Brand Logo URL                : ${model.brandLogoUrl}"
        lines += "WebView URL                   : ${model.webViewUrl}"
        lines += "Overlay Title                 : ${model.overlayTitle}"
        lines += "Overlay Subtitle              : ${model.overlaySubtitle}"
        lines += "Overlay Container Bar Heading : ${model.overlayContainerBarHeading}"
        lines += "Body Header                   : ${model.bodyHeader}"
        lines += "Disclosure                    : ${model.disclosure}"

        val button = model.primaryActionButtonAttributes
        if (button != null) {
            lines += "\n$DASH_TEN Primary Action Button Details $DASH_TEN"
            lines += "  Data Overlay Type       : ${button.dataOverlayType ?: "N/A"}"
            lines += "  Data Content Fetch      : ${button.dataContentFetch ?: "N/A"}"
            lines += "  Data Action Target      : ${button.dataActionTarget ?: "N/A"}"
            lines += "  Data Action Type        : ${button.dataActionType ?: "N/A"}"
            lines += "  Data Action Content ID  : ${button.dataActionContentId ?: "N/A"}"
            lines += "  Data Location           : ${button.dataLocation ?: "N/A"}"
            lines += "  Button Text             : ${button.buttonText ?: "N/A"}"
        } else {
            lines += "$DASH_TEN Primary Action Button: N/A $DASH_TEN"
        }

        lines += "\n$DASH_TEN Dynamic Body Model Details $DASH_TEN"
        if (model.dynamicBodyModel.bodyDiv.isNotEmpty()) {
            model.dynamicBodyModel.bodyDiv.forEach { (key, bodyContent) ->
                lines += "  Body Div Key [$key]:"
                bodyContent.tagValuePairs.forEach { (tag, value) ->
                    lines += "    - $tag: $value"
                }
            }
        } else {
            lines += "Dynamic Body Model: N/A"
        }
        lines += "$DASH_FIFTY\n"
        printLog(lines.joinToString("\n"))
    }

    private fun publish(message: String) {
        callback(BreadPartnerEvent.OnSDKEventLog(message))
        System.out.write(message.toByteArray())
        System.out.write("\n".toByteArray())
    }
}
