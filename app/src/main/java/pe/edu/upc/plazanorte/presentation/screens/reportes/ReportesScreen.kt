package pe.edu.upc.plazanorte.presentation.screens.reportes

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import pe.edu.upc.plazanorte.domain.model.Rol

@Composable
fun ReportesScreen(state: ReportesUiState, navigate: (String) -> Unit, showSearch: Boolean = false) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    val staff = state.user?.role == Rol.STAFF
    val all = state.snapshot.reports
    val reports = all.filter { report ->
        (filter == null || report.status.name == filter) &&
            (query.isBlank() || !showSearch && !staff || report.id.contains(query, true) ||
                report.item.name.contains(query, true))
    }
    if (staff) GestionReportesPersonal(all, reports,
        state.snapshot.matches.map { it.reportId }.toSet(), filter, { filter = it },
        query, { query = it }, showSearch, navigate)
    else MisReportesVisitante(all, reports, filter, { filter = it }, query, { query = it },
        showSearch, navigate)
}
