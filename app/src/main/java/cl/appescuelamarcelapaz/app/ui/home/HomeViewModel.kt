package cl.appescuelamarcelapaz.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.appescuelamarcelapaz.app.data.network.FeriadoApi
import cl.appescuelamarcelapaz.app.data.repository.AuthRepository
import cl.appescuelamarcelapaz.app.data.repository.FeriadoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class HomeViewModel(
    private val authRepository: AuthRepository,
    private val feriadoRepository: FeriadoRepository = FeriadoRepository()
) : ViewModel() {

    private val _mensajeFeriado = MutableStateFlow<String?>(null)
    val mensajeFeriado: StateFlow<String?> = _mensajeFeriado.asStateFlow()

    init {
        cargarFeriadoDeHoy()
    }

    private fun cargarFeriadoDeHoy() {
        viewModelScope.launch {
            val feriados: List<FeriadoApi> = feriadoRepository.getFeriados()
            val hoy = LocalDate.now().toString() // YYYY-MM-DD

            // Buscamos si la fecha de hoy coincide con algún feriado
            val feriadoHoy = feriados.find { feriado -> feriado.date == hoy }

            _mensajeFeriado.value = if (feriadoHoy != null) {
                "🎉 Hoy es feriado: ${feriadoHoy.localName}"
            } else {
                "📅 Hoy es un día laboral normal"
            }
        }
    }

    fun cerrarSesion(onLogoutSuccess: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLogoutSuccess()
        }
    }
}