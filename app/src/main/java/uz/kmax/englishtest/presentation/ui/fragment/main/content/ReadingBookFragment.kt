package uz.kmax.englishtest.presentation.ui.fragment.main.content

import android.widget.Toast
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.englishtest.R
import uz.kmax.englishtest.data.ads.AdsManager
import uz.kmax.englishtest.data.tools.tools.onFragmentBackPressed
import uz.kmax.englishtest.databinding.FragmentReadingBookBinding
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class ReadingBookFragment(private var bookPath : String, private var bookName : String) : BaseFragmentWC<FragmentReadingBookBinding>(FragmentReadingBookBinding::inflate) {

    @Inject
    lateinit var adsManager: AdsManager

    override fun onViewCreated() {
        val window = requireActivity().window
        window.statusBarColor = this.resources.getColor(R.color.appTheme)
        binding.toolbar.title = bookName
        binding.pdfViewer.initWithFile(File(bookPath))

        adsManager.init()
        adsManager.loadBanners(binding.adView)

        binding.back.setOnClickListener {
            ads()
        }

        onFragmentBackPressed {
            ads()
        }
    }

    private fun ads(){
        adsManager.showAds(requireActivity()){
            startMainFragment(ReadingBookListFragment())
        }

        adsManager.setOnAdDismissListener {
            startMainFragment(ReadingBookListFragment())
        }

        adsManager.setOnAdClickListener {
            Toast.makeText(requireContext(), "Thank You Bro !", Toast.LENGTH_SHORT).show()
        }
    }
}