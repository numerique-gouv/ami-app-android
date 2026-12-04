package fr.gouv.ami.webview

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.gouv.ami.MainActivity
import fr.gouv.ami.Screen
import fr.gouv.ami.components.HomeActivateNotificationsDialog
import fr.gouv.ami.components.webview.AMIWebView
import fr.gouv.ami.global.BaseScreen
import fr.gouv.ami.global.PermissionManager
import fr.gouv.ami.home.WebViewViewModel
import fr.gouv.ami.home.WebViewViewModelFactory
import fr.gouv.ami.notifications.NotificationViewModel

@Composable
fun HomeWebView(
    startUrl: String,
    notificationViewModel: NotificationViewModel,
    navigate: (Screen, String?, WebViewType?) -> Unit,
) {
    val TAG = "HomeWebView"
    val context = LocalContext.current as MainActivity
    val webViewViewModel = viewModel<WebViewViewModel>(
        factory = WebViewViewModelFactory(WebViewType.HOME)
    )
    webViewViewModel.currentUrl = startUrl

    BaseScreen(viewModel = webViewViewModel) {
        AMIWebView(
            webViewViewModel,
            notificationViewModel,
            navigate = navigate
        )
        if (notificationViewModel.showActivateNotificationDialog) {
            HomeActivateNotificationsDialog(
                onDismissRequest = {
                    notificationViewModel.showActivateNotificationDialog = false
                },
                onConfirmation = {
                    notificationViewModel.showActivateNotificationDialog = false
                    PermissionManager(context).requestNotificationPermission { granted ->
                        Log.d(TAG, "granted : $granted")
                        if (granted) {
                            notificationViewModel.updatePushNotification(context)
                        }
                    }
                }
            )
        }
    }
}