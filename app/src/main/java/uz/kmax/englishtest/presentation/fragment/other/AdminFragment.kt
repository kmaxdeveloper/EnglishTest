package uz.kmax.englishtest.presentation.fragment.other

import android.content.Intent
import android.net.Uri
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.englishtest.R
import uz.kmax.englishtest.databinding.FragmentAdminBinding

class AdminFragment : BaseFragmentWC<FragmentAdminBinding>(FragmentAdminBinding::inflate) {
    override fun onViewCreated() {
        binding.cardTelegram.setOnClickListener {
            val telegramId = getString(R.string.AdminTelegram)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/${telegramId.replace("@", "")}"))
            startActivity(intent)
        }

        binding.cardGmail.setOnClickListener {
            val email = getString(R.string.AdminGmail)
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$email")
                putExtra(Intent.EXTRA_SUBJECT, "English Test App Feedback")
            }
            startActivity(intent)
        }
    }
}