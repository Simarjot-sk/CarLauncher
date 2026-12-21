package com.simarjot.carlauncher.ui.settings

import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.simarjot.carlauncher.R
import com.simarjot.carlauncher.core.launcher.DefaultLauncherManager
import com.simarjot.carlauncher.core.ui.ImmersiveActivity
import com.simarjot.carlauncher.databinding.ActivityLauncherSettingsBinding
import kotlinx.coroutines.launch

/**
 * Settings screen allowing the user to set or remove Car Launcher as the default
 * Home app and view the installed app version.
 */
class LauncherSettingsActivity : ImmersiveActivity() {

    private lateinit var binding: ActivityLauncherSettingsBinding
    private val viewModel: LauncherSettingsViewModel by viewModels { LauncherSettingsViewModel.Factory }
    private val defaultLauncherManager by lazy { DefaultLauncherManager(this) }

    private val defaultLauncherRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDefaultLauncherStatus()
        if (!defaultLauncherManager.isDefaultLauncher()) {
            defaultLauncherManager.openHomeSettingsFallback(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLauncherSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeUiState()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDefaultLauncherStatus()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnSetAsDefault.setOnClickListener {
            defaultLauncherManager.openDefaultLauncherPrompt(
                launcherContext = this,
                roleRequestLauncher = defaultLauncherRoleLauncher
            )
        }

        binding.btnRemoveDefault.setOnClickListener {
            defaultLauncherManager.removeDefaultLauncher(this)
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val statusRes = if (state.isDefaultLauncher) {
                        R.string.launcher_settings_status_default
                    } else {
                        R.string.launcher_settings_status_not_default
                    }
                    val statusColorRes = if (state.isDefaultLauncher) {
                        R.color.pixel_primary
                    } else {
                        R.color.pixel_on_surface_variant
                    }

                    binding.tvDefaultStatus.setText(statusRes)
                    binding.tvDefaultStatus.setTextColor(
                        ContextCompat.getColor(this@LauncherSettingsActivity, statusColorRes)
                    )

                    binding.btnSetAsDefault.isEnabled = !state.isDefaultLauncher
                    binding.btnSetAsDefault.alpha = if (state.isDefaultLauncher) 0.4f else 1.0f

                    binding.btnRemoveDefault.isEnabled = state.isDefaultLauncher
                    binding.btnRemoveDefault.alpha = if (state.isDefaultLauncher) 1.0f else 0.4f

                    binding.tvAppVersion.text = getString(
                        R.string.launcher_settings_version_value,
                        state.versionInfo.versionName,
                        state.versionInfo.versionCode
                    )
                }
            }
        }
    }
}
