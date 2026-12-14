package cl.appescuelamarcelapaz.app.ui.inspectoria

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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import cl.appescuelamarcelapaz.app.data.network.ReservaApi
import cl.appescuelamarcelapaz.app.ui.Components.ConfirmDialog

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
    var solicitudSeleccionada by remember { mutableStateOf<ReservaApi?>(null) }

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
        Text(
            text = "Solicitudes de Reserva",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (solicitudes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.List,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primaryContainer
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No hay solicitudes registradas",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(solicitudes) { solicitud ->
                    SolicitudCard(
                        solicitud = solicitud,
                        onAprobar = {
                            solicitudSeleccionada = solicitud
                            mostrarDialogoAprobar = true
                        },
                        onRechazar = {
                            solicitudSeleccionada = solicitud
                            justificacion = ""
                            errorJustificacion = false
                            archivoRechazoUri = null
                            archivoRechazoNombre = null
                            mostrarDialogoRechazar = true
                        }
                    )
                }
            }
        }
    }

    if (mostrarDialogoAprobar && solicitudSeleccionada != null) {
        ConfirmDialog(
            title = "Aprobar Reserva",
            message = "¿Estás seguro que deseas aprobar la reserva de ${solicitudSeleccionada?.espacioNombre}?",
            onConfirm = {
                viewModel.actualizarEstado(solicitudSeleccionada!!.id!!, "ACEPTADA")
                mostrarDialogoAprobar = false
            },
            onDismiss = { mostrarDialogoAprobar = false }
        )
    }

    if (mostrarDialogoRechazar && solicitudSeleccionada != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRechazar = false },
            title = { Text("Rechazar Reserva", fontWeight = FontWeight.Bold) },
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
                        shape = RoundedCornerShape(12.dp),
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
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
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
                Button(
                    onClick = {
                        if (justificacion.isBlank()) {
                            errorJustificacion = true
                        } else {
                            viewModel.actualizarEstado(
                                id = solicitudSeleccionada!!.id!!,
                                nuevoEstado = "RECHAZADA",
                                justificacion = justificacion,
                                archivoUri = archivoRechazoUri,
                                archivoNombre = archivoRechazoNombre
                            )
                            mostrarDialogoRechazar = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Rechazar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRechazar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SolicitudCard(
    solicitud: ReservaApi,
    onAprobar: () -> Unit,
    onRechazar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = solicitud.espacioNombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                EstadoChipInspectoria(estado = solicitud.estado)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Solicitante: ${solicitud.solicitanteId}", style = MaterialTheme.typography.bodyMedium)
            Text("Fecha: ${solicitud.fecha} | ${solicitud.horaInicio} - ${solicitud.horaFin}", style = MaterialTheme.typography.bodyMedium)
            Text("Actividad: ${solicitud.actividad}", style = MaterialTheme.typography.bodyMedium)
            Text("Curso: ${solicitud.cursoGrupo} | Participantes: ${solicitud.cantidadParticipantes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (solicitud.estado == "RECHAZADA") {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        solicitud.justificacionRechazo?.let {
                            Text(
                                text = "Justificación: $it",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        solicitud.archivoNombre?.let {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.AttachFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            if (solicitud.estado == "PENDIENTE") {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAprobar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Aprobar", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onRechazar,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Rechazar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EstadoChipInspectoria(estado: String) {
    val (color, textColor) = when (estado) {
        "ACEPTADA" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "RECHAZADA" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        color = color,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = estado,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}