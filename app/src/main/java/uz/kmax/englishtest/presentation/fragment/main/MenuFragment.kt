package uz.kmax.englishtest.presentation.fragment.main

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.navigation.NavigationView
import com.google.android.play.core.review.ReviewException
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.review.model.ReviewErrorCode
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.base.fragmentcontroller.InnerFragmentController
import uz.kmax.englishtest.R
import uz.kmax.englishtest.data.tools.tools.SharedPref
import uz.kmax.englishtest.databinding.FragmentMenuBinding
import uz.kmax.englishtest.presentation.fragment.other.AdminFragment
import uz.kmax.englishtest.presentation.fragment.other.PrivacyFragment
import uz.kmax.englishtest.presentation.fragment.tool.SettingsFragment
import uz.kmax.englishtest.presentation.viewModel.SettingsViewModel
import javax.inject.Inject

@AndroidEntryPoint
class MenuFragment : BaseFragmentWC<FragmentMenuBinding>(FragmentMenuBinding::inflate) {
    private lateinit var toggleBar: ActionBarDrawerToggle

    @Inject
    lateinit var shared: SharedPref

    private val settingsViewModel : SettingsViewModel by activityViewModels()

    override fun onViewCreated() {
        val window = requireActivity().window
        window.statusBarColor = ContextCompat.getColor(requireContext(), R.color.appTheme)

        InnerFragmentController.init(R.id.innerContainer, childFragmentManager)
        replaceInnerFragment(TestListFragment())

        toggleBar = ActionBarDrawerToggle(
            requireActivity(),
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggleBar)
        toggleBar.syncState()

        // Bottom Navigation: Show original PNG colors
        binding.bottomNavigation.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.appTheme))
        binding.bottomNavigation.itemIconTintList = null
        binding.bottomNavigation.itemTextColor = ContextCompat.getColorStateList(requireContext(), R.color.bottom_nav_item_color)
        binding.bottomNavigation.itemActiveIndicatorColor = ColorStateList.valueOf(Color.parseColor("#33FFFFFF"))

        // Side Navigation (Drawer): Theme icons with primary colors
        binding.navigationMenu.itemIconTintList = ContextCompat.getColorStateList(requireContext(), R.color.nav_item_text_color)
        binding.navigationMenu.setCheckedItem(R.id.homePage)
        
        binding.toolbar.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.appTheme))

        if (shared.getAnimationStatus()){
            binding.snowAnimation.visibility = View.VISIBLE
            binding.snowAnimation.setSnowflakeImages(R.drawable.image_snowflake3,R.drawable.image_snowflake,R.drawable.image_snowflake2)
            binding.snowAnimation.startSnow()
        }else{
            binding.snowAnimation.visibility = View.GONE
            binding.snowAnimation.stopSnow()
        }

        settingsViewModel.isSnowing.observe(viewLifecycleOwner) { state ->
            if (state == true) {
                binding.snowAnimation.visibility = View.VISIBLE
                binding.snowAnimation.startSnow()
            } else {
                binding.snowAnimation.visibility = View.GONE
                binding.snowAnimation.stopSnow()
            }
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.action_home -> {
                    replaceInnerFragment(TestListFragment())
                    true
                }
                R.id.action_content -> {
                    replaceInnerFragment(ContentFragment())
                    true
                }
                R.id.action_settings ->{
                    replaceInnerFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }

        binding.navigationMenu.setNavigationItemSelectedListener(NavigationView.OnNavigationItemSelectedListener { item ->
            item.isChecked = true
            when (item.itemId) {
                R.id.homePage -> {
                    replaceInnerFragment(TestListFragment())
                    closeDrawer()
                }

                R.id.ratingApp -> {
                    val manager = ReviewManagerFactory.create(requireContext())
                    val request = manager.requestReviewFlow()
                    request.addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val reviewInfo = task.result
                            val flow = manager.launchReviewFlow(requireActivity(), reviewInfo)
                            flow.addOnCompleteListener { result ->
                                if (result.isCanceled) {
                                    toast("Dasturni baholash bekor qilindi !")
                                } else if (result.isSuccessful) {
                                    toast("Dastur baholandi !!!")
                                } else if (result.isComplete) {
                                    toast("Baholash tugatildi !")
                                }
                            }
                        } else {
                            @ReviewErrorCode val reviewErrorCode =
                                (task.exception as ReviewException).errorCode
                        }
                    }
                    closeDrawer()
                }

                R.id.devConnection -> {
                    replaceInnerFragment(AdminFragment())
                    closeDrawer()
                }

                R.id.privacyPolicy -> {
                    replaceInnerFragment(PrivacyFragment())
                    closeDrawer()
                }

                else -> return@OnNavigationItemSelectedListener true
            }
            true
        })


    }

    private fun closeDrawer() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START, true)
        }
    }

    private fun toast(message : String){
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun replaceInnerFragment(fragment : Fragment){
        InnerFragmentController.innerController?.startInnerMainFragment(fragment)
    }
}