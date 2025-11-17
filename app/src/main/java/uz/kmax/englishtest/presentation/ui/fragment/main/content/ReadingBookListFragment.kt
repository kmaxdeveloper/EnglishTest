package uz.kmax.englishtest.presentation.ui.fragment.main.content

import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.englishtest.R
import uz.kmax.englishtest.data.adapter.ReadingBookListAdapter
import uz.kmax.englishtest.data.ads.AdsManager
import uz.kmax.englishtest.data.tools.file.SaveFiles.saveFileToDownloads
import uz.kmax.englishtest.data.tools.file.SaveFiles.saveFileToDownloadsLegacy
import uz.kmax.englishtest.data.tools.filter.Filter
import uz.kmax.englishtest.data.tools.firebase.FirebaseManager
import uz.kmax.englishtest.data.tools.tools.FindFileFromDevice
import uz.kmax.englishtest.data.tools.tools.SharedPref
import uz.kmax.englishtest.data.tools.tools.onFragmentBackPressed
import uz.kmax.englishtest.databinding.FragmentReadingBookListBinding
import uz.kmax.englishtest.presentation.ui.dialog.DialogBookNotExist
import uz.kmax.englishtest.presentation.ui.fragment.main.MenuFragment
import uz.kmax.tarixtest.domain.models.main.BaseBookData
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class ReadingBookListFragment : BaseFragmentWC<FragmentReadingBookListBinding>(
    FragmentReadingBookListBinding::inflate
) {
    private val adapter by lazy{
        ReadingBookListAdapter()
    }

    private lateinit var firebaseManager: FirebaseManager
    private var filter = Filter()
    private var language : String = ""
    private var dialog = DialogBookNotExist()
    private var bookPath : String = ""
    private var bookName : String = ""

    @Inject
    lateinit var sharedPref: SharedPref
    @Inject
    lateinit var adsManager: AdsManager

    override fun onViewCreated() {
        val window = requireActivity().window
        window.statusBarColor = this.resources.getColor(R.color.appTheme)
        firebaseManager = FirebaseManager()
        language = sharedPref.getLanguage().toString()
        getReadingBookList()

        binding.bookRecycleView.layoutManager = LinearLayoutManager(requireContext())
        binding.bookRecycleView.adapter = adapter

        adsManager.init()

        binding.back.setOnClickListener{
            startMainFragment(MenuFragment())
        }

        onFragmentBackPressed {
            startMainFragment(MenuFragment())
        }

        adsManager.setOnAdDismissListener {
            startMainFragment(ReadingBookFragment(bookPath,bookName))
        }

        adapter.setOnItemSendListener {
            val path = FindFileFromDevice().findPdfFile("${it.bookLocation}.pdf")
            if (path.isNotEmpty()){
                bookPath = path
                bookName = it.bookName
                adsManager.showAds(requireActivity()){ book->
                    startMainFragment(ReadingBookFragment(path,it.bookLocation))
                }
            }else{
                dialog.show(requireContext(),it.bookLocation)
                dialog.setOnDownloadNowListener { type ->
                    when(type){
                        1->{
                            downloadAndSavePDF(requireContext(),"${it.bookLocation}.pdf","EnglishTest/Content/ReadingBooks/Books/${it.bookLocation}.pdf"){ fileUri->
                                if (fileUri.isNotEmpty()){
                                    bookPath = fileUri
                                    dialog.setDownloadInfo("✅ Yuklab olindi !")
                                    dialog.setType(2,"✅ Kitobni ochish")
                                }else{
                                    dialog.setType(1,"Qayta yuklash")
                                    dialog.setDownloadInfo("Xatolik yuz berdi . Kitobni qayta yuklang !")
                                }
                            }
                        }
                        2->{
                            dialog.dismissDialog()
                            startMainFragment(ReadingBookFragment(bookPath, it.bookName))
                        }
                        else->{
                            Toast.makeText(requireContext(), "Xatolik yuz berdi !", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun downloadAndSavePDF(context : Context, fileName : String, path: String,onComplete: (String) -> Unit){
        val storageRef = FirebaseStorage.getInstance().reference.child(path)

        val tempFile = File.createTempFile("temp_",".pdf",context.cacheDir)
        storageRef.getFile(tempFile)
            .addOnProgressListener { taskSnapshot ->
                dialog.setDownloadInfo("Yuklanmoqda .....")
                val progress = (100.0 * taskSnapshot.bytesTransferred / taskSnapshot.totalByteCount).toInt()
                dialog.downloadProgress(progress)
            }
            .addOnSuccessListener {
                val savedUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
                    saveFileToDownloads(context,fileName,tempFile)
                }else{
                    saveFileToDownloadsLegacy(fileName,tempFile)
                }

                onComplete(savedUri)
            }
            .addOnFailureListener { exception ->
                dialog.setType(1,"Xatolik yuz berdi !")
                Log.d("FirebaseDownload", "Error: ${exception.message}")
                onComplete("")
            }
    }


    private fun getReadingBookList() {
        firebaseManager.observeList("Content/$language/ReadingBooks", BaseBookData::class.java){
            if (it != null){
                adapter.setItems(filter.filterBook(it))
            }
        }
    }
}