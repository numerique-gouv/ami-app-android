package fr.gouv.ami.home.scripts

import android.content.Context
import android.util.Log
import fr.gouv.ami.BuildConfig
import fr.gouv.ami.R
import fr.gouv.ami.navigation.PromotedUrls
import fr.gouv.ami.utils.DeviceIdUtils
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class NativeInfosScripts {

    companion object {
        val TAG = this::class.java.simpleName

        suspend fun nativeInfosScript(
            context: Context
        ): String {
            val deviceId = DeviceIdUtils(context).getOrCreateDeviceId()
            Log.d(TAG, "device_id sending in nativeInfosScript is $deviceId")
            val urls = Json.Default.encodeToString(PromotedUrls.Companion.promoted)

            return """
        (function() {
            window.NativeInfos = window.NativeInfos || {};

            window.NativeInfos.getInfos = function() {
                return {
                    platform: "android",
                    app_name: "${context.getString(R.string.app_name)}",
                    version: "${BuildConfig.VERSION_NAME}",
                    build: ${BuildConfig.VERSION_CODE},
                    environment: "${BuildConfig.FLAVOR}",
                    mode: "${BuildConfig.BUILD_TYPE}",
                    device_id: "$deviceId",
                    promoted_url_aliases: ${Json.Default.encodeToString(urls)}
                };
            };
        })();
    """.trimIndent()
        }
    }
}