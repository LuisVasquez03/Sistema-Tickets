package Servicio;

import Modelo.Servicio;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Reporte_Servicio {

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_MES = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final BigDecimal CIEN = new BigDecimal("100");

    private static final String[] ESTADOS = {"REGISTRADO", "EN_PROCESO", "TERMINADO", "COBRADO", "CANCELADO"};

    private static final String JOIN_MONTOS = " LEFT JOIN (SELECT ID_ORDEN, COUNT(*) AS CANT_SERVICIOS," + " SUM(PRECIO_APLICADO + RECARGO) AS SUMA_DETALLE FROM DETALLE_ORDEN GROUP BY ID_ORDEN) D"
    + " ON D.ID_ORDEN = O.ID_ORDEN" + " LEFT JOIN PAGO P ON P.ID_ORDEN = O.ID_ORDEN";

    private static final String MONTO_TICKET = "COALESCE(P.MONTO, NULLIF(O.TOTAL, 0), D.SUMA_DETALLE, 0)";

    
    private static final String FECHA_COBRO = "COALESCE(P.FECHA_PAGO, O.FECHA_SALIDA, O.FECHA_TERMINO, O.FECHA_INGRESO)";

    private static final String CLIENTE_NOMBRE = "CONCAT(C.PRIMER_NOMBRE, ' ', C.PRIMER_APELLIDO)";
    private static final String TRABAJADOR_NOMBRE = "CONCAT(T.PRIMER_NOMBRE, ' ', T.PRIMER_APELLIDO)";

    public enum TipoReporte {
        tickets_registrados("Tickets registrados", true),
        ingresos_dia("Ingresos por dia", true),
        ingresos_metodo("Ingresos por dia y metodo de pago", true),
        servicios_vendidos("Servicios mas vendidos", true),
        atenciones_trabajador("Atenciones por trabajador", true),
        retrasos("Retrasos del servicio", true),
        descuentos_recargos("Descuentos y recargos aplicados", true),
        por_cobrar("Tickets por cobrar", false),
        autos_en_local("Autos en el local", false),
        catalogo("Catalogo de servicios", false);

        private final String titulo;
        private final boolean usaFechas;

      TipoReporte(String titulo, boolean usaFechas) {
            this.titulo = titulo;
            this.usaFechas = usaFechas;
        }

        public String getTitulo() {
            return titulo;
        }

        public boolean usaFechas() {
            return usaFechas;
        }

        @Override
        public String toString() {
            return titulo;
        }
    }

    public static class Resultado {
        private final String titulo;
        private final String[] columnas;
        private final List<Object[]> filas;
        private final Map<String, String> metricas;

        Resultado(String titulo, String[] columnas, List<Object[]> filas, Map<String, String> metricas) {
            this.titulo = titulo;
            this.columnas = columnas;
            this.filas = filas;
            this.metricas = metricas;
        }

        public String getTitulo() {
            return titulo;
        }

        public String[] getColumnas() {
            return columnas;
        }

        public List<Object[]> getFilas() {
            return filas;
        }

        public Map<String, String> getMetricas() {
            return metricas;
        }
    }

    private final Connection conn;

    public Reporte_Servicio(Connection conn) {
        if (conn == null) {
            throw new IllegalArgumentException("Necesita conectar a la BD");
        }
        this.conn = conn;
    }

    public Resultado generar(TipoReporte tipo, LocalDate desde, LocalDate hasta) throws SQLException {
        if (tipo == null) { throw new IllegalArgumentException("Seleccione un tipo");
        }
        if (tipo.usaFechas() && desde != null && hasta != null && desde.isAfter(hasta)) { throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final");
        }
        switch (tipo) {
            case tickets_registrados:return ticketsRegistrados(desde, hasta);
            case ingresos_dia:return ingresosPorDia(desde, hasta);
            case ingresos_metodo:return ingresosPorMetodo(desde, hasta);
            case servicios_vendidos:return serviciosMasVendidos(desde, hasta);
            case atenciones_trabajador:return atencionesPorTrabajador(desde, hasta);
            case retrasos:return retrasos(desde, hasta);
            case descuentos_recargos:return descuentosYRecargos(desde, hasta);
            case por_cobrar:return ticketsPorCobrar();
            case autos_en_local:return autosEnLocal();
            case catalogo:return catalogo();
            default: throw new IllegalArgumentException("Reporte no soportado: " + tipo);
        }
    }

    private Resultado ticketsRegistrados(LocalDate desde, LocalDate hasta) throws SQLException {
        List<Object> p = new ArrayList<>();
        String sql = "SELECT O.NRO_TICKET, O.FECHA_INGRESO, " + CLIENTE_NOMBRE + " AS CLIENTE, V.PLACA,"
        + " " + TRABAJADOR_NOMBRE + " AS TRABAJADOR, O.ESTADO," + " COALESCE(D.CANT_SERVICIOS, 0) AS SERVICIOS, " + MONTO_TICKET + " AS MONTO"
        + " FROM ORDEN_SERVICIO O"+ " JOIN CLIENTE C ON C.ID_CLIENTE = O.ID_CLIENTE"
        + " JOIN VEHICULO V ON V.ID_VEHICULO = O.ID_VEHICULO"+ " JOIN TRABAJADOR T ON T.ID_TRABAJADOR = O.ID_TRABAJADOR"
        + JOIN_MONTOS + " WHERE 1 = 1" + filtroFecha("O.FECHA_INGRESO", desde, hasta, p, " AND ")
        + " ORDER BY O.FECHA_INGRESO DESC, O.ID_ORDEN DESC";
        List<Object[]> base = consultar(sql, p); String[] columnas = cols("Ticket", "Ingreso", "Cliente", "Placa", "Trabajador", "Estado", "Servicios", "Monto (S/)");
        Map<String, String> m = new LinkedHashMap<>();
        if (base.isEmpty()) { return sinDatos("Tickets registrados", columnas, m, "No hay tickets registrados en el periodo seleccionado.");
        }

        List<Object[]> filas = new ArrayList<>();
        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (String e : ESTADOS) {
            porEstado.put(e, 0L);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] f : base) {
            BigDecimal monto = bd(f[7]).setScale(2, RoundingMode.HALF_UP);
            filas.add(new Object[] { f[0], f[1], f[2], f[3], f[4], f[5], lng(f[6]), monto });
            total = total.add(monto);
            porEstado.merge(String.valueOf(f[5]), 1L, Long::sum);
        }

        m.put("Tickets mostrados", String.valueOf(filas.size()));
        for (Map.Entry<String, Long> e : porEstado.entrySet()) {
            if (e.getValue() > 0) {
                m.put("  " + e.getKey(), e.getValue() + "  (" + porcentaje(BigDecimal.valueOf(e.getValue()), BigDecimal.valueOf(filas.size())) + ")");
            }
        }
        m.put("Monto de los tickets", soles(total) + "  (pago, total o suma de servicios)");
        m.put("Promedio por ticket", soles(dividir(total, filas.size())));
        m.put("Ticket mas reciente", filas.get(0)[0] + " (" + formatearFechaHora(filas.get(0)[1]) + ")");
        return new Resultado("Tickets registrados", columnas, filas, m);
    }
    private Resultado ingresosPorDia(LocalDate desde, LocalDate hasta) throws SQLException {
        List<Object> p = new ArrayList<>();
        String sql = "SELECT DATE(" + FECHA_COBRO + ") AS FECHA, COUNT(*) AS CANTIDAD_PAGOS,"
                   + " SUM(" + MONTO_TICKET + ") AS TOTAL_COBRADO"
                   + " FROM ORDEN_SERVICIO O" + JOIN_MONTOS
                   + " WHERE (P.ID_PAGO IS NOT NULL OR O.ESTADO = 'COBRADO')"
                   + filtroFecha(FECHA_COBRO, desde, hasta, p, " AND ")
                   + " GROUP BY DATE(" + FECHA_COBRO + ")"
                   + " ORDER BY FECHA DESC";
        List<Object[]> base = consultar(sql, p);
        String[] columnas = cols("Fecha", "Pagos", "Total cobrado (S/)");
        Map<String, String> m = new LinkedHashMap<>();
        if (base.isEmpty()) {
            return sinDatos("Ingresos por dia", columnas, m, PISTA_COBRADOS);
        }

        List<Object[]> filas = new ArrayList<>();
        long pagos = 0;
        BigDecimal total = BigDecimal.ZERO;
        Object[] mejor = null;
        for (Object[] f : base) {
            long cant = lng(f[1]);
            BigDecimal t = bd(f[2]).setScale(2, RoundingMode.HALF_UP);
            Object[] fila = { f[0], cant, t };
            filas.add(fila);
            pagos += cant;
            total = total.add(t);
            if (mejor == null || t.compareTo(bd(mejor[2])) > 0) {
                mejor = fila;
            }
        }

        m.put("Dias con cobros", String.valueOf(filas.size()));
        m.put("Pagos registrados", String.valueOf(pagos));
        m.put("Total cobrado", soles(total));
        m.put("Promedio por ticket", soles(dividir(total, pagos)));
        m.put("Promedio por dia", soles(dividir(total, filas.size())));
        m.put("Mejor dia", formatearFecha(mejor[0]) + " (" + soles(bd(mejor[2])) + ")");
        return new Resultado("Ingresos por dia", columnas, filas, m);
    }

    private Resultado ingresosPorMetodo(LocalDate desde, LocalDate hasta) throws SQLException {
        List<Object> p = new ArrayList<>();
        String metodo = "COALESCE(P.METODO_PAGO, 'SIN PAGO REGISTRADO')";
        String detalle = "COALESCE(P.DETALLE_METODO, '-')";
        String sql = "SELECT DATE(" + FECHA_COBRO + ") AS FECHA, " + metodo + " AS METODO_PAGO, " + detalle + " AS DETALLE_METODO,"
        + " COUNT(*) AS CANTIDAD_PAGOS, SUM(" + MONTO_TICKET + ") AS TOTAL_COBRADO" + " FROM ORDEN_SERVICIO O" + JOIN_MONTOS
        + " WHERE (P.ID_PAGO IS NOT NULL OR O.ESTADO = 'COBRADO')" + filtroFecha(FECHA_COBRO, desde, hasta, p, " AND ")
        + " GROUP BY DATE(" + FECHA_COBRO + "), " + metodo + ", " + detalle +  " ORDER BY FECHA DESC, METODO_PAGO";
        List<Object[]> base = consultar(sql, p);
        String[] columnas = cols("Fecha", "Metodo", "Detalle", "Pagos", "Total cobrado");
        Map<String, String> m = new LinkedHashMap<>();
        if (base.isEmpty()) {
            return sinDatos("Ingresos por dia y metodo de pago", columnas, m, PISTA_COBRADOS);
        }

        List<Object[]> filas = new ArrayList<>();
        Map<String, BigDecimal> porMetodo = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] f : base) {
            BigDecimal t = bd(f[4]).setScale(2, RoundingMode.HALF_UP);
            filas.add(new Object[] { f[0], f[1], f[2], lng(f[3]), t });
            total = total.add(t);
            porMetodo.merge(String.valueOf(f[1]), t, BigDecimal::add);
        }
        m.put("Total cobrado", soles(total));
        for (Map.Entry<String, BigDecimal> e : porMetodo.entrySet()) {
            m.put(e.getKey(), soles(e.getValue()) + "  (" + porcentaje(e.getValue(), total) + ")");
        }
        return new Resultado("Ingresos por dia y metodo de pago", columnas, filas, m);
    }
    private Resultado serviciosMasVendidos(LocalDate desde, LocalDate hasta) throws SQLException {
        List<Object> p = new ArrayList<>();
        String sql = "SELECT S.NOMBRE, COUNT(*) AS VECES_VENDIDO, SUM(DT.PRECIO_APLICADO + DT.RECARGO) AS INGRESO_SERVICIO"
                   + " FROM DETALLE_ORDEN DT"
                   + " JOIN ORDEN_SERVICIO O ON O.ID_ORDEN = DT.ID_ORDEN"
                   + " JOIN SERVICIO S ON S.ID_SERVICIO = DT.ID_SERVICIO"
                   + " LEFT JOIN PAGO P ON P.ID_ORDEN = O.ID_ORDEN"
                   + " WHERE O.ESTADO = 'COBRADO'"
                   + filtroFecha(FECHA_COBRO, desde, hasta, p, " AND ")
                   + " GROUP BY S.ID_SERVICIO, S.NOMBRE"
                   + " ORDER BY VECES_VENDIDO DESC, S.NOMBRE";
        List<Object[]> base = consultar(sql, p);
        String[] columnas = cols("Servicio", "Veces vendido", "Ingreso (S/)", "% del ingreso");
        Map<String, String> m = new LinkedHashMap<>();
        if (base.isEmpty()) {
            return sinDatos("Servicios mas vendidos", columnas, m, PISTA_COBRADOS);
        }

        BigDecimal total = BigDecimal.ZERO;
        long unidades = 0;
        for (Object[] f : base) {
            total = total.add(bd(f[2]));
            unidades += lng(f[1]);
        }
        List<Object[]> filas = new ArrayList<>();
        Object[] mayorIngreso = null;
        for (Object[] f : base) {
            BigDecimal ingreso = bd(f[2]).setScale(2, RoundingMode.HALF_UP);
            BigDecimal pct = total.signum() == 0
                    ? BigDecimal.ZERO
                    : ingreso.multiply(CIEN).divide(total, 2, RoundingMode.HALF_UP);
            Object[] fila = { f[0], lng(f[1]), ingreso, pct };
            filas.add(fila);
            if (mayorIngreso == null || ingreso.compareTo(bd(mayorIngreso[2])) > 0) {
                mayorIngreso = fila;
            }
        }
        Object[] masVendido = filas.get(0);
        m.put("Servicios vendidos", String.valueOf(unidades));
        m.put("Ingreso por servicios", soles(total) + "  (sin descuento ni IGV)");
        m.put("Mas vendido", masVendido[0] + " (" + masVendido[1] + " veces)");
        m.put("Mayor ingreso", mayorIngreso[0] + " (" + soles(bd(mayorIngreso[2])) + ")");
        return new Resultado("Servicios mas vendidos", columnas, filas, m);
    }

    private Resultado atencionesPorTrabajador(LocalDate desde, LocalDate hasta) throws SQLException {
        List<Object> p = new ArrayList<>();
        String mes = "DATE_FORMAT(O.FECHA_INGRESO, '%Y-%m')";
        String where = "";
        if (desde != null) {
            where += " AND " + mes + " >= ?";
            p.add(desde.format(FMT_MES));
        }
        if (hasta != null) {
            where += " AND " + mes + " <= ?";
            p.add(hasta.format(FMT_MES));
        }
        String sql = "SELECT " + mes + " AS ANIO_MES, " + TRABAJADOR_NOMBRE + " AS TRABAJADOR,"
                   + " COUNT(*) AS TICKETS_ATENDIDOS,"
                   + " SUM(CASE WHEN O.ESTADO = 'COBRADO' THEN 1 ELSE 0 END) AS TICKETS_COBRADOS,"
                   + " SUM(CASE WHEN O.ESTADO = 'CANCELADO' THEN 1 ELSE 0 END) AS TICKETS_CANCELADOS,"
                   + " SUM(CASE WHEN O.ESTADO = 'COBRADO' THEN " + MONTO_TICKET + " ELSE 0 END) AS TOTAL_COBRADO"
                   + " FROM ORDEN_SERVICIO O"
                   + " JOIN TRABAJADOR T ON T.ID_TRABAJADOR = O.ID_TRABAJADOR"
                   + JOIN_MONTOS
                   + " WHERE 1 = 1" + where
                   + " GROUP BY " + mes + ", T.ID_TRABAJADOR, T.PRIMER_NOMBRE, T.PRIMER_APELLIDO"
                   + " ORDER BY ANIO_MES DESC, TICKETS_ATENDIDOS DESC";
        List<Object[]> base = consultar(sql, p);
        String[] columnas = cols("Mes", "Trabajador", "Atendidos", "Cobrados", "Cancelados", "Total cobrado (S/)", "% cancelados");
        Map<String, String> m = new LinkedHashMap<>();
        if (base.isEmpty()) {
            return sinDatos("Atenciones por trabajador", columnas, m, "No hay tickets en los meses seleccionados (el filtro se aplica por mes completo).");
        }

        List<Object[]> filas = new ArrayList<>();
        Map<String, Long> atendidosPorTrab = new LinkedHashMap<>();
        Map<String, BigDecimal> cobradoPorTrab = new LinkedHashMap<>();
        long totalTickets = 0;
        long totalCancelados = 0;
        BigDecimal totalCobrado = BigDecimal.ZERO;
        for (Object[] f : base) {
            long atendidos = lng(f[2]);
            long cancelados = lng(f[4]);
            BigDecimal cobrado = bd(f[5]).setScale(2, RoundingMode.HALF_UP);
            BigDecimal pctCanc = atendidos == 0
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(cancelados).multiply(CIEN).divide(BigDecimal.valueOf(atendidos), 2, RoundingMode.HALF_UP);
            filas.add(new Object[] { f[0], f[1], atendidos, lng(f[3]), cancelados, cobrado, pctCanc });

            String trabajador = String.valueOf(f[1]);
            atendidosPorTrab.merge(trabajador, atendidos, Long::sum);
            cobradoPorTrab.merge(trabajador, cobrado, BigDecimal::add);
            totalTickets += atendidos;
            totalCancelados += cancelados;
            totalCobrado = totalCobrado.add(cobrado);
        }
        Map.Entry<String, Long> topAtenciones = null;
        for (Map.Entry<String, Long> e : atendidosPorTrab.entrySet()) {
            if (topAtenciones == null || e.getValue() > topAtenciones.getValue()) {
                topAtenciones = e;
            }
        }
        Map.Entry<String, BigDecimal> topCobro = null;
        for (Map.Entry<String, BigDecimal> e : cobradoPorTrab.entrySet()) {
            if (topCobro == null || e.getValue().compareTo(topCobro.getValue()) > 0) {
                topCobro = e;
            }
        }
        m.put("Tickets atendidos", String.valueOf(totalTickets));
        m.put("Tickets cancelados", totalCancelados + "  (" + porcentaje(BigDecimal.valueOf(totalCancelados), BigDecimal.valueOf(totalTickets)) + ")");
        m.put("Total cobrado", soles(totalCobrado));
        m.put("Mas atenciones", topAtenciones.getKey() + " (" + topAtenciones.getValue() + " tickets)");
        m.put("Mayor monto cobrado", topCobro.getKey() + " (" + soles(topCobro.getValue()) + ")");
        return new Resultado("Atenciones por trabajador", columnas, filas, m);
    }

    private Resultado retrasos(LocalDate desde, LocalDate hasta) throws SQLException {
        List<Object> p = new ArrayList<>();
        String sql = "SELECT O.NRO_TICKET, " + TRABAJADOR_NOMBRE + " AS TRABAJADOR, O.FECHA_ESTIMADA, O.FECHA_TERMINO,"
                   + " TIMESTAMPDIFF(MINUTE, O.FECHA_ESTIMADA, O.FECHA_TERMINO) AS MINUTOS_RETRASO, O.MOTIVO_RETRASO"
                   + " FROM ORDEN_SERVICIO O"
                   + " JOIN TRABAJADOR T ON T.ID_TRABAJADOR = O.ID_TRABAJADOR"
                   + " WHERE O.FECHA_TERMINO IS NOT NULL AND O.FECHA_TERMINO > O.FECHA_ESTIMADA"
                   + filtroFecha("O.FECHA_TERMINO", desde, hasta, p, " AND ")
                   + " ORDER BY O.FECHA_TERMINO DESC";
        List<Object[]> filas = consultar(sql, p);
        String[] columnas = cols("Ticket", "Trabajador", "Fecha estimada", "Fecha termino", "Minutos de retraso", "Motivo");
        Map<String, String> m = new LinkedHashMap<>();
        if (filas.isEmpty()) {
            return sinDatos("Retrasos del servicio", columnas, m,
                    "Solo aparecen tickets cuya FECHA_TERMINO es posterior a la FECHA_ESTIMADA. "
                    + "Si el sistema aun no guarda la fecha de termino, no habra datos.");
        }

        long sumaMin = 0;
        Object[] peor = null;
        Map<String, Long> retrasosPorTrab = new LinkedHashMap<>();
        for (Object[] f : filas) {
            long min = lng(f[4]);
            sumaMin += min;
            if (peor == null || min > lng(peor[4])) {
                peor = f;
            }
            retrasosPorTrab.merge(String.valueOf(f[1]), 1L, Long::sum);
        }
        Map.Entry<String, Long> topTrab = null;
        for (Map.Entry<String, Long> e : retrasosPorTrab.entrySet()) {
            if (topTrab == null || e.getValue() > topTrab.getValue()) {
                topTrab = e;
            }
        }
        m.put("Tickets con retraso", String.valueOf(filas.size()));
        m.put("Retraso promedio", dividir(BigDecimal.valueOf(sumaMin), filas.size()) + " min");
        m.put("Mayor retraso", peor[0] + " (" + lng(peor[4]) + " min)");
        m.put("Trabajador con mas retrasos", topTrab.getKey() + " (" + topTrab.getValue() + ")");
        return new Resultado("Retrasos del servicio", columnas, filas, m);
    }

    private Resultado descuentosYRecargos(LocalDate desde, LocalDate hasta) throws SQLException {
        List<Object> p = new ArrayList<>();
        String sql = "SELECT O.NRO_TICKET, DATE(O.FECHA_INGRESO) AS FECHA, O.ESTADO, O.DESCUENTO_PORCENTAJE,"
                   + " ROUND(O.DESCUENTO_MONTO, 2) AS DESCUENTO_MONTO, O.MOTIVO_DESCUENTO,"
                   + " COALESCE(R.RECARGO_SUCIEDAD, 0) AS RECARGO_SUCIEDAD, ROUND(O.RECARGO_TARJETA, 2) AS RECARGO_TARJETA"
                   + " FROM ORDEN_SERVICIO O"
                   + " LEFT JOIN (SELECT ID_ORDEN, SUM(RECARGO) AS RECARGO_SUCIEDAD FROM DETALLE_ORDEN GROUP BY ID_ORDEN) R"
                   + " ON R.ID_ORDEN = O.ID_ORDEN"
                   + " WHERE (O.DESCUENTO_MONTO > 0 OR O.RECARGO_TARJETA > 0 OR COALESCE(R.RECARGO_SUCIEDAD, 0) > 0)"
                   + filtroFecha("O.FECHA_INGRESO", desde, hasta, p, " AND ")
                   + " ORDER BY O.FECHA_INGRESO DESC";
        List<Object[]> filas = consultar(sql, p);
        String[] columnas = cols("Ticket", "Fecha", "Estado", "% Desc.", "Descuento (S/)", "Motivo descuento",
                "Recargo suciedad (S/)", "Recargo tarjeta (S/)");
        Map<String, String> m = new LinkedHashMap<>();
        if (filas.isEmpty()) {
            return sinDatos("Descuentos y recargos aplicados", columnas, m,
                    "Solo aparecen tickets con descuento, recargo por suciedad o recargo por tarjeta.");
        }

        BigDecimal desc = BigDecimal.ZERO;
        BigDecimal suciedad = BigDecimal.ZERO;
        BigDecimal tarjeta = BigDecimal.ZERO;
        for (Object[] f : filas) {
            desc = desc.add(bd(f[4]));
            suciedad = suciedad.add(bd(f[6]));
            tarjeta = tarjeta.add(bd(f[7]));
        }
        m.put("Tickets con ajustes", String.valueOf(filas.size()));
        m.put("Total descuentos", soles(desc));
        m.put("Total recargo por suciedad", soles(suciedad));
        m.put("Total recargo por tarjeta", soles(tarjeta));
        return new Resultado("Descuentos y recargos aplicados", columnas, filas, m);
    }

    private Resultado ticketsPorCobrar() throws SQLException {
        String termino = "COALESCE(O.FECHA_TERMINO, O.FECHA_ESTIMADA)";
        String sql = "SELECT O.NRO_TICKET, V.PLACA, " + CLIENTE_NOMBRE + " AS CLIENTE,"
                   + " CONCAT(C.CODIGO_PAIS, C.CELULAR) AS CONTACTO, " + termino + " AS FECHA_TERMINO,"
                   + " GREATEST(TIMESTAMPDIFF(HOUR, " + termino + ", NOW()), 0) AS HORAS_ESPERANDO,"
                   + " COALESCE(NULLIF(O.TOTAL, 0), D.SUMA_DETALLE, 0) AS TOTAL_PROVISIONAL"
                   + " FROM ORDEN_SERVICIO O"
                   + " JOIN VEHICULO V ON V.ID_VEHICULO = O.ID_VEHICULO"
                   + " JOIN CLIENTE C ON C.ID_CLIENTE = O.ID_CLIENTE"
                   + " LEFT JOIN (SELECT ID_ORDEN, SUM(PRECIO_APLICADO + RECARGO) AS SUMA_DETALLE FROM DETALLE_ORDEN GROUP BY ID_ORDEN) D"
                   + " ON D.ID_ORDEN = O.ID_ORDEN"
                   + " WHERE O.ESTADO = 'TERMINADO'"
                   + " ORDER BY FECHA_TERMINO";
        List<Object[]> base = consultar(sql, new ArrayList<>());
        String[] columnas = cols("Ticket", "Placa", "Cliente", "Contacto", "Termino (o estimado)", "Horas esperando", "Total provisional (S/)");
        Map<String, String> m = new LinkedHashMap<>();
        if (base.isEmpty()) {
            return sinDatos("Tickets por cobrar", columnas, m, "Solo aparecen tickets en estado TERMINADO que aun no se cobran.");
        }

        List<Object[]> filas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        Object[] masEspera = null;
        for (Object[] f : base) {
            BigDecimal monto = bd(f[6]).setScale(2, RoundingMode.HALF_UP);
            Object[] fila = { f[0], f[1], f[2], f[3], f[4], lng(f[5]), monto };
            filas.add(fila);
            total = total.add(monto);
            if (masEspera == null || lng(fila[5]) > lng(masEspera[5])) {
                masEspera = fila;
            }
        }
        m.put("Tickets por cobrar", String.valueOf(filas.size()));
        m.put("Total provisional", soles(total) + "  (aun sin IGV ni recargo de tarjeta)");
        m.put("Mayor espera", masEspera[0] + " (" + lng(masEspera[5]) + " h)");
        return new Resultado("Tickets por cobrar", columnas, filas, m);
    }

    private Resultado autosEnLocal() throws SQLException {
        String sql = "SELECT O.NRO_TICKET, V.PLACA, V.TIPO_VEHICULO, " + CLIENTE_NOMBRE + " AS CLIENTE,"
                   + " CONCAT(C.CODIGO_PAIS, C.CELULAR) AS CONTACTO, O.ESTADO, O.FECHA_INGRESO"
                   + " FROM ORDEN_SERVICIO O"
                   + " JOIN VEHICULO V ON V.ID_VEHICULO = O.ID_VEHICULO"
                   + " JOIN CLIENTE C ON C.ID_CLIENTE = O.ID_CLIENTE"
                   + " WHERE O.FECHA_SALIDA IS NULL AND O.ESTADO IN ('REGISTRADO', 'EN_PROCESO', 'TERMINADO')"
                   + " ORDER BY O.FECHA_INGRESO";
        List<Object[]> filas = consultar(sql, new ArrayList<>());
        String[] columnas = cols("Ticket", "Placa", "Tipo", "Cliente", "Contacto", "Estado", "Ingreso");
        Map<String, String> m = new LinkedHashMap<>();
        if (filas.isEmpty()) {
            return sinDatos("Autos en el local", columnas, m, "No hay tickets REGISTRADO, EN_PROCESO o TERMINADO pendientes.");
        }

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (Object[] f : filas) {
            porEstado.merge(String.valueOf(f[5]), 1L, Long::sum);
        }

        m.put("Autos en el local", String.valueOf(filas.size()));
        for (Map.Entry<String, Long> e : porEstado.entrySet()) {
            m.put("  " + e.getKey(), String.valueOf(e.getValue()));
        }
        Object[] masAntiguo = filas.get(0);
        m.put("Mas antiguo", masAntiguo[0] + " (" + masAntiguo[1] + ", desde " + formatearFechaHora(masAntiguo[6]) + ")");
        return new Resultado("Autos en el local", columnas, filas, m);
    }

    private Resultado catalogo() throws SQLException {
        List<Servicio> lista = listarCatalogo(false);
        List<Object[]> filas = new ArrayList<>();
        long activos = 0;
        for (Servicio s : lista) {
            filas.add(new Object[] { (long) s.getIdServicio(), s.getNombre(), s.getDescripcion(), s.isActivo() ? "Si" : "No" });
            if (s.isActivo()) {
                activos++;
            }
        }
        Map<String, String> m = new LinkedHashMap<>();
        m.put("Servicios en catalogo", String.valueOf(lista.size()));
        m.put("Activos", String.valueOf(activos));
        m.put("Inactivos", String.valueOf(lista.size() - activos));
        return new Resultado("Catalogo de servicios", cols("ID", "Servicio", "Descripcion", "Activo"), filas, m);
    }

    public List<Servicio> listarCatalogo(boolean soloActivos) throws SQLException {
        String sql = "SELECT ID_SERVICIO, NOMBRE, DESCRIPCION, ACTIVO FROM SERVICIO"
                   + (soloActivos ? " WHERE ACTIVO = 1" : "") + " ORDER BY NOMBRE";
        List<Servicio> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Servicio(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBoolean(4)));
            }
        }
        return lista;
    }

    private static final String PISTA_COBRADOS
            = "Los ingresos cuentan solo tickets en estado COBRADO dentro del periodo";

    private static String filtroFecha(String columna, LocalDate desde, LocalDate hasta, List<Object> params, String prefijo) {
        List<String> cond = new ArrayList<>();
        if (desde != null) {
            cond.add("DATE(" + columna + ") >= ?");
            params.add(java.sql.Date.valueOf(desde));
        }
        if (hasta != null) {
            cond.add("DATE(" + columna + ") <= ?");
            params.add(java.sql.Date.valueOf(hasta));
        }
        return cond.isEmpty() ? "" : prefijo + String.join(" AND ", cond);
    }

    private List<Object[]> consultar(String sql, List<Object> params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {for (int i = 0; i < params.size(); i++) {
       ps.setObject(i + 1, params.get(i));
            }
try (ResultSet rs = ps.executeQuery()) {int n = rs.getMetaData().getColumnCount();
List<Object[]> filas = new ArrayList<>();while (rs.next()) {
        Object[] fila = new Object[n];for (int i = 0; i < n; i++) {
        fila[i] = convertir(rs.getObject(i + 1));
                    }
                    filas.add(fila);
                }
                return filas;
            }
        }
    }

    private static Object convertir(Object v) {
        if (v instanceof Timestamp) {return ((Timestamp) v).toLocalDateTime();
        }
        if (v instanceof java.sql.Date) {
            return ((java.sql.Date) v).toLocalDate();
        }
        return v;
    }

    private static String formatearFecha(Object v) {
        if (v == null) {return "";
        }
        if (v instanceof LocalDate) {return ((LocalDate) v).format(FMT_FECHA);
        }
        if (v instanceof LocalDateTime) {return ((LocalDateTime) v).format(FMT_FECHA);
        }
        return String.valueOf(v);
    }

    private static String formatearFechaHora(Object v) {
        if (v == null) {
            return "";
        }
        if (v instanceof LocalDateTime) {
            return ((LocalDateTime) v).format(FMT_FECHA_HORA);
        }
        if (v instanceof LocalDate) {
            return ((LocalDate) v).format(FMT_FECHA);
        }
        return String.valueOf(v);
    }

    private static Resultado sinDatos(String titulo, String[] columnas, Map<String, String> m, String pista) {
        m.put("Resultado", "Sin registros para el filtro seleccionado");
        if (pista != null && !pista.isEmpty()) {m.put("Nota", pista);
        }
        return new Resultado(titulo, columnas, new ArrayList<Object[]>(), m);
    }

    private static String[] cols(String... c) {
        return c;
    }

    private static BigDecimal bd(Object v) {
        if (v == null) {
            return BigDecimal.ZERO;
        }
        if (v instanceof BigDecimal) {
            return (BigDecimal) v;
        }
        return new BigDecimal(v.toString());
    }

    private static long lng(Object v) {
        if (v == null) {return 0L;
        }
        if (v instanceof Number) {return ((Number) v).longValue();
        }
        return Long.parseLong(v.toString());
    }

    private static BigDecimal dividir(BigDecimal a, long b) {
        return b == 0 ? BigDecimal.ZERO : a.divide(BigDecimal.valueOf(b), 2, RoundingMode.HALF_UP);
    }

    private static String soles(BigDecimal v) {
        return "S/ " + v.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String porcentaje(BigDecimal parte, BigDecimal total) {
        if (total.signum() == 0) {
            return "0.00%";
        }
        return parte.multiply(CIEN).divide(total, 2, RoundingMode.HALF_UP).toPlainString() + "%";
    }
}