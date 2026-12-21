package fr.gouv.ami.webview

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.gouv.ami.main.Screen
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
    val context = LocalContext.current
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