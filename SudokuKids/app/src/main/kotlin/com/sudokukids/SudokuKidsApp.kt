package com.sudokukids

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.sudokukids.ads.AdManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Application class - initializes SDKs on startup
 * AdMob is initialized here
 */
class SudokuKidsApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize AdMob on background thread
        CoroutineScope(Dispatchers.IO).launch {
            MobileAds.initialize(this@SudokuKidsApp) {
                // AdMob initialized
            }
        }

        // Initialize AdManager
        AdManager.initialize(this)
    }
}
