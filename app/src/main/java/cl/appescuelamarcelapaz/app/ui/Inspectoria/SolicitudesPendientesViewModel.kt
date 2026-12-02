package cl.appescuelamarcelapaz.app.ui.inspectoria

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.appescuelamarcelapaz.app.data.network.EstadoUpdateRequest
import cl.appescuelamarcelapaz.app.data.network.ReservaApi
import cl.appescuelamarcelapaz.app.data.repository.ReservaRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SolicitudesPendientesViewModel : ViewModel() {
    private val repository = ReservaRepository()

    val solicitudes: StateFlow<List<ReservaApi>> = repository.reservas

    init {
        viewModelScope.launch { repository.cargarReservas() }
    }

    fun actualizarEstado(
        id: Long,
        nuevoEstado: String,
        justificacion: String? = null,
        archivoUri: String? = null,
        archivoNombre: String? = null
    ) {
        viewModelScope.launch {
            val request = EstadoUpdateRequest(
                estado = nuevoEstado,
                justificacionRechazo = justificacion,
                archivoUri = archivoUri,
                archivoNombre = archivoNombre
            )
            repository.actualizarEstado(id, request)
        }
    }
}