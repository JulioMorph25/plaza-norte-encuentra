package pe.edu.upc.plazanorte.data.remote.dto

import pe.edu.upc.plazanorte.domain.model.*

data class SolicitudRestablecimiento(val correo: String, val codigo: String, val contrasena: String)
