package uz.kmax.englishtest.presentation.fragment.tool

import android.content.Intent
import android.graphics.Color
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.englishtest.R
import uz.kmax.englishtest.data.tools.tools.SharedPref
import uz.kmax.englishtest.databinding.FragmentSettingsBinding
import uz.kmax.englishtest.presentation.MainActivity
import uz.kmax.englishtest.presentation.viewModel.SettingsViewModel
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : BaseFragmentWC<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {

    @Inject
    lateinit var sharedPref: SharedPref
    private val snowControlViewModel: SettingsViewModel by activityViewModels()

    override fun onViewCreated() {
        updateLanguageUI()
        updateTestModeUI()

        // Initialize Snow Animation
        binding.snowAnimationAble.isChecked = sharedPref.getAnimationStatus()
        binding.snowAnimationAble.setOnCheckedChangeListener { _, isChecked ->
            sharedPref.setSnowAnimationStatus(isChecked)
            snowControlViewModel.isSnowing.value = isChecked
        }

        // Initialize Theme Switches
        val currentMode = sharedPref.getThemeMode()
        binding.systemThemeSwitch.isChecked = currentMode == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM || currentMode == -1
        binding.nightModeSwitch.isChecked = currentMode == AppCompatDelegate.MODE_NIGHT_YES
        binding.nightModeSwitch.isEnabled = !binding.systemThemeSwitch.isChecked

        binding.systemThemeSwitch.setOnCheckedChangeListener { _, isChecked ->
            binding.nightModeSwitch.isEnabled = !isChecked
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                sharedPref.setThemeMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            } else {
                val mode = if (binding.nightModeSwitch.isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                AppCompatDelegate.setDefaultNightMode(mode)
                sharedPref.setThemeMode(mode)
            }
        }

        binding.nightModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!binding.systemThemeSwitch.isChecked) {
                val mode = if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                AppCompatDelegate.setDefaultNightMode(mode)
                sharedPref.setThemeMode(mode)
            }
        }

        binding.modeHeart.setOnClickListener {
            sharedPref.setTestType(3)
            updateTestModeUI()
            showSnackBar(it)
        }

        binding.modeInfinity.setOnClickListener {
            sharedPref.setTestType(1)
            updateTestModeUI()
            showSnackBar(it)
        }

        binding.langUz.setOnClickListener {
            sharedPref.setLanguage(getString(R.string.lang_uz), requireContext())
            updateLanguageUI()
            restartActivity()
        }

        binding.langEng.setOnClickListener {
            sharedPref.setLanguage(getString(R.string.lang_en), requireContext())
            updateLanguageUI()
            restartActivity()
        }
    }

    private fun updateLanguageUI() {
        val language = sharedPref.getLanguage().toString()
        if (language == "uz") {
            binding.langUzSelected.visibility = View.VISIBLE
            binding.langEnSelected.visibility = View.GONE
        } else {
            binding.langEnSelected.visibility = View.VISIBLE
            binding.langUzSelected.visibility = View.GONE
        }
    }

    private fun updateTestModeUI() {
        val testType = sharedPref.getTestType()
        if (testType == 3) {
            binding.modeHeartSelected.visibility = View.VISIBLE
            binding.modeInfinitySelected.visibility = View.GONE
        } else {
            binding.modeInfinitySelected.visibility = View.VISIBLE
            binding.modeHeartSelected.visibility = View.GONE
        }
    }

    private fun restartActivity() {
        val intent = Intent(requireContext(), MainActivity::class.java)
        startActivity(intent)
        activity?.finish()
    }

    private fun showSnackBar(view: View) {
        Snackbar.make(view, "Test rejimi muvaffaqiyatli o'zgartirildi!", Snackbar.LENGTH_SHORT)
            .setBackgroundTint(requireContext().getColor(R.color.eng_primary_light))
            .setTextColor(Color.WHITE)
            .show()
    }
}