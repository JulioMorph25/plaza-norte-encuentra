package pe.edu.upc.plazanorte.presentation.screens.inicio

import androidx.compose.runtime.Composable
import pe.edu.upc.plazanorte.domain.model.Rol

@Composable
fun InicioScreen(state: InicioUiState, navigate: (String) -> Unit) {
    if (state.user?.role == Rol.STAFF) InicioPersonal(state, navigate)
    else InicioVisitante(state, navigate)
}
