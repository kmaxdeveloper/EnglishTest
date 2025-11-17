package uz.kmax.englishtest.presentation.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import uz.kmax.englishtest.domain.models.setting.LangChange

class LanguageViewModel : ViewModel() {
    val isChanged = MutableLiveData<LangChange>()
}