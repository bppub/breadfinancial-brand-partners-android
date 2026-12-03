//------------------------------------------------------------------------------
//  File:          MerchantConfigurationTests.kt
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

import com.breadfinancial.breadpartners.sdk.core.models.BreadPartnersEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MerchantConfigurationTests {
    @Test
    fun testMerchantConfigurationDefaultStore() {
        val config = MerchantConfiguration()
        assertEquals("8883", config.storeNumber)
    }

    @Test
    fun testMerchantConfigurationStoreNumberDefault() {
        val config = MerchantConfiguration(storeNumber = "")
        assertEquals("8883", config.storeNumber)
    }

    @Test
    fun testMerchantConfigurationStoreNumberPreserved() {
        val config = MerchantConfiguration(storeNumber = "1234")
        assertEquals("1234", config.storeNumber)
    }

    @Test
    fun testPaymentModeValues() {
        assertEquals(
            listOf(MerchantConfiguration.PaymentMode.FULL, MerchantConfiguration.PaymentMode.SPLIT),
            MerchantConfiguration.PaymentMode.entries,
        )
    }

    @Test
    fun testBuyerInitialization() {
        val buyer = BreadPartnersBuyer(givenName = "Jane")
        val config = MerchantConfiguration(buyer = buyer)
        assertEquals("Jane", config.buyer?.givenName)
    }

    @Test
    fun testAddressInitialization() {
        val address = BreadPartnersAddress(
            address1 = "123 Main Street",
            address2 = "Apt 4B",
            country = "US",
            locality = "Columbus",
            region = "OH",
            postalCode = "43215",
        )

        assertEquals("123 Main Street", address.address1)
        assertEquals("Apt 4B", address.address2)
        assertEquals("US", address.country)
        assertEquals("Columbus", address.locality)
        assertEquals("OH", address.region)
        assertEquals("43215", address.postalCode)
    }

    @Test
    fun testCustomDictionary() {
        val customData: Map<String, Any> = mapOf(
            "key1" to "value1",
            "key2" to 42,
            "key3" to true,
        )
        val config = MerchantConfiguration(custom = customData)
        assertEquals(3, config.custom?.size)
        assertEquals("value1", config.custom?.get("key1") as? String)
        assertEquals(42, config.custom?.get("key2") as? Int)
        assertEquals(true, config.custom?.get("key3") as? Boolean)
    }

    @Test
    fun testAllPropertiesInitialization() {
        val buyer = BreadPartnersBuyer(givenName = "Jane")
        val customData: Map<String, Any> = mapOf("test" to "data")
        val providerConfig: Map<String, Any> = mapOf("provider" to "value")

        val config = MerchantConfiguration(
            buyer = buyer,
            loyaltyID = "loyalty123",
            campaignID = "campaign456",
            storeNumber = "5678",
            departmentId = "dept789",
            existingCardHolder = true,
            cardholderTier = "gold",
            env = BreadPartnersEnvironment.UAT,
            cardEnv = "card_env",
            channel = "online",
            subchannel = "mobile",
            clerkId = "clerk001",
            overrideKey = "override123",
            clientVariable1 = "var1",
            clientVariable2 = "var2",
            clientVariable3 = "var3",
            clientVariable4 = "var4",
            accountId = "account001",
            applicationId = "app001",
            invoiceNumber = "inv001",
            paymentMode = MerchantConfiguration.PaymentMode.SPLIT,
            providerConfig = providerConfig,
            skipVerification = true,
            custom = customData,
            cardChoiceCode = "choice123",
        )

        assertEquals("Jane", config.buyer?.givenName)
        assertEquals("loyalty123", config.loyaltyID)
        assertEquals("campaign456", config.campaignID)
        assertEquals("5678", config.storeNumber)
        assertEquals("dept789", config.departmentId)
        assertEquals(true, config.existingCardHolder)
        assertEquals("gold", config.cardholderTier)
        assertEquals(BreadPartnersEnvironment.UAT, config.env)
        assertEquals("card_env", config.cardEnv)
        assertEquals("online", config.channel)
        assertEquals("mobile", config.subchannel)
        assertEquals("clerk001", config.clerkId)
        assertEquals("override123", config.overrideKey)
        assertEquals("var1", config.clientVariable1)
        assertEquals("var2", config.clientVariable2)
        assertEquals("var3", config.clientVariable3)
        assertEquals("var4", config.clientVariable4)
        assertEquals("account001", config.accountId)
        assertEquals("app001", config.applicationId)
        assertEquals("inv001", config.invoiceNumber)
        assertEquals(MerchantConfiguration.PaymentMode.SPLIT, config.paymentMode)
        assertEquals(providerConfig, config.providerConfig)
        assertEquals(true, config.skipVerification)
        assertEquals("data", config.custom?.get("test") as? String)
        assertEquals("choice123", config.cardChoiceCode)
    }

    @Test
    fun testNilProperties() {
        val config = MerchantConfiguration()
        assertNull(config.buyer)
        assertNull(config.loyaltyID)
        assertNull(config.campaignID)
        assertNull(config.departmentId)
        assertNull(config.existingCardHolder)
        assertNull(config.cardholderTier)
        assertNull(config.env)
        assertNull(config.cardEnv)
        assertNull(config.channel)
        assertNull(config.subchannel)
        assertNull(config.clerkId)
        assertNull(config.overrideKey)
        assertNull(config.paymentMode)
        assertNull(config.providerConfig)
        assertNull(config.skipVerification)
        assertNull(config.custom)
    }
}
