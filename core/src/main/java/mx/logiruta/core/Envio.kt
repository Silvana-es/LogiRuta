package mx.logiruta.core

/** Estados por los que pasa un paquete de ultima milla. */
enum class EstadoEnvio(val etiqueta: String) {
    REGISTRADO("Registrado"),
    RECOLECTADO("Recolectado"),
    EN_RUTA("En ruta"),
    ENTREGADO("Entregado")
}

data class EventoEnvio(val fecha: String, val descripcion: String)

data class Envio(
    val codigo: String,
    val destinatario: String,
    val direccion: String,
    val estado: EstadoEnvio,
    val historial: List<EventoEnvio>
)
