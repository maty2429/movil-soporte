package com.example.soporte.features.transfers.data

import com.example.soporte.core.network.safeApiCall
import com.example.soporte.features.transfers.data.mapper.toDomain
import com.example.soporte.features.transfers.data.remote.TransfersApi
import com.example.soporte.features.transfers.domain.model.TransferSummary
import com.example.soporte.features.transfers.domain.repository.TransfersRepository

class RemoteTransfersRepository(
    private val api: TransfersApi,
) : TransfersRepository {

    override suspend fun getReceivedTransfers(technicianId: Int): Result<List<TransferSummary>> =
        safeApiCall {
            api.getReceivedTransfers(technicianId).map { it.toDomain() }
        }

    override suspend fun getSentTransfers(technicianId: Int): Result<List<TransferSummary>> =
        safeApiCall {
            api.getSentTransfers(technicianId).map { it.toDomain() }
        }
}
