package fr.gouv.ami.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.gouv.ami.data.repository.checkAuth
import fr.gouv.ami.utils.storage.LowStorageManager
import fr.gouv.ami.webview.WebViewType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface AppState {
    data object Loading : AppState
    data object Connected : AppState
    data object Disconnected : AppState
}

class AppViewModel : ViewModel() {
    private val TAG = this::class.java.simpleName
    private val _appState = MutableStateFlow<AppState>(
        AppState.Loading
    )

    val appState = _appState.asStateFlow()

    fun checkConnection(storage: LowStorageManager) {
        viewModelScope.launch {
            val token = storage.getBearerToken()
            if (token != null) {
                val authenticationFlow = checkAuth(token)
                authenticationFlow
                    .catch { e ->
                        _appState.value = AppState.Disconnected
                        Log.e(TAG, "Error", e)
                    }
                    .collect { response ->
                        // if the server return a successful response then the user is connected
                        // isAuthenticated is always true
                        if (response.isSuccessful) {
                            _appState.value = AppState.Connected
                            Log.d(TAG, "Successfully: user is connected with bearer $token")
                        } else {
                            Log.e(
                                TAG,
                                "Error: ${response.code()} - ${response.message()}"
                            )
                            _appState.value = AppState.Disconnected
                            storage.clearBearer()
                        }
                    }
            } else {
                _appState.value = AppState.Disconnected
            }
        }
    }

    fun getConnectionDestination(): String {
        return if (_appState.value == AppState.Connected)
            "${Screen.WebView.name}?webViewType=${WebViewType.HOME.name}"
        else
            Screen.FranceConnection.name
    }
}