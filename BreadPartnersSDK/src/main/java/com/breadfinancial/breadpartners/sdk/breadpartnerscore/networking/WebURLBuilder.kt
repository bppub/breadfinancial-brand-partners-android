//------------------------------------------------------------------------------
//  File:          WebURLBuilder.kt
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

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.PlacementData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.utilities.takeIfNotEmpty
import java.net.MalformedURLException
import java.net.URL

/**
 * Builds the RTPS and BPS web URLs with their query parameters.
 * Null and blank values are omitted from the query string.
 */
internal object WebURLBuilder {
    /**
     * Builds the RTPS web URL.
     *
     * @return The built URL.
     * @throws IllegalStateException if the URL could not be constructed.
     */
    fun buildRTPSWebURL(
        endpointURL: URL,
        integrationKey: String,
        rtpsData: RTPSData?,
        merchantConfiguration: MerchantConfiguration,
    ): URL {
        val mockResponseValue = rtpsData?.mockResponse?.value
        val buyer = merchantConfiguration.buyer
        val billingAddress = buyer?.billingAddress

        val queryParams: Map<String, String?> = mapOf(
            "mockMO" to mockResponseValue,
            "mockPA" to mockResponseValue,
            "mockVL" to mockResponseValue,
            "embedded" to "true",
            "clientKey" to integrationKey,
            "cardType" to rtpsData?.cardType,
            "urlPath" to rtpsData?.screenName,
            "firstName" to buyer?.givenName,
            "lastName" to buyer?.familyName,
            "address1" to billingAddress?.address1,
            "city" to billingAddress?.locality,
            "state" to billingAddress?.region,
            "zip" to billingAddress?.postalCode,
            "storeNumber" to merchantConfiguration.storeNumber,
            "location" to rtpsData?.locationType?.value,
            "channel" to rtpsData?.channel,
            "mobilePhone" to buyer?.phone,
            "emailAddress" to buyer?.email,
            "alternativePhone" to buyer?.alternativePhone,
            "prescreenId" to rtpsData?.prescreenId?.toString(),
        )

        return buildURL(endpointURL, queryParams)
    }

    /**
     * Builds the BPS (Batch Prescreen) web URL.
     * RTPS values take priority over placement and merchant values where both exist.
     *
     * @return The built URL.
     * @throws IllegalStateException if the URL could not be constructed.
     */
    fun buildBPSWebURL(
        endpointURL: URL,
        integrationKey: String,
        rtpsData: RTPSData?,
        placementData: PlacementData?,
        merchantConfiguration: MerchantConfiguration,
    ): URL {
        val buyer = merchantConfiguration.buyer
        val billingAddress = buyer?.billingAddress
        val order = rtpsData?.order ?: placementData?.order
        val location = rtpsData?.locationType?.value ?: placementData?.locationType?.value
        val channel = rtpsData?.channel ?: merchantConfiguration.channel
        val subchannel = rtpsData?.subChannel ?: merchantConfiguration.subchannel
        val mockResponseValue = rtpsData?.mockResponse?.value
        val firstItem = order?.items?.firstOrNull()

        val queryParams: Map<String, String?> = mapOf(
            "mockMO" to mockResponseValue,
            "mockPA" to mockResponseValue,
            "mockVL" to mockResponseValue,
            "embedded" to "true",
            "clientKey" to integrationKey,
            "prescreenId" to rtpsData?.prescreenId?.toString(),
            "firstName" to buyer?.givenName,
            "middleInitial" to buyer?.additionalName,
            "lastName" to buyer?.familyName,
            "address1" to billingAddress?.address1,
            "address2" to billingAddress?.address2,
            "city" to billingAddress?.locality,
            "state" to billingAddress?.region,
            "zip" to billingAddress?.postalCode,
            "emailAddress" to buyer?.email,
            "mobilePhone" to buyer?.phone,
            "alternativePhone" to buyer?.alternativePhone,
            "cardType" to rtpsData?.cardType,
            "storeNumber" to merchantConfiguration.storeNumber,
            "loyaltyNumber" to merchantConfiguration.loyaltyID,
            "customerNumber" to null,
            "cartAmount" to order?.subTotal?.value?.toString(),
            "productAmount" to firstItem?.unitPrice?.value?.toString(),
            "checkoutAmount" to order?.totalPrice?.value?.toString(),
            "urlPath" to null,
            "location" to location,
            "category" to firstItem?.category,
            "sku" to firstItem?.sku,
            "correlationData" to rtpsData?.correlationData,
            "epId" to null,
            "epPlacementId" to null,
            "epSessionId" to null,
            "epMessageId" to null,
            "channel" to channel,
            "subchannel" to subchannel,
            "clientVariable1" to merchantConfiguration.clientVariable1,
            "clientVariable2" to merchantConfiguration.clientVariable2,
            "clientVariable3" to merchantConfiguration.clientVariable3,
            "clientVariable4" to merchantConfiguration.clientVariable4,
            "selectedCardKey" to placementData?.selectedCardKey,
            "defaultSelectedCardKey" to placementData?.defaultSelectedCardKey,
            "departmentId" to merchantConfiguration.departmentId,
            "overrideKey" to merchantConfiguration.overrideKey,
            "cardChoiceCode" to null,
            "associateId" to merchantConfiguration.clerkId,
            "carrier" to null,
            "keyword" to null,
            "shortCode" to null,
            "channelId" to null,
            "applicationSubType" to null,
            "splitPayment" to null,
        )

        return buildURL(endpointURL, queryParams)
    }

    /**
     * Appends the non-blank query parameters to the endpoint URL.
     * Values are not percent-encoded, matching the existing Android behavior.
     *
     * @throws IllegalStateException if the URL could not be constructed.
     */
    private fun buildURL(
        endpointURL: URL,
        queryParams: Map<String, String?>,
    ): URL {
        val queryString = queryParams
            .mapNotNull { (key, value) -> value.takeIfNotEmpty()?.let { "$key=$it" } }
            .joinToString("&")

        return try {
            URL("$endpointURL?$queryString")
        } catch (e: MalformedURLException) {
            throw IllegalStateException("Invalid endpoint URL provided: $endpointURL", e)
        }
    }
}
