package cl.appescuelamarcelapaz.app.data.network

import com.google.gson.annotations.SerializedName

data class ReservaApi(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("espacioNombre") val espacioNombre: String,
    @SerializedName("solicitanteId") val solicitanteId: String,
    @SerializedName("rolSolicitante") val rolSolicitante: String,
    @SerializedName("actividad") val actividad: String,
    @SerializedName("cursoGrupo") val cursoGrupo: String,
    @SerializedName("cantidadParticipantes") val cantidadParticipantes: Int,
    @SerializedName("observaciones") val observaciones: String?,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("horaInicio") val horaInicio: String,
    @SerializedName("horaFin") val horaFin: String,
    @SerializedName("estado") val estado: String,
    @SerializedName("justificacionRechazo") val justificacionRechazo: String? = null,
    @SerializedName("archivoUri") val archivoUri: String? = null,
    @SerializedName("archivoNombre") val archivoNombre: String? = null
)

data class EstadoUpdateRequest(
    @SerializedName("estado") val estado: String,
    @SerializedName("justificacionRechazo") val justificacionRechazo: String? = null,
    @SerializedName("archivoUri") val archivoUri: String? = null,
    @SerializedName("archivoNombre") val archivoNombre: String? = null
)

// Modelo para la API Externa (Feriados)
data class FeriadoApi(
    @SerializedName("date") val date: String,
    @SerializedName("localName") val localName: String
)
