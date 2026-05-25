package com.personalvpn.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.VpnService
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.personalvpn.app.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            startVpn()
        } else {
            Toast.makeText(this, "VPN permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    private val stateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val state = intent.getStringExtra("state") ?: return
            val error = intent.getStringExtra("error")
            if (error != null) {
                viewModel.onError(error)
            } else {
                viewModel.onStateChange(state)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (!VpnConfig.isConfigured()) {
            showConfigError()
            return
        }

        setupUi()
        observeViewModel()
    }

    private fun setupUi() {
        binding.btnToggle.setOnClickListener {
            when (viewModel.uiState.value) {
                VpnState.CONNECTED -> disconnectVpn()
                VpnState.DISCONNECTED, VpnState.ERROR -> requestVpnPermission()
                else -> { /* connecting/disconnecting — ignore */ }
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                updateUi(state)
            }
        }
    }

    private fun updateUi(state: VpnState) {
        binding.tvStatus.text = state.label
        binding.tvStatus.setTextColor(ContextCompat.getColor(this, state.color))
        binding.btnToggle.text = state.buttonText
        binding.btnToggle.isEnabled = state != VpnState.CONNECTING && state != VpnState.DISCONNECTING
        binding.statusDot.setColorFilter(ContextCompat.getColor(this, state.color))
    }

    private fun requestVpnPermission() {
        val intent = VpnService.prepare(this)
        if (intent != null) {
            vpnPermissionLauncher.launch(intent)
        } else {
            startVpn()
        }
    }

    private fun startVpn() {
        viewModel.onConnecting()
        ContextCompat.startForegroundService(
            this,
            Intent(this, PersonalVpnService::class.java).apply {
                action = PersonalVpnService.ACTION_CONNECT
            }
        )
    }

    private fun disconnectVpn() {
        viewModel.onDisconnecting()
        startService(Intent(this, PersonalVpnService::class.java).apply {
            action = PersonalVpnService.ACTION_DISCONNECT
        })
    }

    private fun showConfigError() {
        binding.tvStatus.text = "Not configured"
        binding.tvStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
        binding.btnToggle.isEnabled = false
        binding.tvHint.text = "Open VpnConfig.kt and fill in your server details."
    }

    override fun onResume() {
        super.onResume()
        ContextCompat.registerReceiver(
            this, stateReceiver,
            IntentFilter("com.personalvpn.STATE_CHANGED"),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(stateReceiver)
    }
}
