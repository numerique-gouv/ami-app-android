package fr.gouv.ami.notifications

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit

class NotificationPermissionManager {
    val TAG = this::class.java.simpleName
    val PREFS_NAME = "notification_permission_prefs"
    val KEY_PERMISSION_PERMANENTLY_DENIED = "permission_permanently_denied"

    /**
     * Opens the system settings page for app notifications.
     * This allows the user to manually manage notification permissions.
     */
    fun openAppNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Android 8.0 and above - open notification settings
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            // Below Android 8.0 - open app details settings
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        Log.d(TAG, "Opened app notification settings")
    }

    fun isPermissionGranted(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Checks if we should show a rationale for requesting the permission.
     * Returns true if the user previously denied the permission but hasn't permanently denied it yet.
     * Returns false if:
     * - Permission was never requested before (first time)
     * - Permission was permanently denied (user selected "Don't ask again" or denied twice on Android 11+)
     */
    fun shouldShowRequestPermissionRationale(context: Context): Boolean {
        val activity = context as? Activity
        return activity?.let {
            ActivityCompat.shouldShowRequestPermissionRationale(
                it,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } ?: false
    }

    /**
     * Checks if we have requested the notification permission at least once before.
     * This helps distinguish between "never asked" and "permanently denied" states.
     */
    fun hasPermanentlyDenied(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PERMISSION_PERMANENTLY_DENIED, false)
    }

    /**
     * Marks that we have denied the notification permission.
     * Should be called before launching the permission request.
     */
    fun setNotificationPermissionPermanentlyDenied(context: Context, denied: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(KEY_PERMISSION_PERMANENTLY_DENIED, denied) }
        Log.d(TAG, "notification permission permanently denied is $denied")
    }
}