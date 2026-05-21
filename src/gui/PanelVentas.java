package gui;

import models.Boleto;
import models.Cliente;
import models.Funcion;
import models.Pelicula;
import models.Sala;
import services.CarteleraService;
import services.ClienteService;
import services.FuncionService;
import services.SalaService;
import services.VentaService;
import utils.CineException;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

// El panel mas grande: la venta de boletos.
//
// Estructura:
//   - Arriba: combo para elegir funcion + boton "Cargar Mapa"
//   - Centro: mapa visual de asientos (un boton por asiento)
//   - Derecha: combo de cliente, categoria, nombre y boton "Vender"
//
// Mapa de asientos:
//   - boton VERDE  -> libre (se puede clickear)
//   - boton ROJO   -> ocupado (deshabilitado)
public class PanelVentas extends JPanel {

    private CarteleraService carteleraService;
    private SalaService salaService;
    private FuncionService funcionService;
    private VentaService ventaService;
    private ClienteService clienteService;

    private JComboBox<String> comboFunciones;
    private JComboBox<String> comboClientes;
    private JButton botonCargar;
    private JPanel panelMapa; // aqui se dibujan los botones de asientos
    private JTextField campoCategoria;
    private JTextField campoNombre;
    private JTextArea areaResumen;

    // estado: la funcion del mapa actual y el asiento seleccionado
    private Funcion funcionActiva;
    private String asientoSeleccionado;

    public PanelVentas(CarteleraService carteleraService, SalaService salaService,
                       FuncionService funcionService, VentaService ventaService,
                       ClienteService clienteService) {
        this.carteleraService = carteleraService;
        this.salaService = salaService;
        this.funcionService = funcionService;
        this.ventaService = ventaService;
        this.clienteService = clienteService;

        setLayout(new BorderLayout(10, 10));
        crearComponentes();
        cargarComboFunciones();
        cargarComboClientes();
    }

