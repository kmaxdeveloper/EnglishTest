package uz.kmax.englishtest.data.ads

import android.app.Activity
import android.content.Context
import com.yandex.mobile.ads.appopenad.AppOpenAd
import com.yandex.mobile.ads.appopenad.AppOpenAdEventListener
import com.yandex.mobile.ads.appopenad.AppOpenAdLoadListener
import com.yandex.mobile.ads.appopenad.AppOpenAdLoader
import com.yandex.mobile.ads.common.AdError
import com.yandex.mobile.ads.common.AdRequestConfiguration
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import com.yandex.mobile.ads.common.MobileAds
import com.yandex.mobile.ads.interstitial.InterstitialAd
import com.yandex.mobile.ads.interstitial.InterstitialAdEventListener
import com.yandex.mobile.ads.interstitial.InterstitialAdLoadListener
import com.yandex.mobile.ads.interstitial.InterstitialAdLoader
import com.yandex.mobile.ads.nativeads.NativeAd
import com.yandex.mobile.ads.nativeads.NativeAdLoadListener
import com.yandex.mobile.ads.nativeads.NativeAdLoader
import com.yandex.mobile.ads.nativeads.NativeAdRequestConfiguration
import com.yandex.mobile.ads.rewarded.Reward
import com.yandex.mobile.ads.rewarded.RewardedAd
import com.yandex.mobile.ads.rewarded.RewardedAdEventListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoadListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoader

class YandexAdsManager(private var context: Context) {
    private var interstitialAd: InterstitialAd? = null
    private var interstitialAdsLoader : InterstitialAdLoader? = null
    
    private var appOpenAd: AppOpenAd? = null
    private var appOpenAdLoader: AppOpenAdLoader? = null
    
    private var rewardedAd: RewardedAd? = null
    private var rewardedAdLoader: RewardedAdLoader? = null
    
    private var nativeAdLoader: NativeAdLoader? = null

    private var adUnit = "R-M-17761340-1"
    private var adUnitAppOpen = "R-M-17761340-2" // Placeholder
    private var adUnitRewarded = "R-M-17761340-3" // Placeholder
    private var adUnitNative = "R-M-17761340-4" // Placeholder

    private var onYandexAdLoadListener: ((Boolean) -> Unit)? = null
    private var onYandexAdDismissListener: (() -> Unit)? = null
    private var onYandexAdClickListener: (() -> Unit)? = null
    
    private var onAppOpenAdStatusListener: ((Boolean) -> Unit)? = null

    fun setOnYandexAdLoadListener(listener: (Boolean) -> Unit) {
        onYandexAdLoadListener = listener
    }

    fun setOnYandexAdDismissListener(listener: () -> Unit) {
        onYandexAdDismissListener = listener
    }

    fun setOnYandexAdClickListener(listener: () -> Unit) {
        onYandexAdClickListener = listener
    }
    
    fun setOnAppOpenAdStatusListener(listener: (Boolean) -> Unit) {
        onAppOpenAdStatusListener = listener
    }

    fun initYandexAds(){
        MobileAds.initialize(context){
            interstitialAdsLoader = InterstitialAdLoader(context).apply {
                setAdLoadListener(object : InterstitialAdLoadListener{
                    override fun onAdFailedToLoad(error: AdRequestError) {
                        onYandexAdLoadListener?.invoke(false)
                    }

                    override fun onAdLoaded(ads: InterstitialAd) {
                        interstitialAd = ads
                        onYandexAdLoadListener?.invoke(true)
                        adsCallsBack()
                    }
                })
            }
            
            appOpenAdLoader = AppOpenAdLoader(context).apply {
                setAdLoadListener(object : AppOpenAdLoadListener {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        appOpenAd = ad
                    }
                    override fun onAdFailedToLoad(error: AdRequestError) {}
                })
            }
            
            rewardedAdLoader = RewardedAdLoader(context).apply {
                setAdLoadListener(object : RewardedAdLoadListener {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                    }
                    override fun onAdFailedToLoad(error: AdRequestError) {}
                })
            }

