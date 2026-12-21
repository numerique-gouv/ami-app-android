package fr.gouv.ami.data.models

import com.google.gson.annotations.SerializedName

data class TrustedUrlOutput(
    @SerializedName("trusted_urls")
    val trustedUrls: List<String>
)