    private void crearComponentes() {

        // arriba: seleccion de funcion
        JPanel panelSuperior = new JPanel();
        panelSuperior.add(new JLabel("Funcion:"));
        comboFunciones = new JComboBox<>();
        panelSuperior.add(comboFunciones);
        botonCargar = new JButton("Cargar Mapa");
        panelSuperior.add(botonCargar);

        // centro: el mapa
        panelMapa = new JPanel();
        panelMapa.setBorder(BorderFactory.createTitledBorder("Mapa de Asientos"));

        // derecha: datos de la venta apilados verticalmente
        JPanel panelDatos = new JPanel(new GridLayout(8, 1, 5, 5));
        panelDatos.setBorder(BorderFactory.createTitledBorder("Datos de la Venta"));

        panelDatos.add(new JLabel("Cliente registrado (opcional):"));
        comboClientes = new JComboBox<>();
        panelDatos.add(comboClientes);

        panelDatos.add(new JLabel("Categoria (Nino/Adulto/Mayor):"));
        campoCategoria = new JTextField("Adulto");
        panelDatos.add(campoCategoria);

        panelDatos.add(new JLabel("Nombre del cliente:"));
        campoNombre = new JTextField();
        panelDatos.add(campoNombre);

        JButton botonVender = new JButton("Vender Boleto");
        panelDatos.add(botonVender);

        // JTextArea = caja de texto de varias lineas
        areaResumen = new JTextArea(4, 20);
        areaResumen.setEditable(false);
        panelDatos.add(areaResumen);

        add(panelSuperior, BorderLayout.NORTH);
        add(panelMapa, BorderLayout.CENTER);
        add(panelDatos, BorderLayout.EAST);

        botonCargar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { cargarMapa(); }
        });

        botonVender.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { vender(); }
        });
    }

    // el primer item es "(Sin registrar)" para poder vender sin cliente
    private void cargarComboClientes() {
        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
        modelo.addElement("(Sin registrar)");
        for (Cliente c : clienteService.listarTodos()) {
            modelo.addElement("ID " + c.getIdCliente() + " - " + c.getNombre());
        }
        comboClientes.setModel(modelo);
    }

    // formato: "ID 1 - Shrek 2 - 20/05/2026 17:30"
    private void cargarComboFunciones() {

        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
        ArrayList<Funcion> funciones = funcionService.listarTodas();

        for (Funcion f : funciones) {
            try {
                Pelicula p = carteleraService.buscarPorId(f.getIdPelicula());
                String texto = "ID " + f.getIdFuncion() + " - " + p.getTitulo() + " - " + f.getFecha() + " " + f.getHora();
                modelo.addElement(texto);
            } catch (CineException e) {
                modelo.addElement("ID " + f.getIdFuncion());
            }
        }

        comboFunciones.setModel(modelo);
    }

    // dibuja el mapa de la sala con un JButton por asiento
    private void cargarMapa() {

        int indice = comboFunciones.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una funcion.");
            return;
        }

        try {
            funcionActiva = funcionService.listarTodas().get(indice);
            Sala sala = salaService.buscarPorId(funcionActiva.getIdSala());

            // limpio el mapa anterior y le pongo un grid del tamano de la sala
            panelMapa.removeAll();
            panelMapa.setLayout(new GridLayout(sala.getFilas(), sala.getColumnas(), 5, 5));

            // recorro cada celda de la matriz fila/columna
            for (int f = 0; f < sala.getFilas(); f++) {
                char letra = (char) ('A' + f); // 0 -> A, 1 -> B...
                for (int c = 1; c <= sala.getColumnas(); c++) {
                    // OJO: declaro como final porque la variable se usa dentro
                    // del ActionListener (clase anonima)
                    final String codigo = letra + "" + c;

                    JButton btn = new JButton(codigo);
                    btn.setFont(new Font("Arial", Font.PLAIN, 10));

                    if (funcionActiva.asientoDisponible(codigo)) {
                        // libre: verde y clickeable
                        btn.setBackground(Color.GREEN);
                        btn.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                asientoSeleccionado = codigo;
                                areaResumen.setText("Asiento seleccionado: " + codigo);
                            }
                        });
                    } else {
                        // ocupado: rojo y deshabilitado
                        btn.setBackground(Color.RED);
                        btn.setEnabled(false);
                    }

                    panelMapa.add(btn);
                }
            }

            // revalidate + repaint = vuelve a calcular el layout y a dibujar
            panelMapa.revalidate();
            panelMapa.repaint();
            asientoSeleccionado = null;
            areaResumen.setText("Selecciona un asiento verde.");

        } catch (CineException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // procesa la venta:
    //   - si hay cliente registrado, uso SUS datos (nombre + categoria automatica)
    //   - si no, uso lo escrito en los campos de la derecha
    private void vender() {

        if (funcionActiva == null) {
            JOptionPane.showMessageDialog(this, "Carga primero el mapa de una funcion.");
            return;
        }

        if (asientoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un asiento.");
            return;
        }

        String categoria = campoCategoria.getText();
        String nombre = campoNombre.getText();
        int idCliente = 0;

        // el indice 0 del combo es "(Sin registrar)", asi que solo si es > 0
        int idxCliente = comboClientes.getSelectedIndex();
        if (idxCliente > 0) {
            // -1 para descontar el primer elemento del combo
            Cliente cli = clienteService.listarTodos().get(idxCliente - 1);
            idCliente = cli.getIdCliente();
            nombre = cli.getNombre();
            categoria = cli.getCategoriaAutomatica();
        }

        if (nombre.trim().equals("")) {
            JOptionPane.showMessageDialog(this, "Ingresa el nombre del cliente o selecciona uno.");
            return;
        }

        try {
            Boleto b = ventaService.venderBoleto(funcionActiva.getIdFuncion(),
                    idCliente, asientoSeleccionado, categoria, nombre);
            String ticket = ventaService.generarTicket(b);
            areaResumen.setText(ticket);
            JOptionPane.showMessageDialog(this, "Boleto vendido!\n" + ticket);
            cargarMapa(); // refresco para que el asiento aparezca ocupado

        } catch (CineException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
