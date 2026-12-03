//------------------------------------------------------------------------------
//  File:          RTPSDependencies.kt
//  Author(s):     Bread Financial
//  Date:          31 December 2026
//
//  Descriptions:  This file is part of the BreadPartners SDK for Android,
//  providing UI components and functionalities to integrate Bread Financial
//  services into partner applications.
//
//  © 2026 Bread Financial
//------------------------------------------------------------------------------

package com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.service

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RTPSRequestBuilding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RTPSResponseDecoding
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.domains.rtps.protocols.RecaptchaProviding

/**
 * Collaborators injected into the RTPS service.
 *
 * Mirrors the Swift `RTPSDependencies` in BreadPartnersCore.
 */
internal data class RTPSDependencies(
    val recaptcha: RecaptchaProviding,
    val requestBuilder: RTPSRequestBuilding,
    val responseDecoder: RTPSResponseDecoding,
)
