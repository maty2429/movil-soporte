package com.example.soporte.core.notifications

import com.example.soporte.core.session.SessionManager
import com.example.soporte.features.tickets.TicketFixtures
import com.example.soporte.features.tickets.domain.model.Technician
import com.example.soporte.features.transfers.domain.model.TransferSummary
import com.example.soporte.features.transfers.domain.model.TransferSummaryType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationNavigationCoordinatorTest {
    @Test
    fun `mantiene navegacion pendiente hasta desbloquear sesion`() = runTest {
        val sessionManager = SessionManager(currentTimeMillis = { 1_000L }).apply {
            setTechnician(navigationTechnician())
            lockSession()
        }
        var ticketLookups = 0
        val coordinator = NotificationNavigationCoordinator(
            sessionManager = sessionManager,
            resolver = NotificationDestinationResolver(
                getTicketByNumber = {
                    ticketLookups++
                    Result.success(TicketFixtures.ticket(id = 23, number = it))
                },
                getReceivedTransfers = { Result.success(emptyList()) },
            ),
            scope = backgroundScope,
        )

        coordinator.start()
        runCurrent()
        coordinator.submit(NotificationPayload(type = "NUEVO_TICKET", ticketNumber = "ABC-26"))
        runCurrent()

        assertNull(coordinator.destination.value)
        assertEquals(0, ticketLookups)

        sessionManager.unlockSession()
        runCurrent()

        assertEquals(NotificationDestination(ticketId = 23), coordinator.destination.value)
        assertEquals(1, ticketLookups)
    }

    @Test
    fun `descarta notificacion si no hay usuario recordado`() = runTest {
        var ticketLookups = 0
        val coordinator = NotificationNavigationCoordinator(
            sessionManager = SessionManager(currentTimeMillis = { 1_000L }),
            resolver = NotificationDestinationResolver(
                getTicketByNumber = {
                    ticketLookups++
                    Result.success(TicketFixtures.ticket(id = 23, number = it))
                },
                getReceivedTransfers = { Result.success(emptyList()) },
            ),
            scope = backgroundScope,
        )

        coordinator.start()
        coordinator.submit(NotificationPayload(type = "NUEVO_TICKET", ticketNumber = "ABC-26"))
        runCurrent()

        assertNull(coordinator.destination.value)
        assertEquals(0, ticketLookups)
    }

    @Test
    fun `traspaso solicitado abre detalle con acciones de respuesta`() = runTest {
        val resolver = NotificationDestinationResolver(
            getTicketByNumber = { Result.failure(AssertionError("No debe consultar detalle")) },
            getReceivedTransfers = {
                Result.success(
                    listOf(
                        TransferSummary(
                            id = 44,
                            ticketId = 23,
                            ticketNumber = "ABC-26",
                            reason = "Especialidad",
                            requestedAt = null,
                            originTechnicianName = "Origen",
                            destinationTechnicianName = "Destino",
                            statusCode = "SOL",
                            statusDescription = "Solicitado",
                            type = TransferSummaryType.Received,
                        ),
                    ),
                )
            },
        )

        val destination = resolver.resolve(
            NotificationPayload(type = "TRASPASO_SOLICITADO", ticketNumber = "ABC-26"),
            technicianId = 2,
        )

        assertEquals(
            NotificationDestination(ticketId = 23, transferId = 44, isReceivedTransfer = true),
            destination,
        )
    }
}

private fun navigationTechnician() = Technician(
    id = 2,
    rut = "1",
    dv = "9",
    fullName = "Tecnico Test",
    typeDescription = "Tecnico de campo",
    supportDepartmentDescription = "Informatica",
)
