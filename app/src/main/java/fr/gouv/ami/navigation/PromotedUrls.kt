package fr.gouv.ami.navigation

enum class PromotedUrls(val alias: String) {
    PREFERENCES_NOTIFICATIONS_ACTIVATION("preferences:notifications:activation");

    companion object {
        fun from(value: String): PromotedUrls? =
            entries.firstOrNull { it.alias == value }

        val promoted = arrayOf(
            PREFERENCES_NOTIFICATIONS_ACTIVATION.alias
        )
    }
}