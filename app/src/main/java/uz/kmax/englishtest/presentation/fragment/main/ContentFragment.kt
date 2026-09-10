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
import uz.kmax.englishtest.R
import uz.kmax.englishtest.data.adapter.ContentAdapter
import uz.kmax.englishtest.data.adapter.ContentListElement
import uz.kmax.englishtest.data.tools.filter.Filter
import uz.kmax.englishtest.data.tools.firebase.FirebaseManager
import uz.kmax.englishtest.data.ads.AdsManager
import uz.kmax.englishtest.data.tools.tools.SharedPref
import uz.kmax.englishtest.databinding.FragmentContentBinding
import uz.kmax.tarixtest.domain.models.main.MenuContentData
import uz.kmax.englishtest.presentation.fragment.content.BookListFragment
import uz.kmax.englishtest.presentation.fragment.content.ReadingBookListFragment
import javax.inject.Inject

@AndroidEntryPoint
class ContentFragment : BaseFragmentWC<FragmentContentBinding>(FragmentContentBinding::inflate) {
    private val adapter by lazy { ContentAdapter() }
    private lateinit var firebaseManager: FirebaseManager
    private var filter = Filter()
    private lateinit var shared : SharedPref
    private var language = "uz"
    private var nativeAdView: View? = null
    private var originalContentData: ArrayList<MenuContentData>? = null

    @Inject
    lateinit var adsManager: AdsManager

    override fun onViewCreated() {
        /** Ads init */
        adsManager.init()
        loadNativeAd()
        /** Ads init */

        firebaseManager = FirebaseManager()
        getContentData()

        shared = SharedPref(requireContext())
        language = shared.getLanguage().toString()
        binding.contentRecycleView.layoutManager = LinearLayoutManager(requireContext())
        binding.contentRecycleView.adapter = adapter

        adapter.setOnTaskListener { contentType, contentLocation ->
            ads(contentType,contentLocation)
        }
    }

    private fun getContentData() {
        val shimmerStartTime = System.currentTimeMillis()
        firebaseManager.observeListSingle("AllContent/$language", MenuContentData::class.java){
            if (it != null){
                if (!isAdded || isDetached || view == null) return@observeListSingle

                val elapsed = System.currentTimeMillis() - shimmerStartTime
                val remaining = 2000L - elapsed

                viewLifecycleOwner.lifecycleScope.launch {
                    if (remaining > 0) delay(remaining)
                    if (!isAdded || isDetached || view == null) return@launch
                    stopShimmer()
                    originalContentData = filter.filterContent(it)
                    updateListWithAds()
                }
            }
        }
    }

    private fun loadNativeAd() {
        adsManager.loadNativeAd(binding.contentRecycleView) { adView ->
            if (isAdded && adView != null) {
                nativeAdView = adView
                updateListWithAds()
            }
        }
    }

    private fun updateListWithAds() {
        val contents = originalContentData ?: return
        val items = mutableListOf<ContentListElement>()
        
        contents.forEach { content ->
            items.add(ContentListElement.ContentItem(content))
        }
        
        if (nativeAdView != null) {
            items.add(ContentListElement.AdItem(nativeAdView!!))
        }

        adapter.submitList(items)
    }

    private fun ads(type: Int, contentLocation: String) {
        if (type == 1) {
            adsManager.showAds(requireActivity()) {
                if (!it) replace(type, contentLocation)
            }
        }else{
            replace(type,contentLocation)
        }

        adsManager.setOnAdClickListener {
            Toast.makeText(requireContext(), "Thank You !", Toast.LENGTH_SHORT).show()
        }

        adsManager.setOnAdDismissListener {
            replace(type, contentLocation)
        }
    }

    private fun replace(type: Int, location : String) {
        when (type) {
            1 -> {
                replaceFragment(ReadingBookListFragment())
            }
            2->{
                replaceFragment(BookListFragment())
            }
            else->{
                Snackbar.make(binding.contentRecycleView, getString(R.string.contentWarningInfo), Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(Color.CYAN)
                    .setTextColor(Color.BLACK)
                    .show()
            }
        }
    }

    private fun startShimmer() {
        binding.shimmerLayout.visibility = View.VISIBLE
        binding.shimmerLayout.startShimmer()
        binding.contentRecycleView.visibility = View.GONE
    }

    private fun stopShimmer() {
        if (!isAdded) return
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.visibility = View.GONE
        binding.contentRecycleView.visibility = View.VISIBLE
    }
}