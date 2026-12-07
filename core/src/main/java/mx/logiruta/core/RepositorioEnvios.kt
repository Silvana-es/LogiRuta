package mx.logiruta.core

/**
 * Repositorio en memoria con datos de ejemplo (demo academica).
 * En produccion se reemplazaria por una API REST protegida con TLS;
 * la interfaz publica (buscar / rutaDelDia) no cambiaria.
 */
object RepositorioEnvios {

    private val datos = listOf(
        Envio(
            codigo = "LR-1001",
            destinatario = "Ana Torres",
            direccion = "Av. Morelos 120, Cuernavaca, Mor.",
            estado = EstadoEnvio.EN_RUTA,
            historial = listOf(
                EventoEnvio("07/12/2026 08:10", "Paquete registrado por el comercio"),
                EventoEnvio("07/12/2026 09:30", "Recolectado en centro de distribución"),
                EventoEnvio("07/12/2026 11:05", "En ruta con el repartidor")
            )
        ),
        Envio(
            codigo = "LR-1002",
            destinatario = "Luis Hernández",
            direccion = "Calle Reforma 45, Jiutepec, Mor.",
            estado = EstadoEnvio.RECOLECTADO,
            historial = listOf(
                EventoEnvio("07/12/2026 08:40", "Paquete registrado por el comercio"),
                EventoEnvio("07/12/2026 10:15", "Recolectado en centro de distribución")
            )
        ),
        Envio(
            codigo = "LR-1003",
            destinatario = "Marta Rojas",
            direccion = "Blvd. Cuauhnahuac 800, Cuernavaca, Mor.",
            estado = EstadoEnvio.ENTREGADO,
            historial = listOf(
                EventoEnvio("06/12/2026 15:00", "Paquete registrado por el comercio"),
                EventoEnvio("06/12/2026 17:20", "En ruta con el repartidor"),
                EventoEnvio("06/12/2026 18:45", "Entregado al destinatario")
            )
        ),
        Envio(
            codigo = "LR-1004",
            destinatario = "Pablo Vega",
            direccion = "Priv. Las Palmas 9, Temixco, Mor.",
            estado = EstadoEnvio.REGISTRADO,
            historial = listOf(EventoEnvio("07/12/2026 12:00", "Paquete registrado por el comercio"))
        )
    )

    /** Busca un envio por codigo (sin distinguir mayusculas ni espacios laterales). */
    fun buscar(codigo: String): Envio? =
        datos.firstOrNull { it.codigo.equals(codigo.trim(), ignoreCase = true) }

    fun todos(): List<Envio> = datos

    /** Paradas pendientes para el repartidor. */
    fun rutaDelDia(): List<Envio> = datos.filter { it.estado != EstadoEnvio.ENTREGADO }
}
