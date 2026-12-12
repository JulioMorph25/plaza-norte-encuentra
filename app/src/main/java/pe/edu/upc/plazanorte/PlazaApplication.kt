package pe.edu.upc.plazanorte

import android.app.Application
import pe.edu.upc.plazanorte.di.AppContainer

class PlazaApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
    override fun onCreate() { super.onCreate(); PushClient.initialize(this) }
}
