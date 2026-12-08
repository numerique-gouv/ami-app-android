package fr.gouv.ami.notifications

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import fr.gouv.ami.global.BaseViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class NotificationViewModel : BaseViewModel() {

    var showNotificationPermissionGrantedBanner by mutableStateOf(false)
        private set
    var showActivateNotificationDialog by mutableStateOf(false)

    private val _executeJavaScript = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val executeJavaScript = _executeJavaScript.asSharedFlow()

    fun showNotificationPermissionGrantedBanner() {
        showNotificationPermissionGrantedBanner = true
    }

    fun dismissNotificationPermissionGrantedBanner() {
        showNotificationPermissionGrantedBanner = false
    }

    fun runJavaScript(script: String) {
        _executeJavaScript.tryEmit(script)
    }

    fun updatePushNotificationStatusInWebApp(context: Context) {
        val isEnabled = NotificationPermissionManager().isPermissionGranted(context)
        val script =
            "window.NativeAppState.setPushNotificationEnabled($isEnabled);"
        runJavaScript(script)
    }
}