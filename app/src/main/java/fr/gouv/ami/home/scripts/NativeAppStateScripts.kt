package fr.gouv.ami.home.scripts

class NativeAppStateScripts {

    companion object {
        val TAG = this::class.java.simpleName

        fun nativeAppStateScript(
            pushNotificationEnabled: Boolean
        ): String {

            return """
        (function() {
            window.NativeAppState = window.NativeAppState || {};

            let pushNotificationEnabled = \(pushNotificationEnabled);

            window.NativeAppState.isPushNotificationEnabled = function() {
                return pushNotificationEnabled;
            };
            window.NativeAppState.setPushNotificationEnabled = function(v) {
                pushNotificationEnabled = Boolean(v);
            };
        })();
        console.log('NativeAppState initialized');
        """.trimIndent()
        }
    }
}