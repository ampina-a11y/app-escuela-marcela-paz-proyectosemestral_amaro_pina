package cl.appescuelamarcelapaz.app.ui.MisReservas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.appescuelamarcelapaz.app.domain.model.EstadoReserva

@Composable
fun MisReservasScreen(viewModel: MisReservasViewModel = viewModel()) {
    val reservas by viewModel.reservas.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Mis Reservas", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        if (reservas.isEmpty()) {
            Text("No tienes reservas aún", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(reservas) { reserva ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(reserva.espacioNombre, style = MaterialTheme.typography.titleMedium)
                            Text("Actividad: ${reserva.actividad}")
                            Text("Fecha: ${reserva.fecha} | ${reserva.horaInicio} - ${reserva.horaFin}")
                            Text(
                                text = "Estado: ${reserva.estado}",
                                color = when (reserva.estado) {
                                    EstadoReserva.ACEPTADA -> MaterialTheme.colorScheme.primary
                                    EstadoReserva.RECHAZADA -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.secondary
                                }
                            )
                            reserva.archivoNombre?.let {
                                Text("📎 Archivo: $it", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}