package cl.appescuelamarcelapaz.app.data.repository

import cl.appescuelamarcelapaz.app.data.network.FeriadoApi
import cl.appescuelamarcelapaz.app.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FeriadoRepository {

    suspend fun getFeriados(): List<FeriadoApi> {
        return withContext(Dispatchers.IO) {
            try {
                // Llamamos a la API externa usando Retrofit
                val response = RetrofitClient.feriadoApi.getFeriadosChile()

                // Si la respuesta es exitosa, devolvemos la lista, si no, una lista vacía
                if (response.isSuccessful) {
                    response.body() ?: emptyList()
                } else {
                    emptyList()
                }
            } catch (e: Exception) {
                // Si hay un error de red (ej. sin internet), imprimimos el error y devolvemos lista vacía
                e.printStackTrace()
                emptyList()
            }
        }
    }
}
