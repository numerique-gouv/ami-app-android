package fr.gouv.ami.webview

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.gouv.ami.main.Screen
import fr.gouv.ami.components.HomeActivateNotificationsDialog
import fr.gouv.ami.components.TrustedUrlsRequestDialog
import fr.gouv.ami.components.webview.AMIWebView
import fr.gouv.ami.global.BaseScreen
import fr.gouv.ami.home.WebViewViewModel
import fr.gouv.ami.home.WebViewViewModelFactory
import fr.gouv.ami.notifications.NotificationViewModel
import androidx.core.net.toUri

@Composable
fun HomeWebView(
    startUrl: String,
    notificationViewModel: NotificationViewModel,
    navigate: (Screen, String?, WebViewType?) -> Unit,
    navigateToSettings: () -> Unit
) {
    val TAG = "HomeWebView"
    val context = LocalContext.current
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
                    navigateToSettings()
                }
            )
        }
        if (!webViewViewModel.isTrustZone) {
            TrustedUrlsRequestDialog(
                onDismissRequest = {
                    // user remains within AMI
                    webViewViewModel.isTrustZone = true
                },
                onConfirmation = {
                    // the user exits AMI application
                    // the url is open in a browser
                    webViewViewModel.isTrustZone = true
                    val browserIntent = Intent(
                        Intent.ACTION_VIEW,
                        webViewViewModel.pendingUrl.toString().toUri()
                    )
                    context.startActivity(browserIntent)
                }
            )
        }
    }
}