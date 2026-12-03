//------------------------------------------------------------------------------
//  File:          BreadPartnersEnvironment.kt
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
 * Represents the different environments the SDK can operate in.
 *
 * Mirrors the Swift `BreadPartnersEnvironment` raw-value enum in BreadPartnersCore.
 *
 * - `STAGE`: Use this environment for testing and development.
 * - `PROD`: Use this environment for production (default).
 */
internal enum class BreadPartnersEnvironment(
    val value: String,
) {
    STAGE("STAGE"),
    PROD("PROD"),
    UAT("UAT"),
    ;

    companion object {
        /** Returns the environment for a raw value, or null when unknown. */
        fun fromValue(value: String): BreadPartnersEnvironment? = entries.find { it.value == value }
    }
}
