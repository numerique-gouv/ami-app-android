package fr.gouv.ami.home

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import fr.gouv.ami.notifications.NotificationPermissionManager
import fr.gouv.ami.notifications.NotificationViewModel

/**
 * Handles notification permission request when triggered by JavaScript event.
 *
 * This composable observes the notification permission request event from the JavaScript bridge
 * (via NativeBridge.onEvent("notification_permission_requested")). When the event is received,
 * it triggers the Android permission dialog. After the user responds, it navigates back home.
 *
 * @param notificationViewModel The WebView view model to observe events and trigger navigation
 */
@Composable
fun NotificationPermissionHandler(notificationViewModel: NotificationViewModel) {
    val context = LocalContext.current
    val notificationManager = NotificationPermissionManager()

    // Permission launcher
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        Log.d("NotificationPermission", "User responded: ${if (isGranted) "GRANTED" else "DENIED"}")

        if (isGranted) {
            notificationViewModel.showNotificationPermissionGrantedBanner()
            notificationViewModel.setLocalStorage("notifications_enabled", "true")
        } else {
            notificationViewModel.setLocalStorage("notifications_enabled", "false")
        }
    }

    // Observe event for notification permission request
    LaunchedEffect(Unit) {
        notificationViewModel.notificationPermissionRequested.collect {
            Log.d(
                "NotificationPermission",
                "JavaScript event 'notification_permission_requested' received"
            )

            val isGranted = notificationManager.isPermissionGranted(context)
            val shouldShowRationale =
                notificationManager.shouldShowRequestPermissionRationale(context)
            val hasRequestedBefore = notificationManager.hasRequestedPermissionBefore(context)
            val isPermanentlyDenied = !isGranted && !shouldShowRationale && hasRequestedBefore

            Log.d(
                "NotificationPermission",
                "Permission status - granted: $isGranted, shouldShowRationale: $shouldShowRationale, hasRequestedBefore: $hasRequestedBefore, permanentlyDenied: $isPermanentlyDenied"
            )

            if (isPermanentlyDenied) {
                // Permission was permanently denied, open settings instead
                Log.d(
                    "NotificationPermission",
                    "Permission permanently denied, we can't show the permission popup anymore, last resort is displaying the OS notification settings"
                )
                notificationManager.openAppNotificationSettings(context)
            } else {
                // Mark that we've requested permission (before showing the dialog)
                notificationManager.markPermissionRequested(context)
                // Can still request permission
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Observe event to open notification settings
    LaunchedEffect(Unit) {
        notificationViewModel.openNotificationSettings.collect {
            Log.d(
                "NotificationPermission",
                "JavaScript event 'notification_permission_removed' received"
            )
            notificationManager.openAppNotificationSettings(context)
        }
    }
}
