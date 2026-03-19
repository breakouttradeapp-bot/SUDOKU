package com.sudokukids.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private const val TAG = "AdManager"

/**
 * Singleton AdManager that handles loading and showing all ad types.
 *
 * Usage:
 *   AdManager.showInterstitial(activity) { /* on dismissed */ }
 *   AdManager.showRewardedAd(activity) { /* on reward earned */ }
 */
object AdManager {

    private var applicationContext: Context? = null
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private val _isRewardedAdReady = MutableStateFlow(false)
    val isRewardedAdReady: StateFlow<Boolean> = _isRewardedAdReady

    private val _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady

    private var gamesCompletedCount = 0

    /**
     * Initialize AdManager - call this from Application.onCreate()
     */
    fun initialize(context: Context) {
        applicationContext = context.applicationContext
        loadInterstitial()
        loadRewardedAd()
    }

    // ─── INTERSTITIAL ADS ───────────────────────────────────────────────────────

    /**
     * Preload interstitial ad for fast display
     */
    fun loadInterstitial() {
        val context = applicationContext ?: return
        InterstitialAd.load(
            context,
            AdConstants.INTERSTITIAL_AD_UNIT_ID,
            buildAdRequest(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    _isInterstitialReady.value = true
                    Log.d(TAG, "Interstitial ad loaded successfully")

                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            interstitialAd = null
                            _isInterstitialReady.value = false
                            loadInterstitial() // Preload next one
                        }
                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            interstitialAd = null
                            _isInterstitialReady.value = false
                            Log.e(TAG, "Interstitial failed to show: ${error.message}")
                        }
                    }
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    _isInterstitialReady.value = false
                    Log.e(TAG, "Interstitial failed to load: ${error.message}")
                }
            }
        )
    }

    /**
     * Show interstitial ad after game completion.
     * Respects frequency cap - only shows every N completions.
     *
     * @param activity Current activity
     * @param onDismissed Callback when ad is dismissed (always called, even if ad not shown)
     */
    fun showInterstitialAfterGame(activity: Activity, onDismissed: () -> Unit) {
        gamesCompletedCount++
        if (gamesCompletedCount % AdConstants.INTERSTITIAL_FREQUENCY == 0 &&
            interstitialAd != null
        ) {
            showInterstitial(activity, onDismissed)
        } else {
            onDismissed()
        }
    }

    private fun showInterstitial(activity: Activity, onDismissed: () -> Unit) {
        val ad = interstitialAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    _isInterstitialReady.value = false
                    loadInterstitial()
                    onDismissed()
                }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Failed to show interstitial: ${error.message}")
                    onDismissed()
                }
            }
            ad.show(activity)
        } else {
            Log.d(TAG, "Interstitial not ready, skipping")
            onDismissed()
        }
    }

    // ─── REWARDED ADS ────────────────────────────────────────────────────────────

    /**
     * Preload rewarded ad for hint rewards
     */
    fun loadRewardedAd() {
        val context = applicationContext ?: return
        RewardedAd.load(
            context,
            AdConstants.REWARDED_AD_UNIT_ID,
            buildAdRequest(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    _isRewardedAdReady.value = true
                    Log.d(TAG, "Rewarded ad loaded successfully")

                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            rewardedAd = null
                            _isRewardedAdReady.value = false
                            loadRewardedAd() // Preload next one
                        }
                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            rewardedAd = null
                            _isRewardedAdReady.value = false
                            Log.e(TAG, "Rewarded ad failed to show: ${error.message}")
                        }
                    }
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    _isRewardedAdReady.value = false
                    Log.e(TAG, "Rewarded ad failed to load: ${error.message}")
                }
            }
        )
    }

    /**
     * Show rewarded ad. On reward earned, the user gets a hint.
     *
     * @param activity Current activity
     * @param onRewarded Called when user earns reward (watched full ad)
     * @param onNotAvailable Called when no ad is ready
     */
    fun showRewardedAdForHint(
        activity: Activity,
        onRewarded: () -> Unit,
        onNotAvailable: () -> Unit
    ) {
        val ad = rewardedAd
        if (ad != null) {
            ad.show(activity) { rewardItem ->
                Log.d(TAG, "User earned reward: ${rewardItem.amount} ${rewardItem.type}")
                onRewarded()
            }
        } else {
            Log.d(TAG, "Rewarded ad not available")
            onNotAvailable()
            loadRewardedAd() // Try to reload
        }
    }

    // ─── HELPERS ────────────────────────────────────────────────────────────────

    private fun buildAdRequest(): AdRequest = AdRequest.Builder().build()
}
