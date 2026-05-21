package gui;

import models.Sala;
import services.SalaService;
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

// Pestana de Salas. Mismo patron que PanelCartelera (lista + dialogo + botones).
public class PanelSalas extends JPanel {

    private SalaService salaService;
    private DefaultListModel<String> modeloLista;
    private JList<String> listaSalas;
    private JButton botonRefrescar;
    private JButton botonAgregar;
    private JButton botonEliminar;

    public PanelSalas(SalaService salaService) {
        this.salaService = salaService;
        setLayout(new BorderLayout(10, 10));
        crearComponentes();
        cargarSalas();
    }

    private void crearComponentes() {

        JLabel titulo = new JLabel("Salas del Cine");

        modeloLista = new DefaultListModel<>();
        listaSalas = new JList<>(modeloLista);
        JScrollPane scroll = new JScrollPane(listaSalas);

        botonRefrescar = new JButton("Refrescar");
        botonAgregar = new JButton("Agregar Sala");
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
            public void actionPerformed(ActionEvent e) {
                cargarSalas();
            }
        });

        botonAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirDialogoAgregar();
            }
        });

        botonEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarSeleccionada();
            }
        });
    }

    private void cargarSalas() {
        modeloLista.clear();
        ArrayList<Sala> lista = salaService.listarTodas();
        for (Sala s : lista) {
            modeloLista.addElement(s.toString());
        }
    }

    private void abrirDialogoAgregar() {

        JTextField campoId = new JTextField();
        JTextField campoNombre = new JTextField();
        JTextField campoFilas = new JTextField();
        JTextField campoColumnas = new JTextField();
        JTextField campoTipo = new JTextField();

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("ID:")); panel.add(campoId);
        panel.add(new JLabel("Nombre:")); panel.add(campoNombre);
        panel.add(new JLabel("Filas:")); panel.add(campoFilas);
        panel.add(new JLabel("Columnas:")); panel.add(campoColumnas);
        panel.add(new JLabel("Tipo (2D/3D/Dolby):")); panel.add(campoTipo);

        int resp = JOptionPane.showConfirmDialog(this, panel, "Nueva Sala",
                JOptionPane.OK_CANCEL_OPTION);

        if (resp != JOptionPane.OK_OPTION) return;

        try {
            int id = Integer.parseInt(campoId.getText());
            String nombre = campoNombre.getText();
            int filas = Integer.parseInt(campoFilas.getText());
            int columnas = Integer.parseInt(campoColumnas.getText());
            String tipo = campoTipo.getText();

            if (!Validador.numeroPositivo(filas) || !Validador.numeroPositivo(columnas)) {
                JOptionPane.showMessageDialog(this, "Filas y columnas deben ser positivas.");
                return;
            }

            Sala nueva = new Sala(id, nombre, filas, columnas, tipo);
            salaService.agregarSala(nueva);
            cargarSalas();
            JOptionPane.showMessageDialog(this, "Sala agregada.");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID, Filas y Columnas deben ser numeros.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarSeleccionada() {
        int indice = listaSalas.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una sala primero.");
            return;
        }

        Sala s = salaService.listarTodas().get(indice);
        int conf = JOptionPane.showConfirmDialog(this,
                "Eliminar sala '" + s.getNombre() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            salaService.eliminarSala(s.getIdSala());
            cargarSalas();
        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
