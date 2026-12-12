package pe.edu.upc.plazanorte.presentation.common

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import pe.edu.upc.plazanorte.presentation.navigation.ElementoNavegacionInferior

@Composable fun BarraInferiorApp(route: String, items: List<ElementoNavegacionInferior>, onSelect: (String) -> Unit) {
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(route == item.route, { onSelect(item.route) },
                icon = { Icon(item.icon, item.label) }, label = { Text(item.label) })
        }
    }
}
