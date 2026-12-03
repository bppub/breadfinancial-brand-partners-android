//------------------------------------------------------------------------------
//  File:          PlacementData.kt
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

/**
 * Configuration for defining placement options in BreadPartners.
 *
 * Mirrors the Swift `PlacementData` model in BreadPartnersCore.
 */
internal data class PlacementData(
    var financingType: BreadPartnersFinancingType? = null,
    var locationType: BreadPartnersLocationType? = null,
    var placementId: String? = null,
    var domID: String? = null,
    var allowCheckout: Boolean? = null,
    var order: Order? = null,
    var defaultSelectedCardKey: String? = null,
    var selectedCardKey: String? = null,
    var upqInSessionToken: String? = null,
    var financingBuyerId: String? = null,
    var prequalificationId: String? = null,
    var prequalCreditLimit: String? = null,
)

/**
 * Specifies the location type where the placement is rendered.
 */
internal enum class BreadPartnersLocationType(
    val value: String,
) {
    BAG("bag"),
    BANNER("banner"),
    CART("cart"),
    CATEGORY("category"),
    CHECKOUT("checkout"),
    DASHBOARD("dashboard"),
    FOOTER("footer"),
    HOMEPAGE("homepage"),
    LANDING("landing"),
    LOYALTY("loyalty"),
    MOBILE("mobile"),
    PRODUCT("product"),
    HEADER("header"),
    SEARCH("search"),
    MYACCOUNT("myaccount"),
    ;

    companion object {
        /** Maps location types to their corresponding channel codes. */
        val locationChannelMap: Map<BreadPartnersLocationType, String> = mapOf(
            HOMEPAGE to "H",
            LANDING to "L",
            SEARCH to "S",
            PRODUCT to "P",
            CATEGORY to "C",
            BANNER to "U",
            CHECKOUT to "O",
            CART to "A",
            MOBILE to "E",
            LOYALTY to "D",
            FOOTER to "F",
            BAG to "2",
            DASHBOARD to "5",
            MYACCOUNT to "5",
            HEADER to "R",
        )
    }

    /** Returns the channel code for this location type. */
    fun getChannelCode(): String? = locationChannelMap[this]
}

/**
 * Specifies the type of financing for the placement.
 */
internal enum class BreadPartnersFinancingType(
    val value: String,
) {
    CARD("card"),
    INSTALLMENTS("installments"),
    VERSATILE("versatile"),
}

/**
 * Specifies the order configuration associated with the placement.
 */
internal data class Order(
    var subTotal: CurrencyValue? = null,
    var totalDiscounts: CurrencyValue? = null,
    var totalPrice: CurrencyValue? = null,
    var totalShipping: CurrencyValue? = null,
    var totalTax: CurrencyValue? = null,
    var discountCode: String? = null,
    var pickupInformation: PickupInformation? = null,
    var fulfillmentType: OrderFulfillmentType? = null,
    var items: List<Item>? = null,
    var bnplEligible: Boolean? = null,
)

/**
 * Specifies a currency value.
 */
internal data class CurrencyValue(
    var currency: String? = null,
    var value: Long? = null,
)

/**
 * Specifies pickup information for an order.
 */
internal data class PickupInformation(
    var name: Name? = null,
    var phone: String? = null,
    var address: BreadPartnersAddress? = null,
    var email: String? = null,
)

/**
 * Specifies a person's name.
 */
internal data class Name(
    var givenName: String? = null,
    var familyName: String? = null,
    var additionalName: String? = null,
)

/**
 * Specifies cart item information.
 */
internal data class Item(
    var name: String? = null,
    var category: String? = null,
    var quantity: Int? = null,
    var unitPrice: CurrencyValue? = null,
    var unitTax: CurrencyValue? = null,
    var sku: String? = null,
    var itemUrl: String? = null,
    var imageUrl: String? = null,
    var description: String? = null,
    var shippingCost: CurrencyValue? = null,
    var shippingProvider: String? = null,
    var shippingDescription: String? = null,
    var shippingTrackingNumber: String? = null,
    var shippingTrackingUrl: String? = null,
    var fulfillmentType: ItemFulfillmentType? = null,
)

/**
 * Enum representing different fulfillment types for orders.
 */
internal enum class OrderFulfillmentType(
    val value: String,
) {
    PICKUP("PICKUP"),
    DELIVERY("DELIVERY"),
    MULTIPLE("MULTIPLE"),
    UNKNOWN("UNKNOWN"),
}

/**
 * Enum representing different fulfillment types for items.
 */
internal enum class ItemFulfillmentType(
    val value: String,
) {
    PICKUP("PICKUP"),
    DELIVERY("DELIVERY"),
    UNKNOWN("UNKNOWN"),
}

/**
 * Set of ineligible item categories for BNPL.
 */
internal val INELIGIBLE_ITEM_CATEGORIES = setOf("non-leasable", "nonleasable")

