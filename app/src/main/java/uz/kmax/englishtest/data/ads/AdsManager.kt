package uz.kmax.englishtest.data.ads

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.nativead.NativeAdView as AdMobNativeAdView
import com.yandex.mobile.ads.nativeads.NativeAdView as YandexNativeAdView
import com.yandex.mobile.ads.nativeads.NativeAdViewBinder
import uz.kmax.englishtest.databinding.ItemNativeAdBinding
import javax.inject.Inject

class AdsManager @Inject constructor(
    private val admobManager: AdmobManager,
    private val yandexManager: YandexAdsManager
) {
    private var statusYandexAds : Boolean = false
    private var statusAdmobAds : Boolean = false
    private var onAdDismissListener: (() -> Unit)? = null
    private var onAdClickListener: (() -> Unit)? = null
    private var onRewardedAdsDismissListener: ((reward: Int) -> Unit)? = null
    
    private var lastAdShowTime: Long = 0
    private val GLOBAL_AD_INTERVAL = 120000L // 2 minutes

    /** Interface */
    fun setOnAdDismissListener(listener: () -> Unit) {
        onAdDismissListener = listener
    }

    fun setOnAdClickListener(listener: () -> Unit) {
        onAdClickListener = listener
    }

    fun setOnRewardedAdsDismissListener(listener: (reward: Int) -> Unit){
        onRewardedAdsDismissListener = listener
    }
    
    fun getLastAdShowTime() = lastAdShowTime
    
    fun setOnAppOpenAdStatusListener(listener: (Boolean) -> Unit) {
        yandexManager.setOnAppOpenAdStatusListener { showing ->
            if (showing) {
                lastAdShowTime = System.currentTimeMillis()
            }
            listener(showing)
        }
    }

    fun init(onAdLoadListener: ((type : String) -> Unit)? = null){
        admobManager.initialize()
        yandexManager.initYandexAds()
        admobManager.setOnAdLoadListener {
            statusAdmobAds = it
            if (it){
                onAdLoadListener?.invoke("Admob Ads is loaded !")
            }
        }

        yandexManager.setOnYandexAdLoadListener {
            statusYandexAds = it
            if (it){
                onAdLoadListener?.invoke("Yandex Ads is loaded !")
            }
        }

        optionalFunc()
    }

    private fun optionalFunc(){
        yandexManager.setOnYandexAdDismissListener {
            onAdDismissListener?.invoke()
        }

        yandexManager.setOnYandexAdClickListener {
            onAdClickListener?.invoke()
        }

        admobManager.setOnAdClickListener {
            onAdClickListener?.invoke()
        }

        admobManager.setOnAdDismissListener {
            onAdDismissListener?.invoke()
        }
    }

    fun showAds(activity: Activity, onResultShowAds: ((boolean:Boolean) -> Unit)? = null){
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastAdShowTime < GLOBAL_AD_INTERVAL) {
            onResultShowAds?.invoke(false)
            return
        }

        if (admobManager.admobIsReady()){
            admobManager.showInterstitialAd(activity){
                if (it) lastAdShowTime = System.currentTimeMillis()
                onResultShowAds?.invoke(it)
            }
        }else if (yandexManager.yandexIsReady()){
            yandexManager.showYandexAds(activity){
                if (it) lastAdShowTime = System.currentTimeMillis()
                onResultShowAds?.invoke(it)
            }
        }else{
            onResultShowAds?.invoke(false)
        }
    }

    fun loadBanners(adView: AdView){
        admobManager.loadBannerAd(adView)
    }

    fun initRewardedAds(){
        admobManager.initRewarded()

        admobManager.setOnRewardedAdsListener {
            when(it) {
                1->{
                    onRewardedAdsDismissListener?.invoke(3)
                }
                0->{}
                2->{}
                3->{}
                4->{}
            }
        }
    }

    fun showRewardedAds(activity: Activity,onResultShowAds: ((reward: Int,adsStatus: Boolean) -> Unit)? = null){
        if (admobManager.admobRewardedAdsIsReady()){
            admobManager.showRewardedAds(activity){reward, status->
                onResultShowAds?.invoke(reward,status)
            }
        } else if (yandexManager.yandexRewardedIsReady()) {
            yandexManager.showYandexRewarded(activity) { reward, status ->
                onResultShowAds?.invoke(reward, status)
            }
        } else {
            onResultShowAds?.invoke(0,false)
        }
    }

    fun admobRewardedAdsReady(): Boolean{
        return admobManager.admobRewardedAdsIsReady() || yandexManager.yandexRewardedIsReady()
    }
    
    fun showAppOpenAd(activity: Activity) {
        if (yandexManager.yandexAppOpenIsReady()) {
            yandexManager.showAppOpenAd(activity)
        } else {
            yandexManager.loadAppOpenAd()
        }
    }

    fun loadNativeAd(parent: ViewGroup, onLoaded: (View?) -> Unit) {
        admobManager.loadNativeAd { admobNativeAd ->
            if (admobNativeAd != null) {
                val inflater = LayoutInflater.from(parent.context)
                val adView = AdMobNativeAdView(parent.context)
                val adBinding = ItemNativeAdBinding.inflate(inflater, adView, true)
                
                adView.headlineView = adBinding.adHeadline
                adView.bodyView = adBinding.adBody
                adView.callToActionView = adBinding.adCallToAction
                adView.iconView = adBinding.adAppIcon
                
                adBinding.adHeadline.text = admobNativeAd.headline
                adBinding.adBody.text = admobNativeAd.body
                adBinding.adCallToAction.text = admobNativeAd.callToAction
                
                if (admobNativeAd.icon != null) {
                    adBinding.adAppIcon.setImageDrawable(admobNativeAd.icon?.drawable)
                }
                
                adView.setNativeAd(admobNativeAd)
                onLoaded(adView)
            } else {
                val activity = parent.context as? Activity ?: return@loadNativeAd onLoaded(null)
                yandexManager.loadNativeAd(activity) { yandexNativeAd ->
                    if (yandexNativeAd != null) {
                        val inflater = LayoutInflater.from(parent.context)
                        val yandexAdView = YandexNativeAdView(parent.context)
                        val adBinding = ItemNativeAdBinding.inflate(inflater, yandexAdView, true)
                        
                        val assets = yandexNativeAd.adAssets
                        adBinding.adHeadline.text = assets.title ?: ""
                        adBinding.adBody.text = assets.body ?: ""
                        adBinding.adCallToAction.text = assets.callToAction ?: ""
                        
                        val binderBuilder = NativeAdViewBinder.Builder(yandexAdView)
                            .setTitleView(adBinding.adHeadline)
                            .setBodyView(adBinding.adBody)
                            .setCallToActionView(adBinding.adCallToAction)
                        
                        if (assets.favicon != null) {
                            binderBuilder.setFaviconView(adBinding.adAppIcon)
                        } else if (assets.icon != null) {
                            binderBuilder.setIconView(adBinding.adAppIcon)
                        }
                        
                        val binder = binderBuilder.build()
                        try {
                            yandexNativeAd.bindNativeAd(binder)
                            onLoaded(yandexAdView)
                        } catch (e: Exception) {
                            onLoaded(null)
                        }
                    } else {
                        onLoaded(null)
                    }
                }
            }
        }
    }
}