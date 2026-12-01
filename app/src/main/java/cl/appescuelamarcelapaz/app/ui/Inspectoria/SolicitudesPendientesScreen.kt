package cl.appescuelamarcelapaz.app.ui.Inspectoria

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.appescuelamarcelapaz.app.domain.model.EstadoReserva
import cl.appescuelamarcelapaz.app.domain.model.Reserva
import cl.appescuelamarcelapaz.app.ui.components.ConfirmDialog

fun getFileNameInspectoria(context: android.content.Context, uri: Uri): String? {
    var name: String? = null
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && cursor.moveToFirst()) {
            name = cursor.getString(nameIndex)
        }
    }
    return name
}

@Composable
fun SolicitudesPendientesScreen(viewModel: SolicitudesPendientesViewModel = viewModel()) {
    val solicitudes by viewModel.solicitudes.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var mostrarDialogoAprobar by remember { mutableStateOf(false) }
    var mostrarDialogoRechazar by remember { mutableStateOf(false) }
    var solicitudSeleccionada by remember { mutableStateOf<Reserva?>(null) }

    var justificacion by remember { mutableStateOf("") }
    var errorJustificacion by remember { mutableStateOf(false) }
    var archivoRechazoUri by remember { mutableStateOf<String?>(null) }
    var archivoRechazoNombre by remember { mutableStateOf<String?>(null) }

    val archivoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val nombre = getFileNameInspectoria(context, uri) ?: "archivo_seleccionado"
            archivoRechazoUri = uri.toString()
            archivoRechazoNombre = nombre
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Solicitudes de Reserva", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (solicitudes.isEmpty()) {
            Text("No hay solicitudes registradas", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(solicitudes) { solicitud ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(solicitud.espacioNombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Solicitante: ${solicitud.solicitanteId}")
                            Text("Fecha: ${solicitud.fecha} | ${solicitud.horaInicio} - ${solicitud.horaFin}")
                            Text("Actividad: ${solicitud.actividad}")
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Estado: ${solicitud.estado}",
                                color = when (solicitud.estado) {
                                    EstadoReserva.ACEPTADA -> MaterialTheme.colorScheme.primary
                                    EstadoReserva.RECHAZADA -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.secondary
                                },
                                fontWeight = FontWeight.Bold
                            )

                            if (solicitud.estado == EstadoReserva.RECHAZADA) {
                                solicitud.justificacionRechazo?.let {
                                    Text(
                                        text = "Justificación: $it",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                solicitud.archivoNombre?.let {
                                    Text("📎 Archivo: $it", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
                                }
                            }

                            if (solicitud.estado == EstadoReserva.PENDIENTE) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = {
                                        solicitudSeleccionada = solicitud
                                        mostrarDialogoAprobar = true
                                    }) {
                                        Text("Aprobar")
                                    }
                                    Button(
                                        onClick = {
                                            solicitudSeleccionada = solicitud
                                            justificacion = ""
                                            errorJustificacion = false
                                            archivoRechazoUri = null
                                            archivoRechazoNombre = null
                                            mostrarDialogoRechazar = true
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text("Rechazar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoAprobar && solicitudSeleccionada != null) {
        ConfirmDialog(
            title = "Aprobar Reserva",
            message = "¿Estás seguro que deseas aprobar la reserva de ${solicitudSeleccionada?.espacioNombre}?",
            onConfirm = {
                viewModel.actualizarEstado(solicitudSeleccionada!!.id, EstadoReserva.ACEPTADA)
                mostrarDialogoAprobar = false
            },
            onDismiss = { mostrarDialogoAprobar = false }
        )
    }

    if (mostrarDialogoRechazar && solicitudSeleccionada != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRechazar = false },
            title = { Text("Rechazar Reserva") },
            text = {
                Column {
                    Text("Ingresa la justificación del rechazo:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = justificacion,
                        onValueChange = {
                            justificacion = it
                            errorJustificacion = false
                        },
                        isError = errorJustificacion,
                        supportingText = {
                            AnimatedVisibility(
                                visible = errorJustificacion,
                                enter = fadeIn() + slideInVertically(),
                                exit = fadeOut() + slideOutVertically()
                            ) {
                                Text("La justificación es obligatoria", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { archivoLauncher.launch("*/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text(
                            if (archivoRechazoNombre == null) "Adjuntar documento (opcional)"
                            else "Cambiar documento"
                        )
                    }

                    AnimatedVisibility(
                        visible = archivoRechazoNombre != null,
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "📎 ${archivoRechazoNombre}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                archivoRechazoUri = null
                                archivoRechazoNombre = null
                            }) {
                                Text("Quitar")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (justificacion.isBlank()) {
                        errorJustificacion = true
                    } else {
                        viewModel.actualizarEstado(
                            id = solicitudSeleccionada!!.id,
                            nuevoEstado = EstadoReserva.RECHAZADA,
                            justificacion = justificacion,
                            archivoUri = archivoRechazoUri,
                            archivoNombre = archivoRechazoNombre
                        )
                        mostrarDialogoRechazar = false
                    }
                }) {
                    Text("Rechazar")
                }
            },
            dismissButton = {
                Button(onClick = { mostrarDialogoRechazar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}