package cl.appescuelamarcelapaz.app.ui.Reserva

import android.app.DatePickerDialog
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import cl.appescuelamarcelapaz.app.data.local.NotificationHelper
import java.util.Calendar

// Helper para obtener el nombre del archivo desde la Uri
fun getFileName(context: android.content.Context, uri: Uri): String? {
    var name: String? = null
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && cursor.moveToFirst()) {
            name = cursor.getString(nameIndex)
        }
    }
    return name
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaReservaScreen(
    onReservaCreada: () -> Unit,
    viewModel: NuevaReservaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val notificationHelper = remember { NotificationHelper(context) }

    var mostrarDatePicker by remember { mutableStateOf(false) }
    val calendario = Calendar.getInstance()

    // Launcher para seleccionar archivo (SAF)
    val archivoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val nombre = getFileName(context, uri) ?: "archivo_seleccionado"
            viewModel.onArchivoSeleccionado(uri.toString(), nombre)
        }
    }

    if (mostrarDatePicker) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val mesFormateado = String.format("%02d", month + 1)
                val diaFormateado = String.format("%02d", dayOfMonth)
                viewModel.onFechaChange("$year-$mesFormateado-$diaFormateado")
                mostrarDatePicker = false
            },
            calendario.get(Calendar.YEAR),
            calendario.get(Calendar.MONTH),
            calendario.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis() - 1000
        }.show()
    }

    LaunchedEffect(uiState.reservaExitosa) {
        if (uiState.reservaExitosa) {
            notificationHelper.crearCanalNotificacion()
            notificationHelper.mostrarNotificacion(
                titulo = "Solicitud Enviada",
                mensaje = "Tu reserva ha sido registrada. Esperando aprobación de Inspectoría."
            )
            onReservaCreada()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Nueva Solicitud de Reserva",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = uiState.actividad,
            onValueChange = viewModel::onActividadChange,
            label = { Text("Actividad a realizar") },
            isError = uiState.actividadError != null,
            supportingText = {
                AnimatedVisibility(
                    visible = uiState.actividadError != null,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    Text(uiState.actividadError ?: "", color = MaterialTheme.colorScheme.error)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.cursoGrupo,
            onValueChange = viewModel::onCursoChange,
            label = { Text("Curso o grupo") },
            isError = uiState.cursoError != null,
            supportingText = {
                AnimatedVisibility(
                    visible = uiState.cursoError != null,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    Text(uiState.cursoError ?: "", color = MaterialTheme.colorScheme.error)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.cantidadParticipantes,
            onValueChange = viewModel::onCantidadChange,
            label = { Text("Cantidad de asistentes") },
            leadingIcon = { Icon(Icons.Default.People, contentDescription = null) },
            isError = uiState.cantidadError != null,
            supportingText = {
                AnimatedVisibility(
                    visible = uiState.cantidadError != null,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    Text(uiState.cantidadError ?: "", color = MaterialTheme.colorScheme.error)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        // CAMPO DE FECHA CORREGIDO (con Box clickeable y TextField deshabilitado)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    mostrarDatePicker = true
                }
        ) {
            OutlinedTextField(
                value = uiState.fecha,
                onValueChange = { },
                readOnly = true,
                enabled = false,
                label = { Text("Fecha (Seleccionar)") },
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                isError = uiState.fechaError != null,
                supportingText = {
                    if (uiState.fechaError != null) {
                        Text(
                            text = uiState.fechaError ?: "",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    errorBorderColor = MaterialTheme.colorScheme.error,
                    errorLabelColor = MaterialTheme.colorScheme.error,
                    errorLeadingIconColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = uiState.horaInicio,
                onValueChange = viewModel::onHoraInicioChange,
                label = { Text("Inicio (HH:mm)") },
                leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                isError = uiState.horaError != null,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = uiState.horaFin,
                onValueChange = viewModel::onHoraFinChange,
                label = { Text("Fin (HH:mm)") },
                isError = uiState.horaError != null,
                modifier = Modifier.weight(1f)
            )
        }

        uiState.horaError?.let {
            AnimatedVisibility(
                visible = uiState.horaError != null,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
            }
        }

        // SELECTOR DE ARCHIVO
        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = { archivoLauncher.launch("*/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.AttachFile, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(
                if (uiState.archivoNombre == null) "Adjuntar documento (opcional)"
                else "Cambiar documento"
            )
        }

        AnimatedVisibility(
            visible = uiState.archivoNombre != null,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "📎 ${uiState.archivoNombre}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { viewModel.onArchivoSeleccionado(null, null) }
                ) {
                    Text("Quitar")
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = viewModel::guardarReserva,
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Text("Enviar Solicitud")
            }
        }
    }
}