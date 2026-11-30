package com.example.nutriscan.common

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Observateur de connectivité réseau basé sur ConnectivityManager.NetworkCallback.
 * Émet l'état de connexion (connecté / hors ligne) en temps réel.
 */
class NetworkConnectivityObserver(context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    val isOnline: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            // Signale le retour de la connexion internet
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            // Signale la perte de la connexion internet
            override fun onLost(network: Network) {
                trySend(false)
            }

            // Signale qu'aucun réseau utilisable n'est disponible
            override fun onUnavailable() {
                trySend(false)
            }
        }

        // Émission initiale immédiate
        val isInitiallyConnected = checkCurrentConnectivity()
        trySend(isInitiallyConnected)

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        try {
            connectivityManager.registerNetworkCallback(request, callback)
        } catch (e: Exception) {
            trySend(true) // Fallback sécurisé en cas d'erreur
        }

        awaitClose {
            try {
                connectivityManager.unregisterNetworkCallback(callback)
            } catch (e: Exception) {
                // Ignore si déjà désenregistré
            }
        }
    }.distinctUntilChanged()

    /** Vérifie de façon synchrone si le réseau actif dispose d'un accès Internet. */
    private fun checkCurrentConnectivity(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
