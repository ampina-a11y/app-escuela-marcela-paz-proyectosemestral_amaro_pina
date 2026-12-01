package cl.appescuelamarcelapaz.app.ui.Inspectoria

import androidx.lifecycle.ViewModel
import cl.appescuelamarcelapaz.app.data.repository.ReservaRepository
import cl.appescuelamarcelapaz.app.domain.model.EstadoReserva
import cl.appescuelamarcelapaz.app.domain.model.Reserva
import kotlinx.coroutines.flow.StateFlow

class SolicitudesPendientesViewModel : ViewModel() {
    // Lee directamente del repositorio compartido
    val solicitudes: StateFlow<List<Reserva>> = ReservaRepository.reservas

    fun actualizarEstado(
        id: Int,
        nuevoEstado: EstadoReserva,
        justificacion: String? = null,
        archivoUri: String? = null,
        archivoNombre: String? = null
    ) {
        ReservaRepository.actualizarEstado(
            id = id,
            nuevoEstado = nuevoEstado,
            justificacionRechazo = justificacion,
            archivoUri = archivoUri,
            archivoNombre = archivoNombre
        )
    }
}