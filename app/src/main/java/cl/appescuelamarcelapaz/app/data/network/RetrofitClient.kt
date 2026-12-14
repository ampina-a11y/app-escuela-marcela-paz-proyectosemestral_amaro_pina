package cl.appescuelamarcelapaz.app.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 10.0.2.2 es el localhost de tu PC visto desde el emulador
    private const val BASE_URL = "https://escuela-marcela-paz-backend.onrender.com"
    private const val EXTERNAL_URL = "https://date.nager.at/"

    val reservaApi: ReservaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ReservaApiService::class.java)
    }

    val feriadoApi: FeriadoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(EXTERNAL_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadoApiService::class.java)
    }
}