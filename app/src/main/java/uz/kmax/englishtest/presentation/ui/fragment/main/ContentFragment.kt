package uz.kmax.englishtest.presentation.ui.fragment.main

import android.graphics.Color
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.englishtest.R
import uz.kmax.englishtest.data.adapter.ContentAdapter
import uz.kmax.englishtest.data.tools.filter.Filter
import uz.kmax.englishtest.data.tools.firebase.FirebaseManager
import uz.kmax.englishtest.data.ads.AdsManager
import uz.kmax.englishtest.data.tools.tools.SharedPref
import uz.kmax.englishtest.databinding.FragmentContentBinding
import uz.kmax.tarixtest.domain.models.main.MenuContentData
import uz.kmax.englishtest.presentation.ui.fragment.main.content.BookListFragment
import uz.kmax.englishtest.presentation.ui.fragment.main.content.ReadingBookFragment
import uz.kmax.englishtest.presentation.ui.fragment.main.content.ReadingBookListFragment
import javax.inject.Inject

@AndroidEntryPoint
class ContentFragment : BaseFragmentWC<FragmentContentBinding>(FragmentContentBinding::inflate) {
    private val adapter by lazy { ContentAdapter() }
    private lateinit var firebaseManager: FirebaseManager
    private var filter = Filter()
    private lateinit var shared : SharedPref
    private var language = "uz"

    @Inject
    lateinit var adsManager: AdsManager

    override fun onViewCreated() {
        /** Ads init */
        adsManager.init()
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
        firebaseManager.observeList("AllContent/$language", MenuContentData::class.java){
            if (it != null){
                adapter.setItems(filter.filterContent(it))
            }
        }
    }

    private fun ads(type: Int, contentLocation: String) {
        if (type == 1) {
            adsManager.showAds(requireActivity()) {
                replace(type, contentLocation)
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
            3->{

            }
            else->{
                Snackbar.make(binding.contentRecycleView, getString(R.string.contentWarningInfo), Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(Color.CYAN)
                    .setTextColor(Color.BLACK)
                    .show()
            }
        }
    }
}