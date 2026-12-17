package fr.gouv.ami.webview

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.gouv.ami.Screen
import fr.gouv.ami.components.HomeActivateNotificationsDialog
import fr.gouv.ami.components.TrustedUrlsRequestDialog
import fr.gouv.ami.components.webview.AMIWebView
import fr.gouv.ami.global.BaseScreen
import fr.gouv.ami.home.WebViewViewModel
import fr.gouv.ami.home.WebViewViewModelFactory
import fr.gouv.ami.notifications.NotificationViewModel

@Composable
fun HomeWebView(
    startUrl: String,
    notificationViewModel: NotificationViewModel,
    navigate: (Screen, String?, WebViewType?) -> Unit,
    navigateToSettings: () -> Unit
) {
    val TAG = "HomeWebView"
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
                }
            )
        }
    }
}