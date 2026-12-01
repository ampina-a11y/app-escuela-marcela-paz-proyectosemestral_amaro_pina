package cl.appescuelamarcelapaz.app.ui.MisReservas

import androidx.lifecycle.ViewModel
import cl.appescuelamarcelapaz.app.data.repository.ReservaRepository
import cl.appescuelamarcelapaz.app.domain.model.Reserva
import kotlinx.coroutines.flow.StateFlow

class MisReservasViewModel : ViewModel() {
    // Lee directamente del repositorio compartido
    val reservas: StateFlow<List<Reserva>> = ReservaRepository.reservas
}