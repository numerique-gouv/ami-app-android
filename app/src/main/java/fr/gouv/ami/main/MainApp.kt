package fr.gouv.ami.main

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import fr.gouv.ami.BuildConfig
import fr.gouv.ami.api.baseUrl
import fr.gouv.ami.dev.home.ReviewAppsScreen
import fr.gouv.ami.home.FranceConnectionScreen
import fr.gouv.ami.home.WebViewScreen
import fr.gouv.ami.notifications.NotificationViewModel
import fr.gouv.ami.notifications.NotificationsScreen
import fr.gouv.ami.utils.storage.LowStorageManager
import fr.gouv.ami.webview.WebViewType
import androidx.compose.runtime.collectAsState

//list of all screens
enum class Screen {
    WebView,
    ReviewApp,
    Settings,
    FranceConnection
}

@Composable
fun HomeApp(
    navController: NavHostController = rememberNavController(),
    pendingUrl: String? = null,
    appViewModel: AppViewModel
) {

    val TAG = object {}.javaClass.enclosingClass?.simpleName ?: "AMI"
    val destinationUrlKey = "destinationUrl"
    val webViewTypeKey = "webViewType"


    val notificationViewModel = viewModel<NotificationViewModel>()
    val storage = LowStorageManager(LocalContext.current)

    LaunchedEffect(Unit) {
        appViewModel.checkConnection(storage)
    }

    when (appViewModel.appState.collectAsState().value) {
        AppState.Loading -> {}

        AppState.Disconnected, AppState.Connected -> {

            if (pendingUrl != null) {
                Log.d(TAG, "App has been opened from clicking on a push notification.")
                //webViewViewModel.currentUrl = pendingUrl
            }

            val startDestinationScreen =
                if (BuildConfig.FLAVOR == "staging" && pendingUrl == null)
                    Screen.ReviewApp.name
            else
                appViewModel.getConnectionDestination()


            NavHost(
                navController = navController,
                startDestination = startDestinationScreen
            ) {
                composable(
                    route = "${Screen.WebView.name}?${webViewTypeKey}={${webViewTypeKey}}&${destinationUrlKey}={${destinationUrlKey}}",
                    arguments = listOf(
                        navArgument(webViewTypeKey) {
                            type = NavType.StringType
                            nullable = true
                        },
                        navArgument(destinationUrlKey) {
                            type = NavType.StringType
                            nullable = true
                        })

                ) { backStackEntry ->
                    val webViewType = WebViewType.valueOf(
                        Uri.decode(
                            backStackEntry.arguments?.getString(webViewTypeKey)
                                ?: WebViewType.HOME.name
                        )
                    )

                    val destinationUrl = Uri.decode(
                        backStackEntry.arguments?.getString(destinationUrlKey) ?: baseUrl
                    )


                    WebViewScreen(
                        startUrl = destinationUrl,
                        webViewType = webViewType,
                        notificationViewModel = notificationViewModel,
                        navigate = { screen, destinationUrl, destinationWebViewType ->
                            navController.navigate(
                                route = "${screen.name}?${destinationUrlKey}=${
                                    Uri.encode(
                                        destinationUrl
                                    )
                                }&${webViewTypeKey}=${destinationWebViewType}"
                            ) {
                                if (webViewType == WebViewType.CONNECTION) {
                                    //navigate from the connection webview to france connection screen
                                    if (screen == Screen.FranceConnection) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            inclusive = if (BuildConfig.FLAVOR == "staging")
                                                false //In staging, the start destination is the review app, so we don't want to remove it
                                            else
                                                true
                                        }
                                    }
                                    //navigate from the connection webview to home webview starting from the france connection screen
                                    else if (navController.previousBackStackEntry?.destination?.route == Screen.FranceConnection.name) {
                                        popUpTo(Screen.FranceConnection.name) {
                                            inclusive = true
                                        }
                                    }
                                    //navigate from connection webview during a silent reconnection
                                    else {
                                        popUpTo(navController.currentDestination!!.id) {
                                            inclusive = true
                                        }
                                    }
                                }
                            }
                        },
                        navigateToSettings = {
                            navController.navigate(Screen.Settings.name)
                        },
                        backButton = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(route = Screen.ReviewApp.name) {
                    ReviewAppsScreen(
                        onSelectedReviewApp = {
                            navController.navigate(appViewModel.getConnectionDestination())
                        }
                    )
                }
                composable(route = Screen.FranceConnection.name) {
                    FranceConnectionScreen(
                        onFcClick = {
                            val url = "${baseUrl}login-france-connect"
                            navController.navigate(
                                route = "${Screen.WebView.name}?${destinationUrlKey}=${
                                    Uri.encode(
                                        url
                                    )
                                }&${webViewTypeKey}=${WebViewType.CONNECTION.name}"
                            )
                        },
                        onHelpClick = {
                            val url = "${baseUrl}#/contact"
                            navController.navigate(
                                route = "${Screen.WebView.name}?${destinationUrlKey}=${
                                    Uri.encode(
                                        url
                                    )
                                }&${webViewTypeKey}=${WebViewType.HOME.name}"
                            )
                        })
                }
                composable(route = Screen.Settings.name) {
                    NotificationsScreen(
                        onBackButton = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}
