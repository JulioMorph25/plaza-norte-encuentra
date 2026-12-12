package pe.edu.upc.plazanorte.di

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import pe.edu.upc.plazanorte.data.remote.api.ApiPlaza
import pe.edu.upc.plazanorte.data.remote.api.SesionRemota
import java.util.concurrent.TimeUnit

/** Proveedores manuales, equivalentes al NetworkModule del ejemplo de clase. */
class ModuloRed(baseUrl: String, sesion: SesionRemota) {
    val clienteFotos: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS).build()
    private val clienteApi = clienteFotos.newBuilder().addInterceptor { chain ->
        val request = chain.request().newBuilder()
        sesion.token?.let { request.header("Authorization", "Bearer $it") }
        chain.proceed(request.build())
    }.build()
    val api: ApiPlaza = Retrofit.Builder().baseUrl(baseUrl).client(clienteApi)
        .addConverterFactory(GsonConverterFactory.create()).build().create(ApiPlaza::class.java)
}
