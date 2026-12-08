package fr.gouv.ami.components.webview

import android.Manifest
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.webkit.JavascriptInterface
import android.view.ViewGroup
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import fr.gouv.ami.MainActivity
import fr.gouv.ami.R
import fr.gouv.ami.Screen
import fr.gouv.ami.api.baseUrl
import fr.gouv.ami.components.ImportFileBottomSheet
import fr.gouv.ami.components.InformationBanner
import fr.gouv.ami.components.InformationType
import fr.gouv.ami.components.PrimaryButton
import fr.gouv.ami.components.SecondaryButton
import fr.gouv.ami.components.webview.webviewClient.AMIWebViewClient
import fr.gouv.ami.data.models.UrlAliases
import fr.gouv.ami.data.models.UrlNavigation
import fr.gouv.ami.global.PermissionManager
import fr.gouv.ami.home.WebViewViewModel
import fr.gouv.ami.home.scripts.NativeInfosScripts.Companion.nativeInfosScript
import fr.gouv.ami.home.scripts.EventsScripts.EventWebview
import fr.gouv.ami.home.scripts.NativeAppStateScripts.Companion.nativeAppStateScript
import fr.gouv.ami.notifications.FirebaseService
import fr.gouv.ami.notifications.NotificationViewModel
import fr.gouv.ami.ui.theme.AMITheme
import fr.gouv.ami.utils.FileUtils
import fr.gouv.ami.utils.storage.LowStorageManager
import fr.gouv.ami.webview.WebViewType
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AMIWebView(
    webViewViewModel: WebViewViewModel,
    notificationViewModel: NotificationViewModel,
    navigate: (Screen, String?, WebViewType?) -> Unit
) {
    val TAG = "WebViewScreen"
    var isLoading by remember { mutableStateOf(false) }
    val swipeRefreshRef = remember { mutableStateOf<SwipeRefreshLayout?>(null) }
    val activity = LocalContext.current as MainActivity
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        if (webViewViewModel.webView == null) {
            webViewViewModel.webView = WebView(activity).apply {

                settings.javaScriptEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                settings.domStorageEnabled = true
                Log.d(
                    TAG,
                    "Creating AMIWebViewClient with baseURL ${baseUrl} and currentUrl is ${webViewViewModel.currentUrl}"
                )
                webChromeClient = object : WebChromeClient() {
                    // Required for Android WebView to handle beforeunload confirmation dialogs
                    override fun onJsBeforeUnload(
                        view: WebView?,
                        url: String?,
                        message: String?,
                        result: JsResult?
                    ): Boolean {
                        Log.d(TAG, "onJsBeforeUnload is called")
                        return super.onJsBeforeUnload(view, url, message, result)
                    }
                }
                webViewClient = AMIWebViewClient(
                    webViewModel = webViewViewModel,
                    onUrlChanged =
                        {
                            webViewViewModel.onUrlChanged(it)
                        },
                    onLoadingChanged = { isLoading = it },
                    onCanGoBackChanged = { webViewViewModel.canGoBack = it },
                    onPageFinished = {
                        webViewViewModel.notifyPageFinished()
                    },
                    onSslError = { webViewViewModel.showSSLErrorBanner() },
                    navigate = navigate
                )

                if (
                    WebViewFeature.isFeatureSupported(
                        WebViewFeature.DOCUMENT_START_SCRIPT
                    ) && webViewViewModel.webViewType == WebViewType.HOME
                ) {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        nativeInfosScript(context),
                        setOf("*")
                    )
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        nativeAppStateScript(context),
                        setOf("*")
                    )
                }

                setDownloadListener { url, userAgent, contentDisposition, mimeType, contentLength ->
                    FileUtils(context).downloadFile(
                        url.toUri(),
                        contentDisposition,
                        mimeType
                    )
                }

                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun onEvent(eventName: String, dataJson: String) {
                        Log.d("WebView", "Event received: $eventName - $dataJson")
                        val storage = LowStorageManager(context)
                        val event = EventWebview.fromValue(eventName)
                        when (event) {
                            EventWebview.USER_LOGGED_IN -> {
                                // Post to main thread to access WebView
                                webViewViewModel.viewModelScope.launch {
                                    val fcmToken = storage.getFcmToken()
                                    if (!fcmToken.isNullOrEmpty()) {
                                        FirebaseService().sendRegistration(fcmToken)
                                    }
                                }
                            }

                            EventWebview.USER_AUTHENTICATION_PHASE_COMPLETED -> {
                                val gotoUrl = Json.decodeFromString<UrlNavigation>(dataJson).gotoUrl
                                //navigate to home only if it's not a home webview
                                if (webViewViewModel.webViewType != WebViewType.HOME) {
                                    webViewViewModel.viewModelScope.launch {
                                        val type =
                                            if (gotoUrl.startsWith(baseUrl) && !gotoUrl.contains("goto-redirect-url")) {
                                                WebViewType.HOME
                                            } else {
                                                WebViewType.SERVICE
                                            }
                                        navigate(
                                            Screen.WebView,
                                            gotoUrl,
                                            type
                                        )
                                    }
                                }
                            }

                            EventWebview.USER_LOGGED_OUT -> {
                                webViewViewModel.viewModelScope.launch {
                                    storage.clearBearer()
                                }
                            }

                            EventWebview.WEBAPP_BRIDGE_READY -> {
                                Log.d(TAG, "webapp bridge is ready")
                                webViewViewModel.webView?.post {
                                    evaluateJavascript(
                                        "window.WebAppBridge.getUrlAliases();",
                                        { result ->
                                            try {
                                                val aliasesJson =
                                                    Json.decodeFromString<String>(result)
                                                webViewViewModel.aliases =
                                                    Json.decodeFromString<Array<UrlAliases>>(
                                                        aliasesJson
                                                    )
                                            } catch (e: Exception) {
                                                Log.e(TAG, "urlAliases can't be deserialized", e)
                                            }
                                        })
                                }

                                webViewViewModel.webView?.post {
                                    evaluateJavascript(
                                        "window.WebAppBridge.getAuthenticationUrls();"
                                    ) { authenticationUrlsJson ->
                                        try {
                                            webViewViewModel.authenticationUrls =
                                                Json.decodeFromString<List<String>>(
                                                    authenticationUrlsJson
                                                )
                                        } catch (e: Exception) {
                                            Log.e(
                                                TAG,
                                                "authenticationUrlsJson can't be deserialized",
                                                e
                                            )
                                        }

                                    }
                                }
                            }

                            EventWebview.SHOW_PUSH_NOTIFICATION_CONSENT_DIALOG -> {
                                notificationViewModel.showActivateNotificationDialog = true
                            }

                            else -> {}
                        }
                    }
                }, "NativeBridge")
                loadUrl(webViewViewModel.currentUrl)
            }
        }
    }

    LaunchedEffect(Unit) {
        notificationViewModel.executeJavaScript.collect { script ->
            webViewViewModel.webView?.evaluateJavascript(script, null)
            Log.d("WebView", "Executed JavaScript: $script")
        }
    }

    //must be call after executeJavaScript function
    LaunchedEffect(Unit) {
        notificationViewModel.updatePushNotificationStatusInWebApp(activity)
    }

    //check notification permission when activity status is onResume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationViewModel.updatePushNotificationStatusInWebApp(activity)
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        webViewViewModel.refreshView.collect {
            //webViewViewModel.webView?.reload() doesn't work, the history is lost
            webViewViewModel.webView?.evaluateJavascript(
                "window.location.reload();",
                null
            )
        }
    }

    /** Handle back button for WebView navigation
    We can't just check webView.canGoBack() here as it would only be done during recomposition,
    which doesn't seem to happen when navigating in the webview.
    We thus need to check it in AMIWebViewClient.doUpdateVisitedHistory using a callback to update
    the `canGoBack` state here.
     **/
    BackHandler(enabled = webViewViewModel.canGoBack) {
        webViewViewModel.webView?.goBack()
    }

    /** UI **/

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    var showPermissionAlert by remember { mutableStateOf(false) }


    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            if (notificationViewModel.showNotificationPermissionGrantedBanner) {
                InformationBanner(
                    informationType = InformationType.Validation,
                    title = stringResource(R.string.notification_permission_granted),
                    icon = R.drawable.ic_information_validation,
                    onClose = { notificationViewModel.dismissNotificationPermissionGrantedBanner() }
                )
            }

            if (webViewViewModel.showSSLErrorBanner) {
                InformationBanner(
                    informationType = InformationType.Error,
                    title = stringResource(R.string.ssl_error_title),
                    icon = R.drawable.ic_information_error,
                    content = stringResource(R.string.ssl_error_description),
                    onClose = { webViewViewModel.dismissSSLErrorBanner() }
                )
            }


            // Progress bar just above the Webview
            LinearProgressIndicator(
                modifier = Modifier
                    .alpha(if (isLoading) 1f else 0f)
                    .fillMaxWidth()
            )

            if (webViewViewModel.webView != null) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = {
                        swipeRefreshRef.value = SwipeRefreshLayout(context)
                        webViewViewModel.webView!!
                        (webViewViewModel.webView!!.parent as? ViewGroup)?.removeView(
                            webViewViewModel.webView!!
                        )

                        swipeRefreshRef.value?.addView(webViewViewModel.webView)
                        swipeRefreshRef.value?.setOnRefreshListener {
                            webViewViewModel.requestRefresh()
                        }

                        swipeRefreshRef.value!!
                    },
                    update = {
                        swipeRefreshRef.value?.isRefreshing = webViewViewModel.isRefreshing

                        // allow passkey if it is available
                        // TODO: Why not use the closure parameter `webView`? Would avoid to test its real value.
                        webViewViewModel.webView?.let {
                            run {
                                webViewViewModel.configurePasskeys(it)
                            }
                        }
                    }
                )
            }
        }

        //bottom sheet for import files
        if (showBottomSheet) {
            ImportFileBottomSheet(
                sheetState,
                onDismissRequest = {
                    showBottomSheet = false
                    activity.cancelFileChooser()
                },
                onFileSelected = {
                    showBottomSheet = false
                    val intent = activity.fileChooserParams?.createIntent()
                        ?: Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            type = "*/*"
                            addCategory(Intent.CATEGORY_OPENABLE)
                            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                        }

                    activity.filePickerLauncher.launch(intent)
                },
                onCameraSelected = {
                    PermissionManager(activity).requestCameraPermission { granted ->
                        if (granted) {
                            showBottomSheet = false
                            activity.cameraImageUri = FileUtils(activity).createCameraImageUri()
                            activity.cameraLauncher.launch(activity.cameraImageUri!!)
                        } else {
                            //if permission is denied, the bottomsheet remains visible and an alertDialog is displayed
                            activity.cancelFileChooser()
                            if (!ActivityCompat.shouldShowRequestPermissionRationale(
                                    activity,
                                    Manifest.permission.CAMERA
                                )
                            ) {
                                showPermissionAlert = true
                            }
                        }
                    }
                })
        }

        if (showPermissionAlert) {
            AlertDialog(
                onDismissRequest = { showPermissionAlert = false },
                confirmButton = {
                    PrimaryButton(
                        text = stringResource(R.string.allow_camera),
                        onClick = {
                            showPermissionAlert = false
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        })
                },
                dismissButton = {
                    SecondaryButton(
                        text = stringResource(R.string.common_cancel),
                        onClick = { showPermissionAlert = false })
                },
                text = {
                    Text(stringResource(R.string.allow_camera_modal))
                })
        }
    }
}

@Preview
@Composable
fun PreviewAMIWebViewLight() {
    AMITheme {
        AMIWebView(
            webViewViewModel = viewModel(),
            notificationViewModel = viewModel(),
            navigate = { _, _, _ -> })
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewAMIWebViewDark() {
    AMITheme {
        AMIWebView(
            webViewViewModel = viewModel(),
            notificationViewModel = viewModel(),
            navigate = { _, _, _ -> })
    }
}
