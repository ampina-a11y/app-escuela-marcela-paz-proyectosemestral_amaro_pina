package cl.appescuelamarcelapaz.app.ui.login

import cl.appescuelamarcelapaz.app.data.repository.AuthRepository
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel
    private lateinit var authRepository: AuthRepository

    @Before
    fun setUp() {
        authRepository = mockk(relaxed = true)
        viewModel = LoginViewModel(authRepository)
    }

    @Test
    fun `login falla con correo vacio`() {
        viewModel.login()
        assertEquals("El correo es obligatorio", viewModel.uiState.value.emailError)
    }

    @Test
    fun `login falla con correo invalido`() {
        viewModel.onEmailChange("correo-falso")
        viewModel.login()
        assertEquals("Formato de correo inválido", viewModel.uiState.value.emailError)
    }

    @Test
    fun `login falla con password corta`() {
        viewModel.onEmailChange("admin@escuela.cl")
        viewModel.onPasswordChange("123")
        viewModel.login()
        assertEquals("La contraseña debe tener al menos 6 caracteres", viewModel.uiState.value.passwordError)
    }

    @Test
    fun `login falla si no se selecciona rol`() {
        viewModel.onEmailChange("admin@escuela.cl")
        viewModel.onPasswordChange("123456")
        viewModel.login()
        assertEquals("Debes seleccionar un rol", viewModel.uiState.value.rolError)
    }
}