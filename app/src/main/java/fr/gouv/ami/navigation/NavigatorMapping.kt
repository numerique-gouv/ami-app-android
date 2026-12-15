package fr.gouv.ami.navigation

import fr.gouv.ami.main.Screen

object NavigatorMapping {

    private val routes = mapOf(
        PromotedUrls.PREFERENCES_NOTIFICATIONS_ACTIVATION
                to Screen.Settings
    )

    fun resolve(alias: PromotedUrls): Screen =
        routes[alias]!!
}