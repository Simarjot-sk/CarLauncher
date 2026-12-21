package com.simarjot.carlauncher.ui.drawer

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.simarjot.carlauncher.R
import com.simarjot.carlauncher.core.launcher.AppLauncher
import com.simarjot.carlauncher.core.ui.ImmersiveActivity
import com.simarjot.carlauncher.data.model.AppLaunchTarget
import com.simarjot.carlauncher.databinding.ActivityAppDrawerBinding
import com.simarjot.carlauncher.ui.settings.LauncherSettingsActivity
import kotlinx.coroutines.launch

/**
 * Fullscreen grid of installed launchable applications.
 */
class AppDrawerActivity : ImmersiveActivity() {

    companion object {
        // 5 columns fits 1024x600 landscape screens cleanly
        private const val GRID_COLUMNS = 5
    }

    private lateinit var binding: ActivityAppDrawerBinding
    private val viewModel: AppDrawerViewModel by viewModels { AppDrawerViewModel.Factory }
    private val appLauncher by lazy { AppLauncher(this) }

    private val appAdapter = AppGridAdapter { app ->
        when (val target = app.target) {
            is AppLaunchTarget.ExternalApp -> {
                appLauncher.launch(
                    packageName = target.packageName,
                    label = app.label,
                    failureMessageRes = R.string.error_cannot_launch_app
                )
            }
            AppLaunchTarget.LauncherSettings -> {
                startActivity(Intent(this, LauncherSettingsActivity::class.java))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppDrawerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.rvApps.apply {
            layoutManager = GridLayoutManager(this@AppDrawerActivity, GRID_COLUMNS)
            setHasFixedSize(true)
            adapter = appAdapter
        }

        observeUiState()
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        AppDrawerUiState.Loading -> {
                            binding.progressBar.isVisible = true
                        }
                        is AppDrawerUiState.Content -> {
                            binding.progressBar.isVisible = false
                            appAdapter.submitList(state.apps)
                        }
                    }
                }
            }
        }
    }
}
