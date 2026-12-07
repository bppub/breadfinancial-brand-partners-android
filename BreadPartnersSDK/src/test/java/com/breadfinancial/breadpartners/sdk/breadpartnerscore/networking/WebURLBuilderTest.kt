//------------------------------------------------------------------------------
//  File:          WebURLBuilderTest.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking


import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.BreadPartnersMockOptions
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersAddress
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersBuyer
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersLocationType
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.CurrencyValue
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.Item
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.Order
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.PlacementData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URL

class WebURLBuilderTest {
    private val endpoint = URL("https://rtps.example.com/prescreen/offer")
    private val batchEndpoint = URL("https://rtps.example.com/batch-prescreen/start")

    private fun query(url: URL?): Map<String, String> {
        assertNotNull(url)
        val raw = url!!.query ?: return emptyMap()
        return raw.split("&").associate { pair ->
            val parts = pair.split("=", limit = 2)
            parts[0] to parts.getOrElse(1) { "" }
        }
    }

    private fun merchant(
        channel: String? = null,
        subchannel: String? = null,
    ) = MerchantConfiguration(
        buyer = BreadPartnersBuyer(
            givenName = "Jack",
            familyName = "Seamus",
            additionalName = "C.",
            email = "jack@example.com",
            phone = "+13235323423",
            billingAddress = BreadPartnersAddress(
                address1 = "323 something lane",
                locality = "NYC",
                region = "NY",
                postalCode = "11222",
            ),
        ),
        storeNumber = "1234567",
        loyaltyID = "xxxxxx",
        channel = channel,
        subchannel = subchannel,
        clientVariable1 = "cv1",
    )

    // MARK: - RTPS

    @Test
    fun rtps_includesRequiredParameters() {
        val rtps = RTPSData(
            cardType = "card",
            screenName = "offer-screen",
            prescreenId = 42L,
            locationType = BreadPartnersLocationType.CHECKOUT,
            channel = "P",
            mockResponse = BreadPartnersMockOptions.SUCCESS,
        )

        val params = query(
            WebURLBuilder.buildRTPSWebURL(endpoint, "key-123", rtps, merchant()),
        )

        assertEquals("true", params["embedded"])
        assertEquals("key-123", params["clientKey"])
        assertEquals("card", params["cardType"])
        assertEquals("offer-screen", params["urlPath"])
        assertEquals("42", params["prescreenId"])
        assertEquals("checkout", params["location"])
        assertEquals("P", params["channel"])
        assertEquals("success", params["mockMO"])
        assertEquals("success", params["mockPA"])
        assertEquals("success", params["mockVL"])
        assertEquals("Jack", params["firstName"])
        assertEquals("1234567", params["storeNumber"])
    }

    @Test
    fun rtps_omitsNullAndBlankValues() {
        val rtps = RTPSData(cardType = "   ", screenName = "")

        val params = query(
            WebURLBuilder.buildRTPSWebURL(endpoint, "key-123", rtps, MerchantConfiguration()),
        )

        assertFalse(params.containsKey("cardType"))
        assertFalse(params.containsKey("urlPath"))
        assertFalse(params.containsKey("mockMO"))
        assertFalse(params.containsKey("firstName"))
        assertFalse(params.containsKey("prescreenId"))
        assertEquals("key-123", params["clientKey"])
    }

    @Test
    fun rtps_nullRtpsDataStillBuildsUrl() {
        val url = WebURLBuilder.buildRTPSWebURL(endpoint, "key-123", null, merchant())

        assertNotNull(url)
        assertTrue(url.toString().startsWith("https://rtps.example.com/prescreen/offer?"))
    }

    // BPS

