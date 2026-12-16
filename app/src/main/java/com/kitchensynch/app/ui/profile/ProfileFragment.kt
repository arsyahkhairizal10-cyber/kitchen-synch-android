package com.kitchensynch.app.ui.profile

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.kitchensynch.app.R
import com.kitchensynch.app.databinding.FragmentProfileBinding

/**
 * Halaman Profil Developer (Ketentuan No. 4):
 * Menampilkan gambar, nama, email, no_hp, prodi, jurusan, dan perguruan tinggi.
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rowEmail.setOnClickListener {
            val email = getString(R.string.dev_email)
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
            try {
                startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(requireContext(), "Email: $email", Toast.LENGTH_SHORT).show()
            }
        }

        binding.rowPhone.setOnClickListener {
            val phone = getString(R.string.dev_phone)
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            try {
                startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(requireContext(), "No. HP: $phone", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
