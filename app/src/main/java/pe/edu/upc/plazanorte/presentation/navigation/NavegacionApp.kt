package pe.edu.upc.plazanorte.presentation.navigation

import pe.edu.upc.plazanorte.presentation.event.EventoInterfaz
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import kotlinx.coroutines.*
import pe.edu.upc.plazanorte.BuildConfig
import pe.edu.upc.plazanorte.MainActivity
import pe.edu.upc.plazanorte.R
import pe.edu.upc.plazanorte.PushClient
import pe.edu.upc.plazanorte.domain.model.*

import pe.edu.upc.plazanorte.presentation.common.*
import pe.edu.upc.plazanorte.presentation.screens.sesion.SesionViewModel
import pe.edu.upc.plazanorte.presentation.screens.sesion.SesionUiState
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.edu.upc.plazanorte.presentation.screens.login.*
import pe.edu.upc.plazanorte.presentation.screens.registro.*
import pe.edu.upc.plazanorte.presentation.screens.recuperacion.*
import pe.edu.upc.plazanorte.presentation.screens.inicio.*
import pe.edu.upc.plazanorte.presentation.screens.reportes.*
import pe.edu.upc.plazanorte.presentation.screens.coincidencias.*
import pe.edu.upc.plazanorte.presentation.screens.notificaciones.*
import pe.edu.upc.plazanorte.presentation.screens.formulario.*
import pe.edu.upc.plazanorte.presentation.screens.perfil.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun NavegacionApp(vm: SesionViewModel, factory: ViewModelProvider.Factory, resetToken: String?, requestedReport: String?) {
    val state by vm.state.collectAsStateWithLifecycle(SesionUiState()); val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState(); val route = entry?.destination?.route ?: RutasNav.LOGIN
    val snackbar = remember { SnackbarHostState() }; val scope = rememberCoroutineScope()
    var mostrarConfirmacion by remember { mutableStateOf(false) }
    var mostrarReporteRegistrado by remember { mutableStateOf(false) }
    var mostrarCuentaCreada by remember { mutableStateOf(false) }
    var mostrarReporteActualizado by remember { mutableStateOf(false) }
    var mostrarPerfilActualizado by remember { mutableStateOf(false) }
    var mostrarHallazgoRegistrado by remember { mutableStateOf(false) }
    var estadoReporteActualizado by remember { mutableStateOf<String?>(null) }
    var mostrarBusquedaReportes by rememberSaveable { mutableStateOf(false) }
    var pendingReport by rememberSaveable { mutableStateOf(requestedReport) }
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    fun navigate(target: String) { snackbar.currentSnackbarData?.dismiss(); vm.dismissError(); nav.navigate(target) { launchSingleTop = true } }
    LaunchedEffect(vm) {
        vm.events.collect { event -> when (event) {
            is EventoInterfaz.Mensaje -> scope.launch { snackbar.showSnackbar(event.text) }
            EventoInterfaz.ContrasenaRestablecida -> mostrarConfirmacion = true
            EventoInterfaz.ReporteRegistrado -> mostrarReporteRegistrado = true
            EventoInterfaz.CuentaCreada -> mostrarCuentaCreada = true
            EventoInterfaz.ReporteActualizado -> mostrarReporteActualizado = true
            EventoInterfaz.PerfilActualizado -> mostrarPerfilActualizado = true
            EventoInterfaz.HallazgoRegistrado -> mostrarHallazgoRegistrado = true
            is EventoInterfaz.EstadoReporteActualizado -> estadoReporteActualizado = event.estado
            is EventoInterfaz.Navegar -> {
                val target = if (event.route == RutasNav.HOME && pendingReport != null) RutasNav.report(pendingReport.orEmpty()) else event.route
                if (event.route == RutasNav.HOME) pendingReport = null
                withContext(Dispatchers.Main.immediate) {
                    val currentRoute = nav.currentBackStackEntry?.destination?.route.orEmpty()
                    if (currentRoute == RutasNav.EDIT_PROFILE && target == RutasNav.PROFILE) {
                        nav.popBackStack()
                    } else if (currentRoute.startsWith("report/") && target == RutasNav.REPORTS &&
                        nav.popBackStack(RutasNav.REPORTS, false)) {
                        Unit
                    } else nav.navigate(target) {
                        if (event.clear) popUpTo(nav.graph.id) { inclusive = true }
                        else if (currentRoute.startsWith("lost/") || currentRoute.startsWith("report/") && target == RutasNav.REPORTS ||
                            currentRoute == RutasNav.NEW_FOUND) popUpTo(currentRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        } }
    }
    if (mostrarConfirmacion) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacion = false },
            title = { Text("Contraseña restablecida") },
            text = { Text("Tu contraseña se restableció correctamente. Ya puedes iniciar sesión.") },
            confirmButton = { TextButton({ mostrarConfirmacion = false }) { Text("Entendido") } }
        )
    }
    if (mostrarReporteRegistrado) {
        AlertDialog(onDismissRequest = { mostrarReporteRegistrado = false },
            title = { Text("Reporte registrado") },
            text = { Text("Se registró correctamente tu reporte de extravío.") },
            confirmButton = { TextButton({ mostrarReporteRegistrado = false }) { Text("Entendido") } })
    }
    if (mostrarCuentaCreada) {
        AlertDialog(onDismissRequest = { mostrarCuentaCreada = false },
            title = { Text("Cuenta creada") },
            text = { Text("Tu cuenta se creó correctamente. Ya puedes iniciar sesión.") },
            confirmButton = { TextButton({ mostrarCuentaCreada = false }) { Text("Entendido") } })
    }
    if (mostrarReporteActualizado) {
        AlertDialog(onDismissRequest = { mostrarReporteActualizado = false },
            title = { Text("Reporte actualizado") },
            text = { Text("Los cambios del reporte se guardaron correctamente.") },
            confirmButton = { TextButton({ mostrarReporteActualizado = false }) { Text("Entendido") } })
    }
    if (mostrarPerfilActualizado) {
        AlertDialog(onDismissRequest = { mostrarPerfilActualizado = false },
            title = { Text("Cuenta actualizada") },
            text = { Text("Tu nombre y teléfono se actualizaron correctamente.") },
            confirmButton = { TextButton({ mostrarPerfilActualizado = false }) { Text("Entendido") } })
    }
    if (mostrarHallazgoRegistrado) {
        AlertDialog(onDismissRequest = { mostrarHallazgoRegistrado = false },
            title = { Text("Hallazgo registrado") },
            text = { Text("El objeto encontrado se registró correctamente. Ya puedes consultarlo en Hallazgos registrados.") },
            confirmButton = { TextButton({ mostrarHallazgoRegistrado = false }) { Text("Entendido") } })
    }
    estadoReporteActualizado?.let { nuevoEstado ->
        AlertDialog(onDismissRequest = { estadoReporteActualizado = null },
            title = { Text("Estado actualizado") },
            text = { Text("El estado del reporte se actualizó correctamente a $nuevoEstado.") },
            confirmButton = { TextButton({ estadoReporteActualizado = null }) { Text("Entendido") } })
    }
    val auth = route in listOf(RutasNav.LOGIN, RutasNav.REGISTER, RutasNav.RECOVER) || route.startsWith("reset/")
    LaunchedEffect(state.user, route, state.busy) {
        if (state.user == null && !auth && !state.busy) withContext(Dispatchers.Main.immediate) {
            val current = nav.currentBackStackEntry?.destination?.route.orEmpty()
            if (current !in listOf(RutasNav.LOGIN, RutasNav.REGISTER, RutasNav.RECOVER) && !current.startsWith("reset/")) {
                nav.navigate(RutasNav.LOGIN) { popUpTo(nav.graph.id) { inclusive = true }; launchSingleTop = true }
            }
        }
    }
    LaunchedEffect(state.user?.id) {
        if (state.user != null && !BuildConfig.LOCAL_MODE) PushClient.token(vm::registerDevice)
        if (state.user?.role == Rol.VISITOR && Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    LaunchedEffect(state.user?.id, route) {
        if (state.user != null && (route == RutasNav.REPORTS || route == RutasNav.FOUND_LIST || route == RutasNav.NOTICES || route.startsWith("report/") || route.startsWith("matches/"))) vm.refresh()
    }
    // Local notification demonstration. Remote delivery/device registration is an AWS deployment concern.
    LaunchedEffect(state.user?.id, state.snapshot.notices) {
        if (BuildConfig.LOCAL_MODE && state.user?.role == Rol.VISITOR) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel("matches", "Posibles coincidencias", NotificationManager.IMPORTANCE_DEFAULT))
            val prefs = context.getSharedPreferences("delivered-notices", 0)
            if (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                state.snapshot.notices.filter { notice -> notice.read == false && !prefs.getBoolean(notice.id, false) }.forEach { notice ->
                    val intent = Intent(context, MainActivity::class.java).putExtra("reportId", notice.reportId)
                    val pending = PendingIntent.getActivity(context, notice.id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                    val logo = BitmapFactory.decodeResource(context.resources, R.drawable.icono_plaza_norte_encuentra, BitmapFactory.Options().apply { inSampleSize = 8 })
                    val notification = NotificationCompat.Builder(context, "matches").setSmallIcon(R.drawable.ic_logo).setLargeIcon(logo).setContentTitle("Posible coincidencia · ${notice.reportId}").setContentText("Revisa el objeto encontrado y sus características.").setContentIntent(pending).setAutoCancel(true).build()
                    runCatching { NotificationManagerCompat.from(context).notify(notice.id.hashCode(), notification) }.onSuccess { prefs.edit().putBoolean(notice.id, true).apply() }
                }
            }
        }
    }
    val staff = state.user?.role == Rol.STAFF
    val title = when {
        route == RutasNav.LOGIN -> "Plaza Norte Encuentra"
        route == RutasNav.REGISTER -> "Crear cuenta"
        route == RutasNav.RECOVER -> "Recuperar contraseña"
        route.startsWith("reset") -> "Restablecer contraseña"
        route == RutasNav.HOME -> if (staff) "Inicio del personal" else "Inicio"
        route == RutasNav.REPORTS -> if (staff) "Gestión de reportes" else "Mis reportes"
        route == RutasNav.NOTICES -> "Notificaciones"
        route.startsWith("matches") -> "Posibles coincidencias"
        route.startsWith("match/") -> "Detalle de coincidencia"
        route.startsWith("report/") -> if (staff) "Actualizar reporte" else "Detalle de mi reporte"
        route == RutasNav.NEW_FOUND -> "Registrar hallazgo"
        route == RutasNav.FOUND_LIST -> "Hallazgos registrados"
        route == RutasNav.PROFILE -> "Mi Perfil"
        route == RutasNav.EDIT_PROFILE -> "Editar cuenta"
        route == RutasNav.CHANGE_PASSWORD -> "Cambiar contraseña"
        route.startsWith("lost/edit") -> "Editar reporte"
        else -> "Reportar extravío"
    }
    EstructuraApp(
        title = title,
        showTopBar = route != RutasNav.LOGIN,
        showBack = route !in listOf(RutasNav.LOGIN, RutasNav.HOME, RutasNav.REPORTS, RutasNav.NOTICES),
        authenticated = state.user != null,
        busy = state.busy,
        error = state.error,
        snackbar = snackbar,
        onBack = { if (!nav.popBackStack()) navigate(if (state.user == null) RutasNav.LOGIN else RutasNav.HOME) },
        onRefresh = vm::refresh,
        onProfile = { navigate(RutasNav.PROFILE) },
        onSearch = {
            if (route == RutasNav.REPORTS) mostrarBusquedaReportes = !mostrarBusquedaReportes
            else { mostrarBusquedaReportes = true; navigate(RutasNav.REPORTS) }
        },
        onDismissError = vm::dismissError,
        bottomBar = {
            if (!auth && state.user != null && route in listOf(RutasNav.HOME, RutasNav.REPORTS, RutasNav.NOTICES, RutasNav.NEW_FOUND)) {
                BarraInferiorApp(route, ElementoNavegacionInferior.forRole(staff)) { target ->
                    vm.dismissError()
                    nav.navigate(target) {
                        popUpTo(RutasNav.HOME)
                        launchSingleTop = true
                    }
                }
            }
        }
    ) {
        NavHost(nav, startDestination = if (resetToken != null) RutasNav.reset(resetToken) else RutasNav.LOGIN, modifier = Modifier.fillMaxSize()) {
            composable(RutasNav.LOGIN) {
                val pantalla: InicioSesionViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                InicioSesionScreen(estado, pantalla, ::navigate) }
            composable(RutasNav.REGISTER) {
                val pantalla: RegistroVisitanteViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { RegistroVisitanteScreen(estado, pantalla, ::navigate) } }
            composable(RutasNav.RECOVER) {
                val pantalla: RecuperacionContrasenaViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                RecuperacionContrasenaScreen(estado, pantalla, ::navigate) }
            composable(RutasNav.RESET) {
                val pantalla: RestablecerContrasenaViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                RestablecerContrasenaScreen(it.arguments?.getString("token").orEmpty(), estado, pantalla, ::navigate) }
            composable(RutasNav.HOME) { if (state.user != null) {
                val pantalla: InicioViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { InicioScreen(estado, ::navigate) } } }
            composable(RutasNav.REPORTS) { if (state.user != null) {
                val pantalla: ReportesViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { ReportesScreen(estado, ::navigate, mostrarBusquedaReportes) } } }
            composable(RutasNav.REPORT) { if (state.user != null) {
                val pantalla: DetalleReporteViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { DetalleReporteScreen(it.arguments?.getString("id").orEmpty(), estado, pantalla, ::navigate) } } }
            composable(RutasNav.NEW_LOST) { if (state.user?.role == Rol.VISITOR) {
                val pantalla: FormularioObjetoViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { FormularioObjetoScreen(false, null, estado, pantalla) { nav.popBackStack() } } } }
            composable(RutasNav.EDIT_LOST) { if (state.user?.role == Rol.VISITOR) {
                val pantalla: FormularioObjetoViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { FormularioObjetoScreen(false, it.arguments?.getString("id"), estado, pantalla) { nav.popBackStack() } } } }
            composable(RutasNav.NEW_FOUND) { if (staff) {
                val pantalla: FormularioObjetoViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { FormularioObjetoScreen(true, null, estado, pantalla,
                    onReports = { navigate(RutasNav.REPORTS) }) { nav.popBackStack() } } } }
            composable(RutasNav.FOUND_LIST) { if (staff) {
                val pantalla: InicioViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { HallazgosRegistradosScreen(estado, ::navigate) } } }
            composable(RutasNav.MATCHES) { if (state.user != null) {
                val pantalla: CoincidenciasViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { CoincidenciasScreen(it.arguments?.getString("id").orEmpty(), estado, ::navigate) } } }
            composable(RutasNav.MATCH) { if (state.user != null) {
                val pantalla: DetalleCoincidenciaViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { DetalleCoincidenciaScreen(it.arguments?.getString("reportId").orEmpty(), it.arguments?.getString("foundId").orEmpty(), estado, ::navigate) } } }
            composable(RutasNav.NOTICES) { if (state.user?.role == Rol.VISITOR) {
                val pantalla: NotificacionesViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { NotificacionesScreen(estado, pantalla, ::navigate) } } }
            composable(RutasNav.PROFILE) {
                val pantalla: PerfilViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { PerfilScreen(estado, pantalla, ::navigate) } }
            composable(RutasNav.EDIT_PROFILE) { if (state.user != null) {
                val pantalla: PerfilViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { EditarCuentaScreen(estado, pantalla, ::navigate) { nav.popBackStack() } } } }
            composable(RutasNav.CHANGE_PASSWORD) { if (state.user != null) {
                val pantalla: CambioContrasenaViewModel = viewModel(factory = factory)
                val estado by pantalla.state.collectAsStateWithLifecycle()
                ContenidoPantalla(pantalla) { CambiarContrasenaCuentaScreen(state.user!!.email, estado, pantalla) { nav.popBackStack() } } } }
        }
    }
}
