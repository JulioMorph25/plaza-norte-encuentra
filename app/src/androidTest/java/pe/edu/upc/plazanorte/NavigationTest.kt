package pe.edu.upc.plazanorte

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Before fun grantNotifications() {
        val automation = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().uiAutomation
        automation.executeShellCommand("pm grant ${compose.activity.packageName} android.permission.POST_NOTIFICATIONS").use {
            android.os.ParcelFileDescriptor.AutoCloseInputStream(it).readBytes()
        }
    }
    private fun click(text: String) {
        val button = hasText(text) and hasClickAction() and isEnabled()
        compose.waitUntil(15000) { runCatching { compose.onAllNodes(button).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) }
        compose.onNode(button).performScrollTo().performClick()
    }
    private fun waitText(text: String) {
        try { compose.waitUntil(15000) { runCatching { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) } }
        catch (e: Throwable) { android.util.Log.e("PlazaTest", "Esperando: $text\n" + compose.onRoot(useUnmergedTree = true).printToString()); throw e }
    }
    private fun fill(label: String, value: String) {
        compose.onNode(hasText(label) and hasSetTextAction()).performScrollTo().performTextReplacement(value)
    }

    @Test fun registroRecuperacionYEdicionDeReporte() {
        val numero = (System.currentTimeMillis() % 90000000 + 10000000).toString()
        val correo = "prueba$numero@demo.pe"
        click("¿Aún no tienes cuenta? Crear cuenta")
        fill("Nombres y apellidos", "Prueba Alumno")
        fill("DNI", numero)
        fill("Correo electrónico", correo)
        fill("Contraseña", "Prueba123")
        fill("Número de celular", "987654321")
        click("Crear cuenta")
        waitText("Iniciar sesión")
        click("¿Olvidaste tu contraseña?")
        fill("Correo electrónico", correo)
        click("Enviar enlace")
        click("Abrir enlace de prueba")
        fill("Nueva contraseña", "Nueva1234")
        fill("Repetir contraseña", "Nueva1234")
        click("Guardar contraseña")
        waitText("Iniciar sesión")
        fill("Correo electrónico", correo)
        fill("Contraseña", "Nueva1234")
        click("Iniciar sesión")
        waitText("Tus reportes (0)")
        click("Reportar objeto perdido")
        fill("Nombre del objeto *", "Llaves de prueba")
        compose.onNodeWithText("Categoría *").performScrollTo().performClick()
        compose.onNodeWithText("Llaves").performClick()
        click("Fecha aproximada de pérdida *")
        androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(android.R.id.button1))
            .perform(androidx.test.espresso.action.ViewActions.click())
        fill("Lugar aproximado de la pérdida *", "Patio de comidas")
        fill("Descripción detallada *", "Llaves plateadas con un llavero de color rojo")
        click("Registrar reporte")
        waitText("Detalles del objeto")
        click("Editar reporte")
        compose.onNode(hasText("Nombre del objeto *") and hasSetTextAction()).assertTextContains("Llaves de prueba")
        fill("Nombre del objeto *", "Llaves actualizadas")
        click("Guardar cambios")
        waitText("Llaves actualizadas")
        compose.onNodeWithContentDescription("Mi cuenta").performClick()
        click("Cerrar sesión")
        waitText("Iniciar sesión")
        fill("Correo electrónico", correo)
        fill("Contraseña", "Nueva1234")
        click("Iniciar sesión")
        waitText("Tus reportes (1)")
        compose.onNodeWithText("Llaves actualizadas").performScrollTo().assertIsDisplayed()
    }
    @Test fun visitorAndStaffJourneys() {
        click("Iniciar sesión")
        waitText("Ingresa correo y contraseña válidos.")
        click("¿Olvidaste tu contraseña?")
        waitText("Enviar enlace")
        compose.onNodeWithText("Ingresa correo y contraseña válidos.").assertDoesNotExist()
        click("Volver al inicio de sesión")
        click("Completar acceso de visitante"); click("Iniciar sesión")
        waitText("Tus reportes (4)")
        click("Consultar coincidencias")
        waitText("Posibles coincidencias")
        compose.onAllNodesWithText("Ver detalle de coincidencia")[0].performScrollTo().performClick()
        waitText("Cómo recuperar tu objeto")
        compose.onNodeWithText("Cómo recuperar tu objeto").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Mi cuenta").performClick()
        click("Cerrar sesión"); waitText("Iniciar sesión")
        click("Completar acceso del personal"); click("Iniciar sesión")
        waitText("Resumen de atención")
        click("Gestionar reportes")
        waitText("Buscar por nombre o código")
        compose.onNodeWithText("Buscar por nombre o código").performTextInput("PN-84288")
        compose.onNodeWithText("Billetera de cuero marrón").performScrollTo().performClick()
        waitText("Actualizar estado")
        click("En proceso"); click("Guardar estado")
        compose.onNodeWithText("Confirmar").performClick()
        waitText("Estado actualizado.")
        compose.onNodeWithContentDescription("Mi cuenta").performClick()
        click("Cerrar sesión"); waitText("Iniciar sesión")
        click("Completar acceso de visitante"); click("Iniciar sesión")
        waitText("Tus reportes (4)")
        compose.onNodeWithText("Mis reportes").performClick()
        compose.onNodeWithText("Billetera de cuero marrón").performScrollTo().performClick()
        compose.onNodeWithText("Este reporte está en proceso.", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Editar reporte").assertDoesNotExist()
    }
}
