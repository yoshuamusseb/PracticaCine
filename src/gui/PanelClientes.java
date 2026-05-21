package gui;

import models.Cliente;
import services.ClienteService;
import utils.CineException;
import utils.Validador;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

// Pestana de Clientes registrados.
// Practicamente igual a PanelSalas, lo unico distinto es que al agregar
// el ID se asigna solo con clienteService.siguienteId().
public class PanelClientes extends JPanel {

    private ClienteService clienteService;
    private DefaultListModel<String> modeloLista;
    private JList<String> listaClientes;
    private JButton botonRefrescar;
    private JButton botonAgregar;
    private JButton botonEliminar;

    public PanelClientes(ClienteService clienteService) {
        this.clienteService = clienteService;
        setLayout(new BorderLayout(10, 10));
        crearComponentes();
        cargarClientes();
    }

    private void crearComponentes() {

        JLabel titulo = new JLabel("Clientes registrados");

        modeloLista = new DefaultListModel<>();
        listaClientes = new JList<>(modeloLista);
        JScrollPane scroll = new JScrollPane(listaClientes);

        botonRefrescar = new JButton("Refrescar");
        botonAgregar = new JButton("Agregar Cliente");
        botonEliminar = new JButton("Eliminar");

        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.add(botonRefrescar);
        panelBotones.add(botonAgregar);
        panelBotones.add(botonEliminar);

        add(titulo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        botonRefrescar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { cargarClientes(); }
        });

        botonAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { abrirDialogoAgregar(); }
        });

        botonEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { eliminarSeleccionado(); }
        });
    }

    private void cargarClientes() {
        modeloLista.clear();
        ArrayList<Cliente> lista = clienteService.listarTodos();
        for (Cliente c : lista) {
            modeloLista.addElement(c.toString());
        }
    }

    private void abrirDialogoAgregar() {

        JTextField campoNombre = new JTextField();
        JTextField campoTelefono = new JTextField();
        JTextField campoEmail = new JTextField();
        JTextField campoEdad = new JTextField();

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Nombre:")); panel.add(campoNombre);
        panel.add(new JLabel("Telefono:")); panel.add(campoTelefono);
        panel.add(new JLabel("Email:")); panel.add(campoEmail);
        panel.add(new JLabel("Edad:")); panel.add(campoEdad);

        int resp = JOptionPane.showConfirmDialog(this, panel, "Nuevo Cliente",
                JOptionPane.OK_CANCEL_OPTION);

        if (resp != JOptionPane.OK_OPTION) return;

        try {
            String nombre = campoNombre.getText();
            String telefono = campoTelefono.getText();
            String email = campoEmail.getText();
            int edad = Integer.parseInt(campoEdad.getText());

            if (!Validador.textoValido(nombre)) {
                JOptionPane.showMessageDialog(this, "El nombre no puede estar vacio.");
                return;
            }
            if (edad < 0 || edad > 120) {
                JOptionPane.showMessageDialog(this, "Edad invalida.");
                return;
            }

            // ID automatico, no se lo pido al usuario
            int nuevoId = clienteService.siguienteId();
            Cliente nuevo = new Cliente(nuevoId, nombre, telefono, email, edad);
            clienteService.agregarCliente(nuevo);
            cargarClientes();
            JOptionPane.showMessageDialog(this, "Cliente agregado con ID " + nuevoId);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La edad debe ser un numero.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarSeleccionado() {
        int indice = listaClientes.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un cliente primero.");
            return;
        }

        Cliente c = clienteService.listarTodos().get(indice);
        int conf = JOptionPane.showConfirmDialog(this,
                "Eliminar cliente '" + c.getNombre() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            clienteService.eliminarCliente(c.getIdCliente());
            cargarClientes();
        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
