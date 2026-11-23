package fr.gouv.ami.data.repository

import fr.gouv.ami.api.apiService
import fr.gouv.ami.data.models.TrustedUrlOutput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Response

fun getTrustedUrls() : Flow<Response<TrustedUrlOutput>> {
    return flow {
        val response = apiService.getTrustedUrls()
        emit(response)
    }
}