package uz.kmax.englishtest.data.di.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import uz.kmax.englishtest.data.ads.AppOpenAdManager
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {
    @Inject
    lateinit var appOpenAdManager: AppOpenAdManager

    override fun onCreate() {
        super.onCreate()
        appOpenAdManager.register(this)
    }
}