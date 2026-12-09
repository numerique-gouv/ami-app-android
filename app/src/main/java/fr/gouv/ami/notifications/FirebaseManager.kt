package fr.gouv.ami.notifications

import android.content.Context
import android.os.Build
import android.util.Log
import android.webkit.CookieManager
import fr.gouv.ami.BuildConfig
import fr.gouv.ami.api.apiService
import fr.gouv.ami.api.baseUrl
import fr.gouv.ami.data.models.Subscription
import fr.gouv.ami.data.models.SubscriptionRequest
import fr.gouv.ami.utils.DeviceIdUtils
import fr.gouv.ami.utils.storage.LowStorageManager

class FirebaseManager(
    private val context: Context
) {
    val TAG = this::class.java.simpleName

    suspend fun sendRegistration(fcmToken: String) {
        val cookieManager = CookieManager.getInstance()
        val cookies = cookieManager.getCookie(baseUrl)
        if (!cookies.isNullOrEmpty()) {
            val values = cookies.split(";")
            var bearer: String? = null
            for (cookie in values) {
                if (cookie.contains("token")) {
                    bearer = cookie.split("\"")[1]
                    Log.d(TAG, "bearer: $bearer")
                    LowStorageManager(context).saveBearer(bearer)
                    break
                }
            }
            if (bearer != null) {
                val deviceId = DeviceIdUtils(context).getOrCreateDeviceId()
                val subscription = Subscription(
                    fcmToken = fcmToken,
                    deviceId = deviceId,
                    platform = "android",
                    appVersion = BuildConfig.VERSION_NAME,
                    model = getDeviceModel()
                )

                apiService.registrations(bearer, SubscriptionRequest(subscription))

            }
        }
    }

    /**
     * Returns the device model for display/debugging purposes.
     * Example: "Samsung SM-G991B"
     */
    fun getDeviceModel(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL}"
    }
}