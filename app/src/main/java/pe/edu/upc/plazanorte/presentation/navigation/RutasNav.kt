package pe.edu.upc.plazanorte.presentation.navigation

/** Routes retain their previous values so existing deep links and flows remain compatible. */
object RutasNav {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val RECOVER = "recover"
    const val RESET = "reset/{token}"
    const val HOME = "home"
    const val REPORTS = "reports"
    const val REPORT = "report/{id}"
    const val NEW_LOST = "lost/new"
    const val EDIT_LOST = "lost/edit/{id}"
    const val NEW_FOUND = "found/new"
    const val FOUND_LIST = "found/list"
    const val MATCHES = "matches/{id}"
    const val MATCH = "match/{reportId}/{foundId}"
    const val NOTICES = "notices"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "profile/edit"
    const val CHANGE_PASSWORD = "profile/password"

    fun reset(token: String) = "reset/$token"
    fun report(id: String) = "report/$id"
    fun editLost(id: String) = "lost/edit/$id"
    fun matches(id: String) = "matches/$id"
    fun match(reportId: String, foundId: String) = "match/$reportId/$foundId"
}
