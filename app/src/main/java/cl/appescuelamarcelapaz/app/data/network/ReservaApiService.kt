package cl.appescuelamarcelapaz.app.data.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ReservaApiService {

    @GET("api/v3/PublicHolidays/2024/CL") // API de Nager.Date
    suspend fun getFeriadosChile(): Response<List<FeriadoApi>>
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