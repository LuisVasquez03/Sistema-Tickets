package Util;

import Estructura.Cola_Prioridad;
import Estructura.Pila_historial;
import Servicio.Ticket_Servicio;

import java.util.HashMap;
import java.util.Map;

/**
 * Mantiene las estructuras y datos compartidos mientras
 * el programa se encuentra abierto.
 */
public final class ContextoAplicacion_ArchivoTemporal {

    private static final Ticket_Servicio TICKET_SERVICIO
            = new Ticket_Servicio();

    private static final Cola_Prioridad COLA_ATENCION
            = new Cola_Prioridad();

    private static final Pila_historial PILA_HISTORIAL
            = new Pila_historial();

    /*
     * Conserva las prioridades mientras el aplicativo
     * permanece abierto, aunque se cierre Cola_Atencion.
     */
    private static final Map<String, String> PRIORIDADES_TICKETS
            = new HashMap<>();

    private ContextoAplicacion_ArchivoTemporal() {
        // Impide crear instancias de esta clase.
    }

    public static Ticket_Servicio getTicketServicio() {
        return TICKET_SERVICIO;
    }

    public static Cola_Prioridad getColaAtencion() {
        return COLA_ATENCION;
    }

    public static Pila_historial getPilaHistorial() {
        return PILA_HISTORIAL;
    }

    public static Map<String, String> getPrioridadesTickets() {
        return PRIORIDADES_TICKETS;
    }
}