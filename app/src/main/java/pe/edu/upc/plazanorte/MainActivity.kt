package pe.edu.upc.plazanorte

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.upc.plazanorte.presentation.navigation.NavegacionApp
import pe.edu.upc.plazanorte.presentation.screens.sesion.SesionViewModel
import pe.edu.upc.plazanorte.ui.theme.PlazaTheme

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(base: android.content.Context) {
        val locale = java.util.Locale.forLanguageTag("es-PE")
        java.util.Locale.setDefault(locale)
        val configuration = android.content.res.Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLocales(android.os.LocaleList(locale))
        super.attachBaseContext(base.createConfigurationContext(configuration))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); enableEdgeToEdge()
        val resetToken = if (intent?.data?.scheme == "plazanorte" && intent.data?.host == "reset") intent.data?.getQueryParameter("token") else null
        val reportId = intent.getStringExtra("reportId")
        setContent {
            PlazaTheme {
                val vm: SesionViewModel = viewModel(factory = (application as PlazaApplication).container.viewModelFactory)
                NavegacionApp(vm, (application as PlazaApplication).container.viewModelFactory, resetToken, reportId)
            }
        }
    }
}
