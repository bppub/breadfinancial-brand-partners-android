//------------------------------------------------------------------------------
//  File:          LoggerTest.kt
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

import android.text.SpannedString
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.breadfinancial.breadpartners.sdk.core.models.BreadPartnerEvent
import com.breadfinancial.breadpartners.sdk.htmlhandling.uicomponents.models.PopupPlacementModel
import com.breadfinancial.breadpartners.sdk.htmlhandling.uicomponents.models.PrimaryActionButtonModel
import com.breadfinancial.breadpartners.sdk.htmlhandling.uicomponents.models.TextPlacementModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoggerTest {
    private val url = "https://example.com/request"

    private fun loggerWithEvents(enabled: Boolean = true): Pair<Logger, MutableList<BreadPartnerEvent>> {
        val events = mutableListOf<BreadPartnerEvent>()
        val logger = Logger()
        logger.setLogging(enabled)
        logger.setCallback { events += it }
        return logger to events
    }

    private fun logsOf(events: List<BreadPartnerEvent>): List<String> =
        events.map { (it as BreadPartnerEvent.OnSDKEventLog).log.toString() }

    private fun singleLog(events: List<BreadPartnerEvent>): String {
        assertEquals(1, events.size)
        return logsOf(events).single()
    }

    private fun popupModel(
        location: String = "checkout",
        primaryActionButtonAttributes: PrimaryActionButtonModel? = null,
        bodyDiv: Map<String, PopupPlacementModel.DynamicBodyContent> = emptyMap(),
    ) = PopupPlacementModel(
        overlayType = "EMBEDDED_OVERLAY",
        location = location,
        brandLogoUrl = "",
        webViewUrl = "",
        overlayTitle = SpannedString(""),
        overlaySubtitle = SpannedString(""),
        overlayContainerBarHeading = SpannedString(""),
        bodyHeader = SpannedString(""),
        primaryActionButtonAttributes = primaryActionButtonAttributes,
        dynamicBodyModel = PopupPlacementModel.DynamicBodyModel(bodyDiv = bodyDiv),
        disclosure = SpannedString(""),
    )

    @Test
    fun disabledLoggerDoesNotEmitEvent() {
        val (logger, events) = loggerWithEvents(enabled = false)

        logger.debugPrint("hidden")

        assertTrue(events.isEmpty())
    }

    @Test
    fun enabledLoggerEmitsJoinedMessage() {
        val (logger, events) = loggerWithEvents()
        assertTrue(events.isEmpty())

        logger.debugPrint("value", 42, separator = " | ")

        assertEquals("value | 42", singleLog(events))
    }

    @Test
    fun requestLoggingEmitsOneFormattedEvent() {
        val (logger, events) = loggerWithEvents()

        logger.logRequestDetails(url, "POST", mapOf("X-Test" to "value"), """{"id":1}""".toByteArray())

        val logs = singleLog(events)
        assertTrue(logs.contains("Request Details"))
        assertTrue(logs.contains("X-Test: value"))
        assertTrue(logs.contains("\"id\": 1"))
    }

    @Test
    fun replacingCallbackStopsUsingPreviousCallback() {
        val (logger, firstEvents) = loggerWithEvents()
        val secondEvents = mutableListOf<BreadPartnerEvent>()

        logger.debugPrint("one")
        logger.setCallback { secondEvents += it }
        logger.debugPrint("two")

        assertEquals(1, firstEvents.size)
        assertEquals(1, secondEvents.size)
    }

    @Test
    fun printLogRespectsLoggingFlag() {
        val (logger, events) = loggerWithEvents(enabled = false)

        logger.printLog("hidden")
        assertTrue(events.isEmpty())

        logger.setLogging(true)
        logger.printLog("visible")
        assertEquals(1, events.size)
    }

    @Test
    fun requestLoggingUsesNoBodyWhenBodyIsNil() {
        val (logger, events) = loggerWithEvents()

        logger.logRequestDetails(url, "GET", headers = null, body = null)

        val logs = singleLog(events)
        assertTrue(logs.contains("Method  : GET"))
        assertTrue(logs.contains("Body    : No Body"))
    }

    @Test
    fun responseLoggingIncludesStatusUrlAndBody() {
        val (logger, events) = loggerWithEvents()

        logger.logResponseDetails(
            url = "https://example.com/response",
            statusCode = 201,
            headers = mapOf("X-Result" to listOf("ok")),
            body = """{"ok":true}""".toByteArray(),
        )

        val logs = singleLog(events)
        assertTrue(logs.contains("Response Details"))
        assertTrue(logs.contains("Status Code : 201"))
        assertTrue(logs.contains("https://example.com/response"))
        assertTrue(logs.contains("\"ok\""))
    }

    @Test
    fun textPlacementLoggingIncludesModelFields() {
        val (logger, events) = loggerWithEvents()
        val model = TextPlacementModel(
            actionType = "SHOW_OVERLAY",
            actionTarget = "modal",
            contentText = "Pay over time",
            actionLink = "Learn More",
            actionContentId = "cid-1",
            htmlContent = "<div>Pay over time</div>",
        )

        logger.logTextPlacementModelDetails(model)

        val logs = singleLog(events)
        assertTrue(logs.contains("Text Placement Model Details"))
        assertTrue(logs.contains("SHOW_OVERLAY"))
        assertTrue(logs.contains("Pay over time"))
        assertTrue(logs.contains("cid-1"))
    }

    @Test
    fun textPlacementLoggingUsesNAForMissingFields() {
        val (logger, events) = loggerWithEvents()
        val model = TextPlacementModel(
            actionType = null,
            actionTarget = null,
            contentText = null,
            actionLink = null,
            actionContentId = null,
            htmlContent = null,
        )

        logger.logTextPlacementModelDetails(model)

        val logs = singleLog(events)
        assertTrue(logs.contains("Action Type       : N/A"))
        assertTrue(logs.contains("Action Target     : N/A"))
        assertTrue(logs.contains("Content Text      : N/A"))
        assertTrue(logs.contains("Action Link       : N/A"))
        assertTrue(logs.contains("Action Content ID : N/A"))
        assertFalse(logs.contains("HTML Content      :"))
    }

    @Test
    fun popupPlacementLoggingIncludesPrimaryActionAndDynamicBody() {
        val (logger, events) = loggerWithEvents()
        val model = popupModel(
            primaryActionButtonAttributes = PrimaryActionButtonModel(
                dataActionType = "SHOW_OVERLAY",
                buttonText = "Continue",
            ),
            bodyDiv = mapOf(
                "div0" to PopupPlacementModel.DynamicBodyContent(
                    tagValuePairs = mapOf("p" to SpannedString("Details")),
                ),
            ),
        )

        logger.logPopupPlacementModelDetails(model)

        val logs = singleLog(events)
        assertTrue(logs.contains("Popup Placement Model Details"))
        assertTrue(logs.contains("Primary Action Button Details"))
        assertTrue(logs.contains("Data Overlay Type       : N/A"))
        assertTrue(logs.contains("Data Content Fetch      : N/A"))
        assertTrue(logs.contains("Data Action Target      : N/A"))
        assertTrue(logs.contains("Data Action Content ID  : N/A"))
        assertTrue(logs.contains("Data Location           : N/A"))
        assertTrue(logs.contains("Continue"))
        assertTrue(logs.contains("Dynamic Body Model Details"))
    }

    @Test
    fun popupPlacementLoggingHandlesEmptyDynamicBody() {
        val (logger, events) = loggerWithEvents()

        logger.logPopupPlacementModelDetails(popupModel(location = ""))

        val logs = singleLog(events)
        assertTrue(logs.contains("Primary Action Button: N/A"))
        assertTrue(logs.contains("Dynamic Body Model: N/A"))
    }

    @Test
    fun popupPlacementLoggingUsesNAForMissingActionTypeAndButtonText() {
        val (logger, events) = loggerWithEvents()

        logger.logPopupPlacementModelDetails(
            popupModel(
                location = "",
                primaryActionButtonAttributes = PrimaryActionButtonModel(
                    dataActionType = null,
                    buttonText = null,
                ),
            ),
        )

        val logs = singleLog(events)
        assertTrue(logs.contains("Data Action Type        : N/A"))
        assertTrue(logs.contains("Button Text             : N/A"))
    }

    @Test
    fun loadingURLLoggingEmitsURL() {
        val (logger, events) = loggerWithEvents()

        logger.logLoadingURL("https://example.com/loading")

        val logs = singleLog(events)
        assertTrue(logs.contains("WebView URL"))
        assertTrue(logs.contains("https://example.com/loading"))
    }

    @Test
    fun recaptchaTokenLoggingEmitsToken() {
        val (logger, events) = loggerWithEvents()

        logger.logReCaptchaToken("token-123")

        val logs = singleLog(events)
        assertTrue(logs.contains("ReCAPTCHA TOKEN"))
        assertTrue(logs.contains("token-123"))
    }

    @Test
    fun applicationResultLoggingEmitsPayloadFields() {
        val (logger, events) = loggerWithEvents()

        logger.logApplicationResultDetails(mapOf("applicationId" to "app-1", "status" to "approved"))

        val logs = singleLog(events)
        assertTrue(logs.contains("Application Result Details"))
        assertTrue(logs.contains("Application ID     : app-1"))
        assertTrue(logs.contains("Status             : approved"))
        assertTrue(logs.contains("Message            : N/A"))
    }

    @Test
    fun applicationResultLoggingUsesNAForMissingFields() {
        val (logger, events) = loggerWithEvents()

        logger.logApplicationResultDetails(emptyMap())

        val logs = singleLog(events)
        assertTrue(logs.contains("Application ID     : N/A"))
        assertTrue(logs.contains("Call ID            : N/A"))
        assertTrue(logs.contains("Card Type          : N/A"))
        assertTrue(logs.contains("Email Address      : N/A"))
        assertTrue(logs.contains("Message            : N/A"))
        assertTrue(logs.contains("Mobile Phone       : N/A"))
        assertTrue(logs.contains("Result             : N/A"))
        assertTrue(logs.contains("Status             : N/A"))
    }

    @Test
    fun webAnchorLoggingEmitsAnchorData() {
        val (logger, events) = loggerWithEvents()

        logger.printWebAnchorLogs("Anchor Tags: <a href=\"/help\">")

        val logs = singleLog(events)
        assertTrue(logs.contains("Anchors List"))
        assertTrue(logs.contains("Anchor Tags: <a href=\"/help\">"))
    }

    @Test
    fun loggerMethodsDoNotEmitWhenDisabled() {
        val (logger, events) = loggerWithEvents(enabled = false)

        logger.printLog("hidden")
        logger.logRequestDetails(url, "GET", headers = null, body = null)
        logger.logResponseDetails("https://example.com/disabled", 500, emptyMap(), null)
        logger.logTextPlacementModelDetails(
            TextPlacementModel(null, null, null, null, null, null),
        )
        logger.logPopupPlacementModelDetails(popupModel())
        logger.logLoadingURL("https://example.com/disabled")
        logger.logReCaptchaToken("hidden-token")
        logger.logApplicationResultDetails(mapOf("applicationId" to "hidden-app"))
        logger.printWebAnchorLogs("hidden-anchors")

        assertTrue(events.isEmpty())
    }
}


