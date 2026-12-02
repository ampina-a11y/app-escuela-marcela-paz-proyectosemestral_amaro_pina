package cl.appescuelamarcelapaz.app.data.network

import retrofit2.Response
import retrofit2.http.*

interface ReservaApiService {
    @GET("api/reservas")
    suspend fun getReservas(): Response<List<ReservaApi>>

    @POST("api/reservas")
    suspend fun crearReserva(@Body reserva: ReservaApi): Response<ReservaApi>

    @PUT("api/reservas/{id}/estado")
    suspend fun actualizarEstado(
        @Path("id") id: Long,
        @Body request: EstadoUpdateRequest
    ): Response<ReservaApi>
}

interface FeriadoApiService {
    // API pública de Nager.Date
    @GET("api/v3/PublicHolidays/2024/CL")
    suspend fun getFeriadosChile(): Response<List<FeriadoApi>>
}