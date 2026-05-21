package gui;

import models.Funcion;
import models.Pelicula;
import models.Sala;
import services.CarteleraService;
import services.FuncionService;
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

// Pestana de Funciones (peliculas programadas).
// Al listar muestro el titulo de la pelicula y el nombre de la sala para
// que se entienda de un vistazo, en lugar de solo ver IDs.
public class PanelFunciones extends JPanel {

    // necesito los tres servicios para poder enriquecer la info
    private FuncionService funcionService;
    private CarteleraService carteleraService;
    private SalaService salaService;

    private DefaultListModel<String> modeloLista;
    private JList<String> listaFunciones;
    private JButton botonRefrescar;
    private JButton botonAgregar;
    private JButton botonEliminar;

    public PanelFunciones(FuncionService funcionService, CarteleraService carteleraService, SalaService salaService) {
        this.funcionService = funcionService;
        this.carteleraService = carteleraService;
        this.salaService = salaService;

        setLayout(new BorderLayout(10, 10));
        crearComponentes();
        cargarFunciones();
    }

    private void crearComponentes() {

        JLabel titulo = new JLabel("Funciones Programadas");

        modeloLista = new DefaultListModel<>();
        listaFunciones = new JList<>(modeloLista);
        JScrollPane scroll = new JScrollPane(listaFunciones);

        botonRefrescar = new JButton("Refrescar");
        botonAgregar = new JButton("Agregar Funcion");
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
            public void actionPerformed(ActionEvent e) { cargarFunciones(); }
        });

        botonAgregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { abrirDialogoAgregar(); }
        });

        botonEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { eliminarSeleccionada(); }
        });
    }

    private void cargarFunciones() {
        modeloLista.clear();
        ArrayList<Funcion> lista = funcionService.listarTodas();
        for (Funcion f : lista) {
            try {
                Pelicula p = carteleraService.buscarPorId(f.getIdPelicula());
                Sala s = salaService.buscarPorId(f.getIdSala());
                modeloLista.addElement(f.toString() + " | " + p.getTitulo() + " en " + s.getNombre());
            } catch (CineException e) {
                // si la pelicula o sala fueron borradas, muestro solo la funcion
                modeloLista.addElement(f.toString());
            }
        }
    }

    private void abrirDialogoAgregar() {

        JTextField campoId = new JTextField();
        JTextField campoIdPel = new JTextField();
        JTextField campoIdSala = new JTextField();
        JTextField campoFecha = new JTextField();
        JTextField campoHora = new JTextField();

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("ID Funcion:")); panel.add(campoId);
        panel.add(new JLabel("ID Pelicula:")); panel.add(campoIdPel);
        panel.add(new JLabel("ID Sala:")); panel.add(campoIdSala);
        panel.add(new JLabel("Fecha (dd/MM/yyyy):")); panel.add(campoFecha);
        panel.add(new JLabel("Hora (HH:mm):")); panel.add(campoHora);

        int resp = JOptionPane.showConfirmDialog(this, panel, "Nueva Funcion",
                JOptionPane.OK_CANCEL_OPTION);

        if (resp != JOptionPane.OK_OPTION) return;

        try {
            int id = Integer.parseInt(campoId.getText());
            int idPel = Integer.parseInt(campoIdPel.getText());
            int idSala = Integer.parseInt(campoIdSala.getText());
            String fecha = campoFecha.getText();
            String hora = campoHora.getText();

            if (!Validador.fechaValida(fecha)) {
                JOptionPane.showMessageDialog(this, "Fecha invalida. Formato dd/MM/yyyy.");
                return;
            }
            if (!Validador.horaValida(hora)) {
                JOptionPane.showMessageDialog(this, "Hora invalida. Formato HH:mm.");
                return;
            }

            Funcion nueva = new Funcion(id, idPel, idSala, fecha, hora);
            // adentro de agregarFuncion se valida el traslape de horarios
            funcionService.agregarFuncion(nueva);
            cargarFunciones();
            JOptionPane.showMessageDialog(this, "Funcion agregada.");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Los IDs deben ser numeros.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarSeleccionada() {
        int indice = listaFunciones.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una funcion primero.");
            return;
        }

        Funcion f = funcionService.listarTodas().get(indice);
        int conf = JOptionPane.showConfirmDialog(this,
                "Eliminar funcion ID " + f.getIdFuncion() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            funcionService.eliminarFuncion(f.getIdFuncion());
            cargarFunciones();
        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
