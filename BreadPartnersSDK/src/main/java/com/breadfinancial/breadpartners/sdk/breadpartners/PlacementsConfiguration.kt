package com.breadfinancial.breadpartners.sdk.breadpartners

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.models.RTPSData
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.PlacementData
import com.breadfinancial.breadpartners.sdk.core.models.PopUpStyling


/**
 * Data class that provides configurations for the `registerPlacement` or `submitRTPS` methods.
 *
 * @property placementData Defines text placements on the brand partner screen for the `registerPlacementFlow`.
 * @property rtpsData Specifies the real-time pre-screen configuration for the prescreen flow.
 * @property popUpStyling Configures the popup styling for each element rendered within the popup.
 */
data class PlacementsConfiguration(
    val placementData: PlacementData? = null,
    val rtpsData: RTPSData? = null,
    var popUpStyling: PopUpStyling? = null,
)
