package fr.gouv.ami.home.scripts

class EventsScripts {
    enum class EventWebview(val value: String) {
        USER_LOGGED_IN("user_logged_in"),
        USER_LOGGED_OUT("user_logged_out"),
        NOTIFICATION_PERMISSION_REQUESTED("notification_permission_requested"),
        NOTIFICATION_PERMISSION_REMOVED("notification_permission_removed"),
        USER_AUTHENTICATION_PHASE_COMPLETED("user_authentication_phase_completed"),
        WEBAPP_BRIDGE_READY("webappBridgeReady"),
        SHOW_PUSH_NOTIFICATION_CONSENT_DIALOG("show_push_notification_consent_dialog");

        companion object {
            fun fromValue(value: String): EventWebview? =
                entries.find { it.value == value }
        }
    }
}