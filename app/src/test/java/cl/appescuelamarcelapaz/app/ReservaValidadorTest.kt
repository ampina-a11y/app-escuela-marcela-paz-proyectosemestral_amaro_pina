package cl.appescuelamarcelapaz.app.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ReservaValidatorTest {

    @Test
    fun `validarAnticipacion retorna error si es el mismo dia`() {
        val hoy = LocalDate.of(2024, 6, 10) // Lunes
        val resultado = ReservaValidator.validarAnticipacion(hoy, hoy)
        assertEquals("La reserva debe hacerse con al menos 1 día hábil de anticipación", resultado)
    }

    @Test
    fun `validarAnticipacion retorna null si es al dia siguiente habil`() {
        val hoy = LocalDate.of(2024, 6, 10) // Lunes
        val manana = LocalDate.of(2024, 6, 11) // Martes
        val resultado = ReservaValidator.validarAnticipacion(manana, hoy)
        assertNull(resultado)
    }

    @Test
    fun `validarAnticipacion retorna error si se pide para el fin de semana`() {
        val viernes = LocalDate.of(2024, 6, 14)
        val sabado = LocalDate.of(2024, 6, 15)
        val resultado = ReservaValidator.validarAnticipacion(sabado, viernes)
        assertEquals("La reserva debe hacerse con al menos 1 día hábil de anticipación", resultado)
    }

    @Test
    fun `validarDuplicado retorna error si hay choque de horas`() {
        val existentes = listOf(Pair("10:00", "12:00"))
        val resultado = ReservaValidator.validarDuplicado("11:00", "13:00", existentes)
        assertEquals("El horario seleccionado se cruza con otra reserva existente", resultado)
    }

    @Test
    fun `validarDuplicado retorna null si no hay choque`() {
        val existentes = listOf(Pair("10:00", "12:00"))
        val resultado = ReservaValidator.validarDuplicado("12:00", "14:00", existentes)
        assertNull(resultado)
    }

    @Test
    fun `validarDuplicado retorna error si el formato de hora es invalido`() {
        val resultado = ReservaValidator.validarDuplicado("ABC", "12:00", emptyList())
        assertEquals("Formato de hora inválido", resultado)
    }
}