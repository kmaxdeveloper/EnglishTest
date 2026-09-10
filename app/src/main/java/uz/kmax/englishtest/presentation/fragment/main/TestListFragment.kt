package uz.kmax.englishtest.presentation.fragment.main

import android.graphics.Color
import android.view.View
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.englishtest.data.adapter.TestListAdapter
import uz.kmax.englishtest.data.adapter.TestListElement
import uz.kmax.englishtest.data.tools.filter.Filter
import uz.kmax.englishtest.data.tools.firebase.FirebaseManager
import uz.kmax.englishtest.data.ads.AdsManager
import uz.kmax.englishtest.data.tools.manager.ConnectionManager
import uz.kmax.englishtest.data.tools.tools.SharedPref
import uz.kmax.englishtest.databinding.FragmentTestListBinding
import uz.kmax.tarixtest.domain.models.main.MenuTestData
import uz.kmax.englishtest.presentation.dialog.DialogConnection
import uz.kmax.englishtest.presentation.fragment.test.HeartTestFragment
import uz.kmax.englishtest.presentation.fragment.test.TimerTestFragment
import javax.inject.Inject

@AndroidEntryPoint
class TestListFragment : BaseFragmentWC<FragmentTestListBinding>(FragmentTestListBinding::inflate) {
    private val adapter by lazy { TestListAdapter() }
    private lateinit var firebaseManager: FirebaseManager
    private var connectionDialog = DialogConnection()
    private var dataFilter = Filter()
    private var language = "uz"
    private var testTypeFilter = 3 // Default
    private var nativeAdView: View? = null
    private var originalTestData: ArrayList<MenuTestData>? = null

    @Inject
    lateinit var adsManager: AdsManager

    @Inject
    lateinit var shared: SharedPref

    override fun onViewCreated() {
        firebaseManager = FirebaseManager()
        testTypeFilter = shared.getTestType()
        language = shared.getLanguage().toString()

        /** Init Ads */
        adsManager.init()
        loadNativeAd()
        /** Init Ads */

        startShimmer()
        getTestListData()

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        adapter.setOnItemSendListener { data ->
            if (ConnectionManager().check(requireContext())) {
                checkLocation(data.testLocation, data.testCount, data.testType)
            } else {
                connectionDialog.show(requireContext())
                connectionDialog.setOnCloseListener {
                    activity?.finish()
                }
                connectionDialog.setOnTryAgainListener {
                    if (ConnectionManager().check(requireContext())) {
                        checkLocation(data.testLocation, data.testCount, data.testType)
                    } else {
                        connectionDialog.show(requireContext())
                    }
                }
            }
        }
    }

    private fun getTestListData() {
        val shimmerStartTime = System.currentTimeMillis()
        firebaseManager.observeListSingle("AllTest/$language", MenuTestData::class.java){
            if (it != null) {
                if (!isAdded || isDetached || view == null) return@observeListSingle

                val elapsed = System.currentTimeMillis() - shimmerStartTime
                val remaining = 2000L - elapsed

                viewLifecycleOwner.lifecycleScope.launch {
                    if (remaining > 0) delay(remaining)
                    if (!isAdded || isDetached || view == null) return@launch
                    stopShimmer()
                    originalTestData = dataFilter.filterTest(it)
                    updateListWithAds()
                }
            }
        }
    }

    private fun loadNativeAd() {
        adsManager.loadNativeAd(binding.recyclerView) { adView ->
            if (isAdded && adView != null) {
                nativeAdView = adView
                updateListWithAds()
            }
        }
    }

    private fun updateListWithAds() {
        val tests = originalTestData ?: return
        val items = mutableListOf<TestListElement>()
        
        tests.forEachIndexed { index, test ->
            items.add(TestListElement.TestItem(test))
        }
        
        if (nativeAdView != null) {
            items.add(TestListElement.AdItem(nativeAdView!!))
        }

        adapter.submitList(items)
    }

    private fun ads(testLocation: String, testCount: Int, testType: Int) {
        val activity = activity ?: return

        adsManager.showAds(activity){
            if (!isAdded) return@showAds
            if (!it) startTestFragment(testType,testLocation,testCount)
        }

        adsManager.setOnAdClickListener {
            Toast.makeText(requireContext(), "Thank You Bro !", Toast.LENGTH_SHORT).show()
        }

        adsManager.setOnAdDismissListener {
            if (!isAdded) return@setOnAdDismissListener
            startTestFragment(testType,testLocation,testCount)
        }
    }

    private fun startTestFragment(testType: Int, testLocation: String, testCount: Int){
        when(testTypeFilter){
            1->{
                startTest(testType,testLocation,testCount)
            }
            3->{
                replaceFragment(HeartTestFragment(testLocation,testCount))
            }
            else -> {
                Toast.makeText(requireContext(), "Dasturda Texnik nosozlik bo'ldi !", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkLocation(testLocation: String, testCount: Int, testType : Int){
        firebaseManager.observeListVisibly("Test/$language/$testLocation"){ status->
            if (status){
                when(testType){
                    1, 3 -> {
                        ads(testLocation,testCount, testType)
                    }
                    else -> {
                        Snackbar.make(binding.recyclerView, "Bu test dastur versiyasiga mos emas ! \n Dasturni yangilang", Snackbar.LENGTH_SHORT)
                            .setBackgroundTint(Color.WHITE)
                            .setTextColor(Color.BLACK)
                            .show()
                    }
                }
            }else{
                Snackbar.make(binding.recyclerView, "Texnik ishlar olib borilmoqda !", Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(Color.WHITE)
                    .setTextColor(Color.BLACK)
                    .show()
            }
        }
    }

    private fun startTest(type: Int,testLocation: String,testCount: Int){
        when(type){
            1->{
                startMainFragment(TimerTestFragment(testLocation,testCount))
            }
            3->{
                startMainFragment(HeartTestFragment(testLocation,testCount))
            }
        }
    }

    private fun startShimmer() {
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.shimmerLayout.startShimmer()
        binding.recyclerView.visibility = View.GONE
    }

    private fun stopShimmer() {
        if (!isAdded) return
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE
    }
}