package cl.appescuelamarcelapaz.app.ui.MisReservas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.appescuelamarcelapaz.app.data.network.ReservaApi
import cl.appescuelamarcelapaz.app.data.repository.ReservaRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MisReservasViewModel : ViewModel() {
    private val repository = ReservaRepository()

    val reservas: StateFlow<List<ReservaApi>> = repository.reservas

    init {
        viewModelScope.launch { repository.cargarReservas() }
    }
}