package uz.kmax.englishtest.presentation.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SettingsViewModel : ViewModel() {
    val isSnowing = MutableLiveData<Boolean>()
}
