package cl.appescuelamarcelapaz.app.data.repository

import cl.appescuelamarcelapaz.app.data.network.EstadoUpdateRequest
import cl.appescuelamarcelapaz.app.data.network.ReservaApi
import cl.appescuelamarcelapaz.app.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class ReservaRepository {

    private val api = RetrofitClient.apiService

    private val _reservas = MutableStateFlow<List<ReservaApi>>(emptyList())
    val reservas: StateFlow<List<ReservaApi>> = _reservas.asStateFlow()

    // 1. Obtener todas las reservas del servidor
    suspend fun cargarReservas() {
        withContext(Dispatchers.IO) {
            try {
                val response = api.getReservas()
                if (response.isSuccessful) {
                    _reservas.value = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // 2. Crear una nueva reserva en el servidor
    suspend fun crearReserva(reserva: ReservaApi): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.crearReserva(reserva)
                if (response.isSuccessful) {
                    cargarReservas() // Recargar la lista después de crear
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    // 3. Actualizar estado (Inspectoría)
    suspend fun actualizarEstado(id: Long, request: EstadoUpdateRequest): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.actualizarEstado(id, request)
                if (response.isSuccessful) {
                    cargarReservas() // Recargar la lista
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
}