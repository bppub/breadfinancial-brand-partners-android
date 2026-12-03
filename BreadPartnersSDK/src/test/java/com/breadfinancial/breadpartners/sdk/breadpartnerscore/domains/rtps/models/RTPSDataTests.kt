//------------------------------------------------------------------------------
//  File:          RTPSDataTests.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersFinancingType
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersLocationType
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.Order
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class RTPSDataTests {
    @Test
    fun basicInitialization() {
        val rtps = RTPSData()
        assertNull(rtps.financingType)
        assertNull(rtps.order)
        assertNull(rtps.locationType)
        assertNull(rtps.screenName)
        assertNull(rtps.cardType)
        assertNull(rtps.country)
        assertNull(rtps.prescreenId)
        assertNull(rtps.correlationData)
        assertNull(rtps.customerAcceptedOffer)
        assertNull(rtps.channel)
        assertNull(rtps.subChannel)
        assertNull(rtps.mockResponse)
    }

    @Test
    fun initializationWithValues() {
        val order = Order()
        val rtps = RTPSData(
            financingType = BreadPartnersFinancingType.CARD,
            order = order,
            locationType = BreadPartnersLocationType.CHECKOUT,
            screenName = "checkout_screen",
            cardType = "VISA",
            country = "US",
            prescreenId = 9_876_543_210L,
            correlationData = "correlation123",
            customerAcceptedOffer = true,
            channel = "online",
            subChannel = "mobile",
            mockResponse = BreadPartnersMockOptions.SUCCESS,
        )

        assertEquals(BreadPartnersFinancingType.CARD, rtps.financingType)
        assertSame(order, rtps.order)
        assertEquals(BreadPartnersLocationType.CHECKOUT, rtps.locationType)
        assertEquals("checkout_screen", rtps.screenName)
        assertEquals("VISA", rtps.cardType)
        assertEquals("US", rtps.country)
        assertEquals(9_876_543_210L, rtps.prescreenId)
        assertEquals("correlation123", rtps.correlationData)
        assertEquals(true, rtps.customerAcceptedOffer)
        assertEquals("online", rtps.channel)
        assertEquals("mobile", rtps.subChannel)
        assertEquals(BreadPartnersMockOptions.SUCCESS, rtps.mockResponse)
    }

    @Test
    fun prescreenId() {
        listOf(Long.MAX_VALUE, 0L, -9_876_543_210L).forEach { value ->
            assertEquals(value, RTPSData(prescreenId = value).prescreenId)
        }
    }

    @Test
    fun correlationData() {
        listOf("correlation-abc-123-xyz", "").forEach { value ->
            assertEquals(value, RTPSData(correlationData = value).correlationData)
        }
    }

    @Test
    fun customerAcceptedOffer() {
        listOf(true, false).forEach { value ->
            assertEquals(value, RTPSData(customerAcceptedOffer = value).customerAcceptedOffer)
        }
    }

    @Test
    fun mockOptionRawValue() {
        assertEquals("", BreadPartnersMockOptions.NO_MOCK.value)
        assertEquals("success", BreadPartnersMockOptions.SUCCESS.value)
        assertEquals("noHit", BreadPartnersMockOptions.NO_HIT.value)
        assertEquals("makeOffer", BreadPartnersMockOptions.MAKE_OFFER.value)
        assertEquals("ackknowledge", BreadPartnersMockOptions.ACKNOWLEDGE.value)
        assertEquals("existingAccount", BreadPartnersMockOptions.EXISTING_ACCOUNT.value)
        assertEquals("existingOffer", BreadPartnersMockOptions.EXISTING_OFFER.value)
        assertEquals("newOffer", BreadPartnersMockOptions.NEW_OFFER.value)
        assertEquals("error", BreadPartnersMockOptions.ERROR.value)
    }

    @Test
    fun financingType() {
        listOf(
            BreadPartnersFinancingType.CARD,
            BreadPartnersFinancingType.INSTALLMENTS,
            BreadPartnersFinancingType.VERSATILE,
        ).forEach { financingType ->
            assertEquals(financingType, RTPSData(financingType = financingType).financingType)
        }
    }

    @Test
    fun locationType() {
        listOf(
            BreadPartnersLocationType.CHECKOUT,
            BreadPartnersLocationType.CART,
        ).forEach { locationType ->
            assertEquals(locationType, RTPSData(locationType = locationType).locationType)
        }
    }

    @Test
    fun channelAndSubChannel() {
        val rtps = RTPSData(channel = "ecommerce", subChannel = "mobile_web")
        assertEquals("ecommerce", rtps.channel)
        assertEquals("mobile_web", rtps.subChannel)
    }

    @Test
    fun cardType() {
        listOf("VISA", "MASTERCARD", "AMEX").forEach { cardType ->
            assertEquals(cardType, RTPSData(cardType = cardType).cardType)
        }
    }

    @Test
    fun country() {
        listOf("US", "CA", "UK").forEach { country ->
            assertEquals(country, RTPSData(country = country).country)
        }
    }
}

