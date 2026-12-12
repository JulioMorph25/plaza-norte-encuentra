package pe.edu.upc.plazanorte.presentation.event

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

/** Un consumidor en la navegación; conserva eventos durante cambios de pantalla. */
class BusEventosInterfaz {
    private val canal = Channel<EventoInterfaz>(Channel.BUFFERED)
    val events = canal.receiveAsFlow()
    suspend fun enviar(evento: EventoInterfaz) = canal.send(evento)
}
