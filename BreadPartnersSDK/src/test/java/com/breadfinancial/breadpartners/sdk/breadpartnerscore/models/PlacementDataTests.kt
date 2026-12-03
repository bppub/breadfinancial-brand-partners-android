//------------------------------------------------------------------------------
//  File:          PlacementDataTests.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class PlacementDataTests {
    @Test
    fun basicInitialization() {
        val placement = PlacementData()
        assertNull(placement.financingType)
        assertNull(placement.locationType)
        assertNull(placement.placementId)
        assertNull(placement.domID)
        assertNull(placement.allowCheckout)
        assertNull(placement.order)
    }

    @Test
    fun initializationWithValues() {
        val order = Order()
        val placement = PlacementData(
            financingType = BreadPartnersFinancingType.INSTALLMENTS,
            locationType = BreadPartnersLocationType.CHECKOUT,
            placementId = "placement123",
            domID = "dom456",
            allowCheckout = true,
            order = order,
        )

        assertEquals(BreadPartnersFinancingType.INSTALLMENTS, placement.financingType)
        assertEquals(BreadPartnersLocationType.CHECKOUT, placement.locationType)
        assertEquals("placement123", placement.placementId)
        assertEquals("dom456", placement.domID)
        assertEquals(true, placement.allowCheckout)
        assertSame(order, placement.order)
    }

    @Test
    fun financingTypeMapping() {
        listOf(
            BreadPartnersFinancingType.CARD,
            BreadPartnersFinancingType.INSTALLMENTS,
            BreadPartnersFinancingType.VERSATILE,
        ).forEach { financingType ->
            assertEquals(financingType, PlacementData(financingType = financingType).financingType)
        }
    }

    @Test
    fun locationTypeChannelCode() {
        val expectedCodes = listOf(
            BreadPartnersLocationType.HOMEPAGE to "H",
            BreadPartnersLocationType.LANDING to "L",
            BreadPartnersLocationType.SEARCH to "S",
            BreadPartnersLocationType.PRODUCT to "P",
            BreadPartnersLocationType.CATEGORY to "C",
            BreadPartnersLocationType.BANNER to "U",
            BreadPartnersLocationType.CHECKOUT to "O",
            BreadPartnersLocationType.CART to "A",
            BreadPartnersLocationType.MOBILE to "E",
            BreadPartnersLocationType.LOYALTY to "D",
            BreadPartnersLocationType.FOOTER to "F",
            BreadPartnersLocationType.BAG to "2",
            BreadPartnersLocationType.DASHBOARD to "5",
            BreadPartnersLocationType.MYACCOUNT to "5",
            BreadPartnersLocationType.HEADER to "R",
        )

        expectedCodes.forEach { (locationType, expectedCode) ->
            val placement = PlacementData(locationType = locationType)
            assertEquals(locationType, placement.locationType)
            assertEquals(expectedCode, placement.locationType?.getChannelCode())
        }
    }

    @Test
    fun locationChannelMapCompleteness() {
        val locationMap = BreadPartnersLocationType.locationChannelMap
        assertEquals(15, locationMap.size)

        BreadPartnersLocationType.entries.forEach { locationType ->
            assertNotNull("Missing channel code for $locationType", locationMap[locationType])
        }
    }

    @Test
    fun financingBuyerIdPopulatesPrequalificationFields() {
        val placement = PlacementData(
            defaultSelectedCardKey = "default-card",
            selectedCardKey = "selected-card",
            upqInSessionToken = "session-token",
            financingBuyerId = "buyer-id",
            prequalificationId = "prequalification-id",
            prequalCreditLimit = "5000",
        )

        assertEquals("default-card", placement.defaultSelectedCardKey)
        assertEquals("selected-card", placement.selectedCardKey)
        assertEquals("session-token", placement.upqInSessionToken)
        assertEquals("buyer-id", placement.financingBuyerId)
        assertEquals("prequalification-id", placement.prequalificationId)
        assertEquals("5000", placement.prequalCreditLimit)
    }

    @Test
    fun ineligibleItemCategoriesContainsExpectedValues() {
        assertEquals(setOf("non-leasable", "nonleasable"), INELIGIBLE_ITEM_CATEGORIES)
    }

    @Test
    fun orderBasicInitialization() {
        val order = Order()
        assertNull(order.subTotal)
        assertNull(order.totalDiscounts)
        assertNull(order.totalPrice)
        assertNull(order.totalShipping)
        assertNull(order.totalTax)
    }

    @Test
    fun orderInitializationWithValues() {
        val subTotal = CurrencyValue(currency = "USD", value = 10_000)
        val totalDiscounts = CurrencyValue(currency = "USD", value = 1_000)
        val totalPrice = CurrencyValue(currency = "USD", value = 9_000)
        val totalShipping = CurrencyValue(currency = "USD", value = 500)
        val totalTax = CurrencyValue(currency = "USD", value = 720)

        val order = Order(
            subTotal = subTotal,
            totalDiscounts = totalDiscounts,
            totalPrice = totalPrice,
            totalShipping = totalShipping,
            totalTax = totalTax,
            discountCode = "SAVE10",
            bnplEligible = true,
        )

        assertEquals(10_000L, order.subTotal?.value)
        assertEquals("USD", order.subTotal?.currency)
        assertEquals(1_000L, order.totalDiscounts?.value)
        assertEquals("USD", order.totalDiscounts?.currency)
        assertEquals(9_000L, order.totalPrice?.value)
        assertEquals("USD", order.totalPrice?.currency)
        assertEquals(500L, order.totalShipping?.value)
        assertEquals("USD", order.totalShipping?.currency)
        assertEquals(720L, order.totalTax?.value)
        assertEquals("USD", order.totalTax?.currency)
        assertEquals("SAVE10", order.discountCode)
        assertEquals(true, order.bnplEligible)
    }

    @Test
    fun orderCurrencyTypes() {
        val order = Order(
            subTotal = CurrencyValue(currency = "USD", value = 10_000),
            totalPrice = CurrencyValue(currency = "EUR", value = 8_500),
            totalTax = CurrencyValue(currency = "GBP", value = 7_500),
        )

        assertEquals("USD", order.subTotal?.currency)
        assertEquals("EUR", order.totalPrice?.currency)
        assertEquals("GBP", order.totalTax?.currency)
    }

    @Test
    fun fulfillmentModelsInitialization() {
        val name = Name(
            givenName = "Jane",
            familyName = "Doe",
            additionalName = "Q",
        )
        val address = BreadPartnersAddress(
            address1 = "123 Main Street",
            address2 = "Apt 4B",
            locality = "Columbus",
            postalCode = "43215",
            region = "OH",
            country = "US",
        )
        val pickupInformation = PickupInformation(
            name = name,
            phone = "555-0100",
            address = address,
            email = "jane@example.com",
        )

        assertEquals("Jane", pickupInformation.name?.givenName)
        assertEquals("Doe", pickupInformation.name?.familyName)
        assertEquals("Q", pickupInformation.name?.additionalName)
        assertEquals("555-0100", pickupInformation.phone)
        assertEquals("123 Main Street", pickupInformation.address?.address1)
        assertEquals("Apt 4B", pickupInformation.address?.address2)
        assertEquals("Columbus", pickupInformation.address?.locality)
        assertEquals("43215", pickupInformation.address?.postalCode)
        assertEquals("OH", pickupInformation.address?.region)
        assertEquals("US", pickupInformation.address?.country)
        assertEquals("jane@example.com", pickupInformation.email)
    }

    @Test
    fun itemInitialization() {
        val unitPrice = CurrencyValue(currency = "USD", value = 1_000)
        val unitTax = CurrencyValue(currency = "USD", value = 80)
        val shippingCost = CurrencyValue(currency = "USD", value = 100)
        val item = Item(
            name = "Shoes",
            category = "apparel",
            quantity = 2,
            unitPrice = unitPrice,
            unitTax = unitTax,
            sku = "SKU-123",
            itemUrl = "https://example.com/shoes",
            imageUrl = "https://example.com/shoes.jpg",
            description = "Running shoes",
            shippingCost = shippingCost,
            shippingProvider = "Carrier",
            shippingDescription = "Standard",
            shippingTrackingNumber = "TRACK-123",
            shippingTrackingUrl = "https://example.com/tracking/TRACK-123",
            fulfillmentType = ItemFulfillmentType.DELIVERY,
        )

        assertEquals("Shoes", item.name)
        assertEquals("apparel", item.category)
        assertEquals(2, item.quantity)
        assertSame(unitPrice, item.unitPrice)
        assertSame(unitTax, item.unitTax)
        assertEquals("SKU-123", item.sku)
        assertEquals("https://example.com/shoes", item.itemUrl)
        assertEquals("https://example.com/shoes.jpg", item.imageUrl)
        assertEquals("Running shoes", item.description)
        assertSame(shippingCost, item.shippingCost)
        assertEquals("Carrier", item.shippingProvider)
        assertEquals("Standard", item.shippingDescription)
        assertEquals("TRACK-123", item.shippingTrackingNumber)
        assertEquals("https://example.com/tracking/TRACK-123", item.shippingTrackingUrl)
        assertEquals(ItemFulfillmentType.DELIVERY, item.fulfillmentType)
    }
}

