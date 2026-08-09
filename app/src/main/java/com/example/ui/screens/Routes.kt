package com.example.ui.screens

object Routes {
    const val DASHBOARD = "dashboard"
    const val MATCH_LISTING = "match_listing/{category}"
    const val MATCH_DETAILS = "match_details/{matchId}"
    const val PROFILE = "profile"
    const val WALLET = "wallet"

    fun matchListing(category: String) = "match_listing/$category"
    fun matchDetails(matchId: String) = "match_details/$matchId"
}
