package com.personalvpn.app

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(VpnState.DISCONNECTED)
    val uiState: StateFlow<VpnState> = _uiState

    fun onConnecting() { _uiState.value = VpnState.CONNECTING }
    fun onDisconnecting() { _uiState.value = VpnState.DISCONNECTING }
    fun onError(msg: String) { _uiState.value = VpnState.ERROR }

    fun onStateChange(state: String) {
        _uiState.value = when (state) {
            "UP"   -> VpnState.CONNECTED
            "DOWN" -> VpnState.DISCONNECTED
            else   -> VpnState.DISCONNECTED
        }
    }
}

enum class VpnState(
    val label: String,
    val buttonText: String,
    val color: Int
) {
    DISCONNECTED("Disconnected", "Connect", android.R.color.holo_red_light),
    CONNECTING("Connecting...", "Connecting...", android.R.color.holo_orange_light),
    CONNECTED("Connected", "Disconnect", android.R.color.holo_green_dark),
    DISCONNECTING("Disconnecting...", "Disconnecting...", android.R.color.holo_orange_light),
    ERROR("Error", "Retry", android.R.color.holo_red_dark),
}
