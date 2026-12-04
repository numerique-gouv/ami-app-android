package fr.gouv.ami.home.scripts

import android.content.Context
import fr.gouv.ami.notifications.NotificationPermissionManager

class NativeAppStateScripts {

    companion object {
        private val TAG = this::class.java.simpleName
        private val eventName = "ami:reload-push-notification-state"

        fun nativeAppStateScript(
            context: Context
        ): String {
            val pushNotificationEnabled =
                NotificationPermissionManager().isPermissionGranted(context)

            return """
        (function() {
            window.NativeAppState = window.NativeAppState || {};

            let pushNotificationEnabled = $pushNotificationEnabled;

            window.NativeAppState.isPushNotificationEnabled = function() {
                return pushNotificationEnabled;
            };
            window.NativeAppState.setPushNotificationEnabled = function(v) {
                pushNotificationEnabled = Boolean(v);
                window.dispatchEvent(new Event('$eventName'));
            };
        })();
        console.log('NativeAppState initialized');
        """.trimIndent()
        }
    }
}