    @Test
    fun bps_prefersRtpsChannelAndLocationOverPlacementAndMerchant() {
        val rtps = RTPSData(
            channel = "RTPS_CH",
            subChannel = "RTPS_SUB",
            locationType = BreadPartnersLocationType.CART,
        )
        val placement = PlacementData(locationType = BreadPartnersLocationType.HOMEPAGE)

        val params = query(
            WebURLBuilder.buildBPSWebURL(
                batchEndpoint,
                "key-123",
                rtps,
                placement,
                merchant(channel = "M_CH", subchannel = "M_SUB"),
            ),
        )

        assertEquals("RTPS_CH", params["channel"])
        assertEquals("RTPS_SUB", params["subchannel"])
        assertEquals("cart", params["location"])
    }

    @Test
    fun bps_fallsBackToPlacementLocationAndMerchantChannel() {
        val placement = PlacementData(locationType = BreadPartnersLocationType.HOMEPAGE)

        val params = query(
            WebURLBuilder.buildBPSWebURL(
                batchEndpoint,
                "key-123",
                null,
                placement,
                merchant(channel = "M_CH", subchannel = "M_SUB"),
            ),
        )

        assertEquals("homepage", params["location"])
        assertEquals("M_CH", params["channel"])
        assertEquals("M_SUB", params["subchannel"])
    }

    @Test
    fun bps_missingAmountsAreOmittedNotLiteralNull() {
        val params = query(
            WebURLBuilder.buildBPSWebURL(
                batchEndpoint,
                "key-123",
                RTPSData(order = Order(items = listOf(Item(name = "no price")))),
                null,
                MerchantConfiguration(),
            ),
        )

        assertFalse(params.containsKey("cartAmount"))
        assertFalse(params.containsKey("productAmount"))
        assertFalse(params.containsKey("checkoutAmount"))
        assertFalse(params.values.contains("null"))
    }

    @Test
    fun bps_includesOrderAmountsAndFirstItemFields() {
        val order = Order(
            subTotal = CurrencyValue(currency = "USD", value = 4000L),
            totalPrice = CurrencyValue(currency = "USD", value = 5000L),
            items = listOf(
                Item(
                    category = "shoes",
                    sku = "SKU-1",
                    unitPrice = CurrencyValue(currency = "USD", value = 1000L),
                ),
                Item(sku = "SKU-2"),
            ),
        )

        val params = query(
            WebURLBuilder.buildBPSWebURL(
                batchEndpoint,
                "key-123",
                RTPSData(order = order),
                null,
                MerchantConfiguration(),
            ),
        )

        assertEquals("4000", params["cartAmount"])
        assertEquals("1000", params["productAmount"])
        assertEquals("5000", params["checkoutAmount"])
        assertEquals("shoes", params["category"])
        assertEquals("SKU-1", params["sku"])
    }

    @Test
    fun bps_emptyItemsListDoesNotThrow() {
        val url = WebURLBuilder.buildBPSWebURL(
            batchEndpoint,
            "key-123",
            RTPSData(order = Order(items = emptyList())),
            null,
            MerchantConfiguration(),
        )

        assertNotNull(url)
        val params = query(url)
        assertFalse(params.containsKey("productAmount"))
        assertFalse(params.containsKey("sku"))
    }

    @Test
    fun bps_placementSelectedCardKeysAreIncluded() {
        val placement = PlacementData(
            selectedCardKey = "selected",
            defaultSelectedCardKey = "default",
        )

        val params = query(
            WebURLBuilder.buildBPSWebURL(
                batchEndpoint,
                "key-123",
                null,
                placement,
                MerchantConfiguration(),
            ),
        )

        assertEquals("selected", params["selectedCardKey"])
        assertEquals("default", params["defaultSelectedCardKey"])
    }

    @Test
    fun bps_usesBatchEndpointAsBase() {
        val url = WebURLBuilder.buildBPSWebURL(
            batchEndpoint,
            "key-123",
            null,
            null,
            MerchantConfiguration(),
        )

        assertNotNull(url)
        assertTrue(url.toString().startsWith("https://rtps.example.com/batch-prescreen/start?"))
        assertNull(query(url)["urlPath"])
    }
}
