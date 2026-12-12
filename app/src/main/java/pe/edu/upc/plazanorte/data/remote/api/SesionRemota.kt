package pe.edu.upc.plazanorte.data.remote.api

/** Credencial en memoria; nunca se envÃ­a al cliente de subida de fotografÃ­as. */
class SesionRemota {
    @Volatile var token: String? = null
}
