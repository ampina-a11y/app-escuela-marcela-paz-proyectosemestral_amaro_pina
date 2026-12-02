package cl.appescuelamarcelapaz.app.ui.Reserva

import cl.appescuelamarcelapaz.app.data.repository.ReservaRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NuevaReservaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: NuevaReservaViewModel
    private lateinit var repository: ReservaRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        // Simulamos el repositorio (aunque el ViewModel lo instancia por dentro, probaremos su lógica de validación)
        viewModel = NuevaReservaViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `guardarReserva falla si los campos estan vacios`() {
        viewModel.guardarReserva()

        val state = viewModel.uiState.value
        assertEquals("La actividad es obligatoria", state.actividadError)
        assertEquals("El curso o grupo es obligatorio", state.cursoError)
        assertNotNull(state.cantidadError)
        assertNotNull(state.fechaError)
        assertNotNull(state.horaError)
    }

    @Test
    fun `guardarReserva falla si la hora de fin es menor a la de inicio`() {
        viewModel.onActividadChange("Prueba")
        viewModel.onCursoChange("1A")
        viewModel.onCantidadChange("20")
        viewModel.onFechaChange("2026-12-31") // Fecha futura
        viewModel.onHoraInicioChange("12:00")
        viewModel.onHoraFinChange("10:00") // Fin menor a inicio

        viewModel.guardarReserva()

        val state = viewModel.uiState.value
        assertEquals("La hora de fin debe ser mayor a la de inicio", state.horaError)
    }
}