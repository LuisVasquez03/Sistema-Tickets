package Vista;

import Estructura.Cola_Prioridad;
import Estructura.Pila_historial;
import Modelo.Ticket;
import Servicio.Ticket_Servicio;
import Util.ContextoAplicacion_ArchivoTemporal;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.table.DefaultTableCellRenderer;
public class Cola_Atencion extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Cola_Atencion.class.getName());

    private final Cola_Prioridad colaAtencion;
    private final Ticket_Servicio ticketServicio;
    private final Pila_historial pilaHistorial;
    private DefaultTableModel modeloTabla;
    private final Map<String, String> prioridadesTickets;

    private Ticket[] ticketsOrdenados
        = new Ticket[0]; 
    
    private javax.swing.Timer temporizadorActualizacion;
    private int filaBajoCursor = -1;

    public Cola_Atencion() {
        initComponents();

        getContentPane().setBackground(new java.awt.Color(153, 102, 0));
        lblCodigoBuscar.setText("Código del Ticket: ");

        colaAtencion = ContextoAplicacion_ArchivoTemporal.getColaAtencion();
        ticketServicio = ContextoAplicacion_ArchivoTemporal.getTicketServicio();
        pilaHistorial = ContextoAplicacion_ArchivoTemporal.getPilaHistorial();
        prioridadesTickets= ContextoAplicacion_ArchivoTemporal.getPrioridadesTickets();
        
        configurarVentana();
        configurarTabla();
        sincronizarDesdeBD();
        actualizarTabla();
        iniciarActualizacionAutomatica();
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        lblSiguiente = new javax.swing.JLabel();
        lblCantidad = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCola = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblCodigoBuscar = new javax.swing.JLabel();
        txtCodigoBuscar = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        btnIniciarAtencion = new javax.swing.JButton();
        btnVerSiguiente = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        btn_volver = new javax.swing.JButton();
        btnPrioridad = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 0, 0));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(153, 102, 0));
        lblTitulo.setText("   CAR WASH - COLA DE ATENCIÓN FIFO");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(160, 160, 160)
                .addComponent(lblTitulo)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblTitulo)
                .addContainerGap(68, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));

        lblSiguiente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblSiguiente.setForeground(new java.awt.Color(153, 102, 0));
        lblSiguiente.setText("Siguiente: No hay Tickets");

        lblCantidad.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblCantidad.setForeground(new java.awt.Color(153, 102, 0));
        lblCantidad.setText(" Tickets pendientes: 0    ");

        tblCola.setBackground(new java.awt.Color(153, 102, 0));
        tblCola.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Posición", "Nro Ticket", "ID Cliente", "ID Vehículo", "ID Trabajador", "Estado"
            }
        ));
        jScrollPane1.setViewportView(tblCola);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblCantidad)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblSiguiente)
                .addGap(88, 88, 88))
            .addComponent(jScrollPane1)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCantidad)
                    .addComponent(lblSiguiente))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(36, Short.MAX_VALUE))
        );

        jPanel3.setBackground(new java.awt.Color(0, 0, 0));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(153, 102, 0));
        jLabel4.setText("Buscar dentro de la cola:");

        lblCodigoBuscar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblCodigoBuscar.setForeground(new java.awt.Color(153, 102, 0));
        lblCodigoBuscar.setText("Código del Tiket: ");

        txtCodigoBuscar.addActionListener(this::txtCodigoBuscarActionPerformed);

        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(this::btnBuscarActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(lblCodigoBuscar)
                        .addGap(38, 38, 38)
                        .addComponent(txtCodigoBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 268, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCodigoBuscar)
                    .addComponent(txtCodigoBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(0, 0, 0));

        btnIniciarAtencion.setText("Iniciar Atención");
        btnIniciarAtencion.addActionListener(this::btnIniciarAtencionActionPerformed);

        btnVerSiguiente.setText("ver siguiente");
        btnVerSiguiente.addActionListener(this::btnVerSiguienteActionPerformed);

        btnCerrar.setText("Cerrar");
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        btn_volver.setText("Volver");
        btn_volver.addActionListener(this::btn_volverActionPerformed);

        btnPrioridad.setText("Prioridad");
        btnPrioridad.addActionListener(this::btnPrioridadActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(btn_volver, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(65, 65, 65)
                .addComponent(btnVerSiguiente, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPrioridad, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnIniciarAtencion, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(51, 51, 51)
                .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(31, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnIniciarAtencion)
                    .addComponent(btnVerSiguiente)
                    .addComponent(btnCerrar)
                    .addComponent(btn_volver)
                    .addComponent(btnPrioridad))
                .addGap(23, 23, 23))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnVerSiguienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerSiguienteActionPerformed
        mostrarSiguiente();        
    }//GEN-LAST:event_btnVerSiguienteActionPerformed

    private void btnIniciarAtencionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIniciarAtencionActionPerformed
        iniciarAtencion();        
    }//GEN-LAST:event_btnIniciarAtencionActionPerformed

    private void txtCodigoBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoBuscarActionPerformed
        buscarTicket();
    }//GEN-LAST:event_txtCodigoBuscarActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscarTicket();        
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        cerrarVentana();        
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void btn_volverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_volverActionPerformed
    detenerActualizacionAutomatica();
    volverAPrincipal();
    dispose();
    }//GEN-LAST:event_btn_volverActionPerformed

    private void btnPrioridadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrioridadActionPerformed
    mostrarVentanaPrioridad();     
    }//GEN-LAST:event_btnPrioridadActionPerformed
   
    public static void main(String args[]) {
    
        java.awt.EventQueue.invokeLater(() -> new Cola_Atencion().setVisible(true));
    }

    private void configurarVentana() {
        setTitle("Car Wash - Cola de atención FIFO");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        addWindowListener(
            new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(
                        java.awt.event.WindowEvent evt
                ) {
                    detenerActualizacionAutomatica();
                }
            }
    );
    }

    private void iniciarActualizacionAutomatica() {
    /*
     * 5000 milisegundos equivalen a 5 segundos.
     */
    temporizadorActualizacion
            = new javax.swing.Timer(
                    5000,
                    evento -> actualizarColaAutomaticamente()
            );

    temporizadorActualizacion.start();
}
    
    private void actualizarColaAutomaticamente() {
    /*
     * Solo consulta mientras el frame está abierto
     * y visible.
     */
    if (!isDisplayable() || !isVisible()) {
        return;
    }

    sincronizarDesdeBD();
    actualizarTabla();
}
    
    private void detenerActualizacionAutomatica() {
    if (temporizadorActualizacion != null
            && temporizadorActualizacion.isRunning()) {

        temporizadorActualizacion.stop();
    }
}
    
    private void configurarTabla() {
    modeloTabla = new DefaultTableModel(
            new Object[]{
                "Posición",
                "Nro Ticket",
                "ID Cliente",
                "ID Vehículo",
                "ID Trabajador",
                "Estado",
                "Prioridad"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(
                int fila,
                int columna
        ) {
            return false;
        }
    };

    tblCola.setModel(modeloTabla);
    tblCola.setRowHeight(27);

    tblCola.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
    );

    tblCola.getTableHeader()
            .setReorderingAllowed(false);

    configurarColoresPrioridad();
}

    private void sincronizarDesdeBD() {
    if (ticketServicio == null
            || colaAtencion == null) {

        return;
    }

    List<Ticket> pendientesBD
            = ticketServicio
                    .obtenerTicketsPorEstadoDesdeBD(
                            "REGISTRADO"
                    );

    if (pendientesBD == null) {
        return;
    }

    colaAtencion.cargarTickets(
            pendientesBD.toArray(new Ticket[0])
    );

    /*
     * Conserva prioridades solamente para tickets
     * que todavía aparecen como REGISTRADO.
     */
    prioridadesTickets.keySet().removeIf(
            codigo -> !colaAtencion.existeCodigo(codigo)
    );
}

    private void actualizarTabla() {
    modeloTabla.setRowCount(0);

    if (colaAtencion == null) {
        ticketsOrdenados = new Ticket[0];
        actualizarResumen();
        return;
    }

    /*
     * Obtiene el orden FIFO original desde la cola.
     */
    Ticket[] ticketsFIFO = colaAtencion.obtenerTodos();

    /*
     * Reorganiza temporalmente los tickets según
     * las prioridades Alta, Media y Normal.
     */
    ticketsOrdenados = ordenarPorPrioridad(ticketsFIFO);

    for (int posicion = 0;
            posicion < ticketsOrdenados.length;
            posicion++) {

        Ticket ticket = ticketsOrdenados[posicion];

        if (ticket == null) {
            continue;
        }

        String prioridad = obtenerPrioridad(ticket);

        modeloTabla.addRow(new Object[]{
            posicion + 1,
            mostrarTexto(ticket.getNroTicket()),
            ticket.getIdCliente(),
            ticket.getIdVehiculo(),
            ticket.getIdTrabajador(),
            mostrarTexto(ticket.getEstado()),
            prioridad
        });
    }

    actualizarResumen();
}

    private String obtenerPrioridad(Ticket ticket) {
    if (ticket == null
            || ticket.getNroTicket() == null
            || ticket.getNroTicket().isBlank()) {

        return "Normal";
    }

    return prioridadesTickets.getOrDefault(
            ticket.getNroTicket().trim(),
            "Normal"
    );
}

    private Ticket[] ordenarPorPrioridad(Ticket[] ticketsFIFO) {
    if (ticketsFIFO == null || ticketsFIFO.length == 0) {
        return new Ticket[0];
    }

    ArrayList<Ticket> resultado = new ArrayList<>();

    /*
     * Primero copia todos los tickets conservando
     * el orden FIFO original.
     */
    for (Ticket ticket : ticketsFIFO) {
        if (ticket != null) {
            resultado.add(ticket);
        }
    }

    /*
     * Los tickets con prioridad Alta pasan al inicio.
     * El orden FIFO entre varios tickets Alta se conserva.
     */
    int posicionAlta = 0;

    for (Ticket ticket : ticketsFIFO) {
        if (ticket != null
                && "Alta".equalsIgnoreCase(
                        obtenerPrioridad(ticket)
                )) {

            resultado.remove(ticket);
            resultado.add(posicionAlta, ticket);
            posicionAlta++;
        }
    }

    /*
     * Los tickets con prioridad Media avanzan la mitad
     * de la distancia que les queda hasta el bloque Alta.
     */
    for (Ticket ticket : ticketsFIFO) {
        if (ticket == null
                || !"Media".equalsIgnoreCase(
                        obtenerPrioridad(ticket)
                )) {

            continue;
        }

        int posicionActual = resultado.indexOf(ticket);

        if (posicionActual < 0) {
            continue;
        }

        int distanciaAlFrente
                = posicionActual - posicionAlta;

        int nuevaPosicion
                = posicionAlta
                + Math.max(0, distanciaAlFrente / 2);

        resultado.remove(posicionActual);

        if (nuevaPosicion > resultado.size()) {
            nuevaPosicion = resultado.size();
        }

        resultado.add(nuevaPosicion, ticket);
    }

    return resultado.toArray(new Ticket[0]);
}
    
    private void mostrarVentanaPrioridad() {
    int filaSeleccionada
            = tblCola.getSelectedRow();

    if (filaSeleccionada < 0) {
        JOptionPane.showMessageDialog(
                this,
                "Debe seleccionar un ticket de la tabla.",
                "Ticket no seleccionado",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    int filaModelo
            = tblCola.convertRowIndexToModel(
                    filaSeleccionada
            );

    String nroTicket
            = String.valueOf(
                    modeloTabla.getValueAt(
                            filaModelo,
                            1
                    )
            );

    String codigoLimpio = nroTicket.trim();

    String prioridadActual
        = prioridadesTickets.getOrDefault(
                codigoLimpio,
                "Normal"
        );

    JPanel panel = new JPanel();
    panel.setBackground(
            new Color(18, 17, 17)
    );

    panel.setBorder(
            BorderFactory.createEmptyBorder(
                    15,
                    20,
                    15,
                    20
            )
    );

    panel.setLayout(
            new javax.swing.BoxLayout(
                    panel,
                    javax.swing.BoxLayout.Y_AXIS
            )
    );

    JLabel titulo = new JLabel(
            "Seleccione la prioridad de "
            + nroTicket
    );

    titulo.setForeground(
            new Color(188, 139, 42)
    );

    titulo.setFont(
            new java.awt.Font(
                    "Segoe UI",
                    java.awt.Font.BOLD,
                    16
            )
    );

    JRadioButton rbAlta
            = crearOpcionPrioridad(
                    "Alta - pasa al inicio",
                    new Color(180, 75, 75)
            );

    JRadioButton rbMedia
            = crearOpcionPrioridad(
                    "Media - avanza hasta la mitad",
                    new Color(205, 180, 75)
            );

    JRadioButton rbNormal
            = crearOpcionPrioridad(
                    "Normal - recupera el orden FIFO",
                    new Color(80, 155, 95)
            );

    ButtonGroup grupo = new ButtonGroup();
    grupo.add(rbAlta);
    grupo.add(rbMedia);
    grupo.add(rbNormal);

    if ("Alta".equalsIgnoreCase(
            prioridadActual
    )) {
        rbAlta.setSelected(true);

    } else if ("Media".equalsIgnoreCase(
            prioridadActual
    )) {
        rbMedia.setSelected(true);

    } else {
        rbNormal.setSelected(true);
    }

    panel.add(titulo);
    panel.add(
            javax.swing.Box.createVerticalStrut(15)
    );
    panel.add(rbAlta);
    panel.add(
            javax.swing.Box.createVerticalStrut(8)
    );
    panel.add(rbMedia);
    panel.add(
            javax.swing.Box.createVerticalStrut(8)
    );
    panel.add(rbNormal);

    int respuesta
            = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Cambiar prioridad",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

    if (respuesta != JOptionPane.OK_OPTION) {
        return;
    }

    if (rbAlta.isSelected()) {
    prioridadesTickets.put(
            codigoLimpio,
            "Alta"
    );

    } else if (rbMedia.isSelected()) {
    prioridadesTickets.put(
            codigoLimpio,
            "Media"
    );

    } else {
    prioridadesTickets.remove(
            codigoLimpio
    );
    }

    actualizarTabla();
    seleccionarFila(codigoLimpio);
    }


    private JRadioButton crearOpcionPrioridad(
        String texto,
        Color color
     ) {
    JRadioButton opcion
            = new JRadioButton(texto);

    opcion.setOpaque(true);
    opcion.setBackground(color);
    opcion.setForeground(Color.WHITE);

    opcion.setBorder(
            BorderFactory.createEmptyBorder(
                    8,
                    10,
                    8,
                    10
            )
    );

    opcion.setFocusPainted(false);

    return opcion;
}

    private void configurarColoresPrioridad() {

    DefaultTableCellRenderer renderer
            = new DefaultTableCellRenderer() {

        @Override
        public Component getTableCellRendererComponent(
                javax.swing.JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {
            Component componente
                    = super.getTableCellRendererComponent(
                            table,
                            value,
                            isSelected,
                            false,
                            row,
                            column
                    );

            componente.setForeground(Color.WHITE);

            /*
             * El cursor está encima de esta fila.
             * Se aplica un celeste suave sin bordes,
             * por lo que las letras no se desplazan.
             */
            if (row == filaBajoCursor) {
                componente.setBackground(
                        new Color(65, 135, 165)
                );

                componente.setForeground(Color.WHITE);
                return componente;
            }

            /*
             * Si la fila fue seleccionada con clic,
             * conserva un celeste un poco más oscuro.
             */
            if (isSelected) {
                componente.setBackground(
                        new Color(50, 105, 135)
                );

                componente.setForeground(Color.WHITE);
                return componente;
            }

            int filaModelo
                    = table.convertRowIndexToModel(row);

            String prioridad
                    = String.valueOf(
                            table.getModel().getValueAt(
                                    filaModelo,
                                    6
                            )
                    );

            switch (prioridad.toLowerCase()) {
                case "alta":
                    componente.setBackground(
                            new Color(125, 55, 55)
                    );
                    break;

                case "media":
                    componente.setBackground(
                            new Color(130, 115, 55)
                    );
                    break;

                default:
                    componente.setBackground(
                            new Color(55, 105, 65)
                    );
                    break;
            }

            componente.setForeground(Color.WHITE);
            return componente;
        }
    };

    for (int columna = 0;
            columna < tblCola.getColumnCount();
            columna++) {

        tblCola.getColumnModel()
                .getColumn(columna)
                .setCellRenderer(renderer);
    }

    /*
     * Detecta la fila sobre la que se encuentra el cursor.
     */
    tblCola.addMouseMotionListener(
            new java.awt.event.MouseMotionAdapter() {

        @Override
        public void mouseMoved(
                java.awt.event.MouseEvent evt
        ) {
            int nuevaFila
                    = tblCola.rowAtPoint(
                            evt.getPoint()
                    );

            if (nuevaFila != filaBajoCursor) {
                filaBajoCursor = nuevaFila;
                tblCola.repaint();
            }
        }
    });

    /*
     * Cuando el cursor sale de la tabla,
     * se restaura el color de prioridad.
     */
    tblCola.addMouseListener(
            new java.awt.event.MouseAdapter() {

        @Override
        public void mouseExited(
                java.awt.event.MouseEvent evt
        ) {
            filaBajoCursor = -1;
            tblCola.repaint();
        }
    });

    tblCola.setSelectionBackground(
            new Color(50, 105, 135)
    );

    tblCola.setSelectionForeground(
            Color.WHITE
    );
}

    private void actualizarResumen() {

    int cantidad = (colaAtencion != null)
            ? colaAtencion.getTamano()
            : 0;

    lblCantidad.setText(
            "Tickets pendientes: " + cantidad
    );

    /*
     * Obtiene el primer ticket después de aplicar
     * las prioridades Alta, Media y Normal.
     */
    Ticket siguiente = obtenerSiguienteConPrioridad();

    if (siguiente == null
            || siguiente.getNroTicket() == null
            || siguiente.getNroTicket().isBlank()) {

        lblSiguiente.setText(
                "Siguiente: no hay tickets"
        );

    } else {

        String prioridad
                = obtenerPrioridad(siguiente);

        lblSiguiente.setText(
                "Siguiente: "
                + siguiente.getNroTicket()
                + " | Prioridad: "
                + prioridad
        );
    }

    boolean existenTickets
            = ticketsOrdenados != null
            && ticketsOrdenados.length > 0;

    btnVerSiguiente.setEnabled(existenTickets);
    btnIniciarAtencion.setEnabled(existenTickets);
    btnPrioridad.setEnabled(existenTickets);
}
    
    private Ticket obtenerSiguienteConPrioridad() {
    if (ticketsOrdenados == null
            || ticketsOrdenados.length == 0) {

        return null;
    }

    return ticketsOrdenados[0];
}
    
    private void mostrarSiguiente() {
    Ticket siguiente = obtenerSiguienteConPrioridad();

    if (siguiente == null) {
        JOptionPane.showMessageDialog(
                this,
                "No existen tickets pendientes.",
                "Cola vacía",
                JOptionPane.INFORMATION_MESSAGE
        );

        return;
    }

    String prioridad = obtenerPrioridad(siguiente);

    String detalle
            = "Número de ticket: "
            + mostrarTexto(siguiente.getNroTicket())
            + "\nID Cliente: "
            + siguiente.getIdCliente()
            + "\nID Vehículo: "
            + siguiente.getIdVehiculo()
            + "\nID Trabajador: "
            + siguiente.getIdTrabajador()
            + "\nEstado: "
            + mostrarTexto(siguiente.getEstado())
            + "\nPrioridad: "
            + prioridad;

    JOptionPane.showMessageDialog(
            this,
            detalle,
            "Siguiente ticket",
            JOptionPane.INFORMATION_MESSAGE
    );

    seleccionarFila(siguiente.getNroTicket());
}

    private void iniciarAtencion() {

    if (colaAtencion == null
            || ticketServicio == null) {
        return;
    }

    /*
     * Obtiene el primer ticket según el orden visual:
     * Alta, Media o Normal.
     */
    Ticket siguiente = obtenerSiguienteConPrioridad();

    if (siguiente == null
            || siguiente.getNroTicket() == null
            || siguiente.getNroTicket().isBlank()) {

        JOptionPane.showMessageDialog(
                this,
                "La cola de atención está vacía.",
                "Sin tickets",
                JOptionPane.INFORMATION_MESSAGE
        );

        return;
    }

    String codigoObjetivo
            = siguiente.getNroTicket().trim();

    String prioridad
            = obtenerPrioridad(siguiente);

    int respuesta = JOptionPane.showConfirmDialog(
            this,
            "¿Desea iniciar la atención del ticket "
            + codigoObjetivo
            + "?\nPrioridad: "
            + prioridad,
            "Confirmar atención",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
    );

    if (respuesta != JOptionPane.YES_OPTION) {
        return;
    }

    /*
     * Primero actualiza MariaDB:
     * REGISTRADO -> EN_PROCESO.
     */
    boolean estadoActualizado
            = ticketServicio.iniciarAtencion(
                    codigoObjetivo
            );

    if (!estadoActualizado) {

        JOptionPane.showMessageDialog(
                this,
                "No se pudo cambiar el estado del ticket "
                + codigoObjetivo
                + ".\nEs posible que el estado haya cambiado "
                + "desde otra ventana.",
                "Operación rechazada",
                JOptionPane.WARNING_MESSAGE
        );

        sincronizarDesdeBD();
        actualizarTabla();
        return;
    }

    /*
     * Se retira por código porque el ticket con prioridad
     * puede no estar en el frente FIFO original.
     */
    boolean retirado
            = colaAtencion.retirarPorCodigo(
                    codigoObjetivo
            );

    /*
     * Elimina la prioridad temporal del ticket atendido.
     */
    prioridadesTickets.remove(codigoObjetivo);

    /*
     * Registra el movimiento en la pila compartida.
     */
    if (pilaHistorial != null) {
        pilaHistorial.apilar(
                "El ticket "
                + codigoObjetivo
                + " inició su atención con prioridad "
                + prioridad
                + "."
        );
    }

    /*
     * Si no pudo retirarse de la estructura local,
     * no se revierte el cambio en la BD.
     * La sincronización reconstruirá correctamente la cola.
     */
    if (!retirado) {
        JOptionPane.showMessageDialog(
                this,
                "El estado se actualizó en la base de datos, "
                + "pero la cola local necesitaba sincronizarse.",
                "Cola sincronizada",
                JOptionPane.INFORMATION_MESSAGE
        );
    } else {
        JOptionPane.showMessageDialog(
                this,
                "El ticket "
                + codigoObjetivo
                + " pasó a estado EN_PROCESO.\n"
                + "Prioridad atendida: "
                + prioridad
                + ".",
                "Atención iniciada",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /*
     * Consulta nuevamente MariaDB y reconstruye la cola
     * con los tickets que siguen REGISTRADO.
     */
    sincronizarDesdeBD();
    actualizarTabla();
}
    
    private void buscarTicket() {
        if (colaAtencion == null) {
            return;
        }
        String nroTicket = txtCodigoBuscar.getText().trim();

        if (nroTicket.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese el número del ticket.",
                    "Número obligatorio",
                    JOptionPane.WARNING_MESSAGE
            );
            txtCodigoBuscar.requestFocus();
            return;
        }

        Ticket ticket = colaAtencion.buscarPorCodigo(nroTicket);

        if (ticket == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "El ticket no está dentro de la cola.",
                    "Ticket no encontrado",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        seleccionarFila(ticket.getNroTicket());

        JOptionPane.showMessageDialog(
                this,
                "Ticket encontrado.\n"
                + "Número: " + mostrarTexto(ticket.getNroTicket())
                + "\nID Cliente: " + ticket.getIdCliente()
                + "\nID Vehículo: " + ticket.getIdVehiculo()
                + "\nID Trabajador: " + ticket.getIdTrabajador()
                + "\nEstado: " + mostrarTexto(ticket.getEstado()),
                "Resultado",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void seleccionarFila(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return;
        }
        for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
            String codigoTabla = String.valueOf(modeloTabla.getValueAt(fila, 1));
            if (codigoTabla.equalsIgnoreCase(codigo.trim())) {
                tblCola.setRowSelectionInterval(fila, fila);
                tblCola.scrollRectToVisible(tblCola.getCellRect(fila, 1, true));
                return;
            }
        }
    }

    private String mostrarTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return "No especificado";
        }
        return valor;
    }

    private void volverAPrincipal() {
        for (java.awt.Window w : java.awt.Window.getWindows()) {
            if (w instanceof Principal principalExistente && w.isDisplayable()) {
                principalExistente.setExtendedState(MAXIMIZED_BOTH);
                principalExistente.setLocationRelativeTo(null);
                principalExistente.setVisible(true);
                principalExistente.toFront();
                return;
            }
        }
        Principal principal = new Principal();
        principal.setExtendedState(MAXIMIZED_BOTH);
        principal.setLocationRelativeTo(null);
        principal.setVisible(true);
    }

    private void cerrarVentana() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Desea cerrar la cola de atención?",
                "Confirmar cierre",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            detenerActualizacionAutomatica();
            volverAPrincipal();
            dispose();
        }
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnIniciarAtencion;
    private javax.swing.JButton btnPrioridad;
    private javax.swing.JButton btnVerSiguiente;
    private javax.swing.JButton btn_volver;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblCodigoBuscar;
    private javax.swing.JLabel lblSiguiente;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tblCola;
    private javax.swing.JTextField txtCodigoBuscar;
    // End of variables declaration//GEN-END:variables
}
