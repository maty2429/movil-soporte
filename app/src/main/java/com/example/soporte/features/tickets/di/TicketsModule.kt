package com.example.soporte.features.tickets.di

import com.example.soporte.features.tickets.data.RemoteTicketsRepository
import com.example.soporte.features.tickets.data.remote.TicketsApi
import com.example.soporte.features.tickets.domain.repository.TicketsRepository
import com.example.soporte.features.tickets.domain.usecase.*
import com.example.soporte.features.tickets.presentation.detail.TicketDetailViewModel
import com.example.soporte.features.tickets.presentation.list.TicketsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val ticketsModule = module {
    single {
        TicketsApi(
            httpClient = get(),
            tokenProvider = get(),
        )
    }
    single<TicketsRepository> { RemoteTicketsRepository(get()) }
    
    factory { GetTechnicianByRutUseCase(get()) }
    factory { GetTicketsByStatusUseCase(get()) }
    factory { GetTicketDetailUseCase(get()) }
    factory { GetTicketMilestonesUseCase(get()) }
    factory { GetPauseReasonsUseCase(get()) }
    factory { GetTransferTechniciansUseCase(get()) }
    factory { MarkTicketAsSeenUseCase(get()) }
    factory { StartTicketUseCase(get()) }
    factory { CreateTicketMilestoneUseCase(get()) }
    factory { PauseTicketUseCase(get()) }
    factory { FinishPauseUseCase(get()) }
    factory { FinishTicketUseCase(get()) }
    factory { TransferTicketUseCase(get()) }
    factory { RespondTransferUseCase(get()) }
    
    viewModel {
        TicketsViewModel(
            repository = get(),
            getTechnicianByRut = get(),
            getTicketsByStatus = get(),
            markTicketAsSeen = get(),
            sessionManager = get()
        )
    }
    
    viewModel { 
        TicketDetailViewModel(
            getTicketDetail = get(),
            getTicketMilestones = get(),
            getTransferTechnicians = get(),
            getPauseReasons = get(),
            startTicket = get(),
            createTicketMilestone = get(),
            transferTicket = get(),
            respondTransfer = get(),
            pauseTicket = get(),
            finishPause = get(),
            finishTicket = get(),
            repository = get(),
            sessionManager = get()
        ) 
    }
}
