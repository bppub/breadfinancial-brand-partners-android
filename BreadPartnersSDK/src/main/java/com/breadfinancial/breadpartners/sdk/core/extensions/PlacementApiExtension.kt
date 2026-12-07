//------------------------------------------------------------------------------
//  File:          PlacementApiExtension.kt
//  Author(s):     Bread Financial
//  Date:          27 March 2025
//
//  Descriptions:  This file is part of the BreadPartnersSDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2025 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.core.extensions

import android.content.Context
import com.breadfinancial.breadpartners.sdk.breadpartners.BreadPartnersSDK
import com.breadfinancial.breadpartners.sdk.breadpartners.PlacementsConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.models.MerchantConfiguration
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.apiendpoint.APIEndpoint
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPMethod
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.utilities.decodeJSON
import com.breadfinancial.breadpartners.sdk.core.models.BreadPartnerEvent
import com.breadfinancial.breadpartners.sdk.htmlhandling.ChallengeDialog
import com.breadfinancial.breadpartners.sdk.htmlhandling.HTMLContentParser
import com.breadfinancial.breadpartners.sdk.htmlhandling.HTMLContentRenderer
import com.breadfinancial.breadpartners.sdk.networking.APIClient
import com.breadfinancial.breadpartners.sdk.networking.Result
import com.breadfinancial.breadpartners.sdk.networking.models.PlacementsResponse
import com.breadfinancial.breadpartners.sdk.networking.requestbuilders.PlacementRequestBuilder
import com.breadfinancial.breadpartners.sdk.utilities.Constants
import com.breadfinancial.breadpartners.sdk.utilities.Logger

/**
 * Fetches placement data to be displayed as a text view with a clickable button
 * in the brand partner's UI.
 */
fun BreadPartnersSDK.fetchPlacementData(
    merchantConfiguration: MerchantConfiguration,
    placementsConfiguration: PlacementsConfiguration,
    context: Context,
    splitTextAndAction: Boolean = false,
    openPlacementExperience: Boolean = false,
    callback: (BreadPartnerEvent) -> Unit,
    cookies: String? = null,
) {
    val apiUrl = dependencies.endpointProvider.url(APIEndpoint.GeneratePlacements)
    val builder = PlacementRequestBuilder(
        integrationKey = integrationKey,
        merchantConfiguration,
        placementsConfiguration.placementData,
    )
    val placementRequest = builder.build()

    APIClient().request(
        url = apiUrl,
        method = HTTPMethod.POST,
        body = placementRequest,
        cookies = cookies,
    ) { result ->
        when (result) {
            is Result.Success -> {
                decodeJSON(
                    result.data.toString(),
                    PlacementsResponse::class.java,
                    onSuccess = { placementsResponse ->
                        if (openPlacementExperience) {
                            val popupPlacementHTMLContent =
                                placementsResponse.placementContent?.firstOrNull {
                                    it.metadata?.templateId?.contains("overlay") ==
                                        true
                                }
                            try {
                                HTMLContentParser()
                                    .extractPopupPlacementModel(
                                        popupPlacementHTMLContent?.contentData?.htmlContent ?: "",
                                    )?.let { popupPlacementModel ->
                                        Logger.logPopupPlacementModelDetails(popupPlacementModel)
                                        val overlayType =
                                            HTMLContentParser().handleOverlayType(popupPlacementModel.overlayType)
                                        if (overlayType != null) {
                                            HTMLContentRenderer(
                                                integrationKey,
                                                merchantConfiguration,
                                                placementsConfiguration,
                                                brandConfiguration,
                                                splitTextAndAction,
                                                callback,
                                            ).createPopupOverlay(
                                                popupPlacementModel,
                                                overlayType,
                                            )
                                        } else {
                                            callback(
                                                BreadPartnerEvent.SdkError(
                                                    error = Exception(Constants.missingPopupPlacementError),
                                                ),
                                            )
                                        }
                                    }
                            } catch (error: Exception) {
                                callback(
                                    BreadPartnerEvent.SdkError(
                                        error = Exception(error.message),
                                    ),
                                )
                            }
                        } else {
                            HTMLContentRenderer(
                                integrationKey,
                                merchantConfiguration,
                                placementsConfiguration,
                                brandConfiguration,
                                splitTextAndAction,
                                callback,
                            ).handleTextPlacement(
                                placementsResponse,
                                application,
                            )
                        }
                    },
                    onError = { error ->
                        callback(
                            BreadPartnerEvent.SdkError(
                                error = Exception(error.message),
                            ),
                        )
                    },
                )
            }

            is Result.Failure -> {
                // Check if this is an security challenge
                val errorMessage = result.error.message ?: ""
                if (errorMessage.startsWith(
                        "Security challenge detected:",
                        ignoreCase = true,
                    )
                ) {
                    val htmlContent =
                        errorMessage.removePrefix("Security challenge detected:").trim()

                    val challengeDialog = ChallengeDialog(
                        htmlContent = htmlContent,
                        baseUrl = apiUrl.toString().substringBefore("/api"),
                        onComplete = { capturedCookies ->
                            // Retry the API call after challenge completion with captured cookies
                            fetchPlacementData(
                                merchantConfiguration,
                                placementsConfiguration,
                                context,
                                splitTextAndAction,
                                openPlacementExperience,
                                callback,
                                capturedCookies,
                            )
                        },
                    )

                    callback(BreadPartnerEvent.RenderPopupView(dialogFragment = challengeDialog))
                } else {
                    callback(
                        BreadPartnerEvent.SdkError(
                            error = Exception(errorMessage),
                        ),
                    )
                }
            }
        }
    }
}
