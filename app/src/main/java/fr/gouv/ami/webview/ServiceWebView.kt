package fr.gouv.ami.webview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.gouv.ami.Screen
import fr.gouv.ami.components.BackBar
import fr.gouv.ami.components.TrustedUrlsRequestDialog
import fr.gouv.ami.components.webview.AMIWebView
import fr.gouv.ami.global.BaseScreen
import fr.gouv.ami.home.WebViewViewModel
import fr.gouv.ami.home.WebViewViewModelFactory
import fr.gouv.ami.notifications.NotificationViewModel

@Composable
fun ServiceWebView(
    startUrl: String,
    notificationViewModel: NotificationViewModel,
    navigate: (Screen, String?, WebViewType?) -> Unit,
    backButton: () -> Unit,
    webViewType: WebViewType
) {
    val webViewViewModel = viewModel<WebViewViewModel>(
        factory = WebViewViewModelFactory(webViewType)
    )
    webViewViewModel.currentUrl = startUrl
    BaseScreen(viewModel = webViewViewModel) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            BackBar {
                backButton()
            }

            AMIWebView(
                webViewViewModel,
                notificationViewModel,
                navigate = navigate
            )
        }
        if (!webViewViewModel.isTrustZone) {
            TrustedUrlsRequestDialog(
                onDismissRequest = {
                    // user remains within AMI
                    webViewViewModel.isTrustZone = true
                },
                onConfirmation = {
                    webViewViewModel.isTrustZone = true
                }
            )
        }
    }
}