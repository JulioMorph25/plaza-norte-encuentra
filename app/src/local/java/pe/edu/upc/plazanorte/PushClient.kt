package pe.edu.upc.plazanorte

import android.content.Context

object PushClient {
    fun initialize(context: Context) = Unit
    fun token(callback: (String) -> Unit) = Unit
}
