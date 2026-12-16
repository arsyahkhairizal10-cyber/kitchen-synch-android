package com.kitchensynch.app.ui.product

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kitchensynch.app.R
import com.kitchensynch.app.data.api.EndpointMode
import com.kitchensynch.app.data.api.ServerConfig
import com.kitchensynch.app.databinding.DialogServerSettingsBinding

class ServerSettingsDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val viewModel = ViewModelProvider(requireActivity())[ProductViewModel::class.java]
        val config = viewModel.serverConfig

        val binding = DialogServerSettingsBinding.inflate(layoutInflater)
        binding.etBaseUrl.setText(config.baseUrl)
        binding.etTenantId.setText(config.tenantId)

        if (config.endpointMode == EndpointMode.PUBLIC_MENUS) {
            binding.rbPublicMenus.isChecked = true
        } else {
            binding.rbAllMenus.isChecked = true
        }

        binding.btnPresetEmulator.setOnClickListener {
            binding.etBaseUrl.setText(ServerConfig.DEFAULT_BASE_URL)
        }

        binding.btnPresetLocalhost.setOnClickListener {
            binding.etBaseUrl.setText(ServerConfig.LOCALHOST_BASE_URL)
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.server_dialog_title)
            .setView(binding.root)
            .setPositiveButton(R.string.btn_save_reload) { _, _ ->
                val rawUrl = binding.etBaseUrl.text?.toString().orEmpty()
                val rawTenant = binding.etTenantId.text?.toString().orEmpty()
                val selectedMode = if (binding.rbAllMenus.isChecked) {
                    EndpointMode.ALL_MENUS
                } else {
                    EndpointMode.PUBLIC_MENUS
                }

                viewModel.updateServerSettings(rawUrl, rawTenant, selectedMode)
                Toast.makeText(
                    requireContext(),
                    "Menghubungkan ke ${ServerConfig.normalizeBaseUrl(rawUrl)}",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNeutralButton(R.string.btn_reset_default) { _, _ ->
                viewModel.resetServerSettings()
                Toast.makeText(
                    requireContext(),
                    "Pengaturan API dikembalikan ke default",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .create()
    }

    companion object {
        const val TAG = "ServerSettingsDialog"
    }
}