            loadInterstitialAds()
            loadAppOpenAd()
            loadRewardedAd()
        }
    }

    fun loadInterstitialAds() {
        val adRequestConfiguration = AdRequestConfiguration.Builder(adUnit).build()
        interstitialAdsLoader?.loadAd(adRequestConfiguration)
    }
    
    fun loadAppOpenAd() {
        val adRequestConfiguration = AdRequestConfiguration.Builder(adUnitAppOpen).build()
        appOpenAdLoader?.loadAd(adRequestConfiguration)
    }
    
    fun loadRewardedAd() {
        val adRequestConfiguration = AdRequestConfiguration.Builder(adUnitRewarded).build()
        rewardedAdLoader?.loadAd(adRequestConfiguration)
    }

    fun adsCallsBack(){
        interstitialAd?.apply {
            setAdEventListener(object : InterstitialAdEventListener{
                override fun onAdClicked() {
                    onYandexAdClickListener?.invoke()
                }
                override fun onAdDismissed() {
                    destroyInterstitialAd()
                    onYandexAdDismissListener?.invoke()
                    loadInterstitialAds()
                }

                override fun onAdFailedToShow(adError: AdError) {
                    destroyInterstitialAd()
                    loadInterstitialAds()
                }
                override fun onAdImpression(impressionData: ImpressionData?) {}
                override fun onAdShown() {}
            })
        }
    }

    fun showYandexAds(activity: Activity, onResultShowAds: ((boolean:Boolean) -> Unit)? = null){
        if (interstitialAd !=null){
            interstitialAd?.show(activity)
            onResultShowAds?.invoke(true)
        }else{
            onResultShowAds?.invoke(false)
        }
    }
    
    fun showAppOpenAd(activity: Activity) {
        appOpenAd?.apply {
            setAdEventListener(object : AppOpenAdEventListener {
                override fun onAdShown() {
                    onAppOpenAdStatusListener?.invoke(true)
                }
                override fun onAdFailedToShow(adError: AdError) {
                    onAppOpenAdStatusListener?.invoke(false)
                    appOpenAd = null
                    loadAppOpenAd()
                }
                override fun onAdDismissed() {
                    onAppOpenAdStatusListener?.invoke(false)
                    appOpenAd = null
                    loadAppOpenAd()
                }
                override fun onAdClicked() {}
                override fun onAdImpression(impressionData: ImpressionData?) {}
            })
            show(activity)
        }
    }
    
    fun showYandexRewarded(activity: Activity, onResult: (Int, Boolean) -> Unit) {
        rewardedAd?.apply {
            setAdEventListener(object : RewardedAdEventListener {
                override fun onAdShown() {}
                override fun onAdFailedToShow(adError: AdError) {
                    onResult(0, false)
                    loadRewardedAd()
                }
                override fun onAdDismissed() {
                    loadRewardedAd()
                }
                override fun onAdClicked() {}
                override fun onAdImpression(impressionData: ImpressionData?) {}
                override fun onRewarded(reward: Reward) {
                    onResult(reward.amount, true)
                }
            })
            show(activity)
        }
    }

    fun yandexIsReady() : Boolean{
        return interstitialAd != null
    }
    
    fun yandexAppOpenIsReady(): Boolean = appOpenAd != null
    fun yandexRewardedIsReady(): Boolean = rewardedAd != null

    fun loadNativeAd(activity: Activity, onLoaded: (NativeAd?) -> Unit) {
        if (nativeAdLoader == null) {
            nativeAdLoader = NativeAdLoader(activity)
        }
        nativeAdLoader?.setNativeAdLoadListener(object : NativeAdLoadListener {
            override fun onAdLoaded(nativeAd: NativeAd) {
                onLoaded(nativeAd)
            }
            override fun onAdFailedToLoad(error: AdRequestError) {
                onLoaded(null)
            }
        })
        val config = NativeAdRequestConfiguration.Builder(adUnitNative).build()
        nativeAdLoader?.loadAd(config)
    }

    fun destroy(){
        interstitialAdsLoader?.setAdLoadListener(null)
        interstitialAdsLoader = null
        destroyInterstitialAd()
    }

    private fun destroyInterstitialAd() {
        interstitialAd?.setAdEventListener(null)
        interstitialAd = null
    }
}