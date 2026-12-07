//------------------------------------------------------------------------------
//  File:          OpenExperienceView.kt
//  Author(s):     Bread Financial
//  Date:          27 March 2025
//
//  Descriptions:  This file is part of the BreadPartnersSDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2025 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartnersexample.sdk

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.breadfinancial.breadpartners.sdk.breadpartners.BreadPartnersSDK
import com.breadfinancial.breadpartners.sdk.core.models.BreadPartnerEvent
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersAddress
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersBuyer
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersEnvironment
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersFinancingType
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.BreadPartnersLocationType
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.CurrencyValue
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.Item
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.ItemFulfillmentType
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.Name
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.Order
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.OrderFulfillmentType
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.PickupInformation
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.PlacementData
import com.breadfinancial.breadpartners.sdk.breadpartners.PlacementsConfiguration
import com.breadfinancial.breadpartnersexample.sdk.databinding.ViewOpenexperienceBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class OpenExperienceView : BottomSheetDialogFragment() {
    private lateinit var binding: ViewOpenexperienceBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = ViewOpenexperienceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet =
                it.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.layoutParams?.height =
                (resources.displayMetrics.heightPixels * 0.9).toInt()
        }
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        openExperienceFlow()
    }

    fun openExperienceFlow() {
        // MARK:For development purposes
        // These configurations are used to test different types of placement requests.
        // Each placement type corresponds to a specific configuration that includes parameters
        // like placement ID, SDK transaction ID, environment, price, and brand ID.
        // This allows testing of various placement setups by fetching specific configurations
        // based on the placement type key.
        val placementRequestType = mapOf<String, Any>()
        // If using TestData file do:
        // val placementRequestType = TestData.shared.placementConfigurations["textPlacementRequestType200"] ?: emptyMap()
        val placementID = placementRequestType["placementID"] as String?
        val price = placementRequestType["price"] as? Int?
        val loyaltyId = placementRequestType["loyaltyId"] as? String?
        val channel = placementRequestType["channel"] as? String?
        val subChannel = placementRequestType["subchannel"] as? String?
        val env = placementRequestType["env"] as? BreadPartnersEnvironment?
        val allowCheckout = placementRequestType["allowCheckout"] as? Boolean?
        val location = placementRequestType["location"] as? BreadPartnersLocationType?
        val breadPartnersFinancingType =
            placementRequestType["financingType"] as? BreadPartnersFinancingType?

        val givenName = "John"
        val familyName = "Doe"
        val additionalName = "Smith"
        val email = "john.doe@gmail.com"
        val phone = "3474351160"
        val postalCode = "11222"
        val region = "NY"
        val country = "US"
        val address1 = "123 Something Street"
        val address2 = "Apt. 2B"
        val locality = "Brooklyn"
        val birthDate = "1990-01-01"
        val subTotal = price?.toLong() ?: 0L
        val totalTax = price?.times(0.05)?.toLong() ?: 0L
        val totalShipping = 0L
        val totalDiscounts = 0L
        val totalPrice = (subTotal.plus(totalTax).plus(totalShipping)).minus(totalDiscounts)

        /**
         * Configuration for defining placement options in BreadPartners.
         *
         * Modify the Placement ID and total price to test different placements.
         */
        val placementData = PlacementData(
            allowCheckout = allowCheckout,
            financingType = breadPartnersFinancingType,
            locationType = location,
            placementId = placementID,
            domID = "123",
            order = Order(
                subTotal = CurrencyValue(currency = "USD", value = subTotal),
                totalDiscounts = CurrencyValue(currency = "USD", value = totalDiscounts),
                totalPrice = CurrencyValue(currency = "USD", value = totalPrice),
                totalShipping = CurrencyValue(currency = "USD", value = totalShipping),
                totalTax = CurrencyValue(currency = "USD", value = totalTax),
                discountCode = "string",
                pickupInformation = PickupInformation(
                    name = Name(
                        givenName = givenName,
                        familyName = familyName,
                        additionalName = additionalName,
                    ),
                    phone = phone,
                    address = BreadPartnersAddress(
                        address1 = address1,
                        address2 = address2,
                        locality = locality,
                        postalCode = postalCode,
                        region = region,
                        country = country,
                    ),
                    email = email,
                ),
                fulfillmentType = OrderFulfillmentType.PICKUP,
                items = listOf(
                    Item(
                        name = "4K Smart Television 65\"",
                        category = "Electronics",
                        quantity = 1,
                        unitPrice = CurrencyValue(currency = "USD", value = subTotal.div(2)),
                        unitTax = CurrencyValue(currency = "USD", value = totalTax.div(2)),
                        sku = "SKU-001",
                        fulfillmentType = ItemFulfillmentType.PICKUP,
                        shippingCost = CurrencyValue(currency = "USD", value = totalShipping.div(2)),
                    ),
                    Item(
                        name = "Premium TV Wall Mount",
                        category = "Electronics",
                        quantity = 1,
                        unitPrice = CurrencyValue(currency = "USD", value = subTotal.div(2)),
                        unitTax = CurrencyValue(currency = "USD", value = totalTax.div(2)),
                        sku = "SKU-002",
                        fulfillmentType = ItemFulfillmentType.PICKUP,
                        shippingCost = CurrencyValue(currency = "USD", value = totalShipping.div(2)),
                    ),
                ),
            ),
        )

        val placementsConfiguration = PlacementsConfiguration(
            placementData = placementData,
        )

        val merchantConfiguration = MerchantConfiguration(
            buyer = BreadPartnersBuyer(
                givenName = givenName,
                familyName = familyName,
                additionalName = additionalName,
                birthDate = birthDate,
                email = email,
                phone = phone,
                billingAddress = BreadPartnersAddress(
                    address1 = address1,
                    address2 = address2,
                    locality = locality,
                    postalCode = postalCode,
                    region = region,
                    country = country,
                ),
                shippingAddress = null,
            ),
            loyaltyID = loyaltyId,
            storeNumber = "1234567",
            env = env,
            channel = channel,
            subchannel = subChannel,
        )

        BreadPartnersSDK.getInstance().openExperienceForPlacement(
            merchantConfiguration = merchantConfiguration,
            placementsConfiguration = placementsConfiguration,
            viewContext = requireContext(),
        ) { event ->
            when (event) {
                is BreadPartnerEvent.RenderPopupView -> {
                    val view = event.dialogFragment
                    view.show(parentFragmentManager, "PopupDialog")
                }

                is BreadPartnerEvent.OnSDKEventLog -> {
                    Log.i("BreadPartnerSDK::", "Event Log:$event")
                }

                else -> {
                    Log.i("BreadPartnerSDK::", "Event:$event")
                }
            }
        }
    }
}
