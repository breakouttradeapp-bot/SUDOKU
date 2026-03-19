package com.sudokukids.ads

/**
 * AdMob Ad Unit IDs
 *
 * ⚠️  IMPORTANT: These are TEST IDs for development.
 * Before publishing to Google Play Store:
 * 1. Replace all TEST IDs with your real AdMob Ad Unit IDs
 * 2. Update the App ID in AndroidManifest.xml and build.gradle.kts
 * 3. Never use test IDs in production
 *
 * To get real IDs:
 * 1. Go to https://admob.google.com
 * 2. Create your app
 * 3. Create ad units for each type
 * 4. Replace the values below
 */
object AdConstants {

    // ============================================================
    // TEST IDs - Replace with REAL IDs before publishing
    // ============================================================

    // App ID (also set in AndroidManifest.xml)
    const val APP_ID = "ca-app-pub-3940256099942544~3347511713"

    // Banner Ad (Home Screen & Game Screen bottom)
    const val BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

    // Interstitial Ad (shown after level completion)
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    // Rewarded Ad (watch ad to get a hint)
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    // ============================================================
    // Ad Frequency Controls
    // ============================================================

    // Show interstitial every N game completions
    const val INTERSTITIAL_FREQUENCY = 2

    // Maximum hints per game (before requiring rewarded ad)
    const val FREE_HINTS_PER_GAME = 3
}
