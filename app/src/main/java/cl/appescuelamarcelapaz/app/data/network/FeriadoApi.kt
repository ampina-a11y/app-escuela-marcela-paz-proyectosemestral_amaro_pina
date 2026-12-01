package cl.appescuelamarcelapaz.app.data.network

import com.google.gson.annotations.SerializedName

data class FeriadoApi(
    @SerializedName("date") val date: String,
    @SerializedName("localName") val localName: String
)