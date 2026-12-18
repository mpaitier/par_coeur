package com.mpaitier.parcoeur.features.network.data.repositories

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.mpaitier.parcoeur.features.network.domain.repositories.NetworkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Follows the default network of the phone for the whole life of the app. A
// network counts once Android checked that it reaches the internet
// (VALIDATED): a Wi-Fi behind a login page does not.
class AndroidNetworkRepository(context: Context) : NetworkRepository {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val state = MutableStateFlow(connectivity.activeNetwork.isUsable())

    override val isOnline: StateFlow<Boolean> = state.asStateFlow()

    init {
        connectivity.registerDefaultNetworkCallback(
            object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                    state.value = capabilities.isUsable()
                }

                override fun onLost(network: Network) {
                    state.value = false
                }
            }
        )
    }

    private fun Network?.isUsable(): Boolean =
        this != null && connectivity.getNetworkCapabilities(this)?.isUsable() == true

    private fun NetworkCapabilities.isUsable(): Boolean = hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
