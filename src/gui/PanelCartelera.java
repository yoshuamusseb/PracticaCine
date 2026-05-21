package gui;

import models.Pelicula;
import services.CarteleraService;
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

// Pestana de Cartelera. Muestra la lista de peliculas y los botones para
// agregar/eliminar/cambiar estado (estos ultimos solo si es admin).
public class PanelCartelera extends JPanel {

    private CarteleraService carteleraService;
    private boolean esAdmin;

    // el modelo es lo que "alimenta" a la JList con los textos a mostrar
    private DefaultListModel<String> modeloLista;
    private JList<String> listaPeliculas;

    private JButton botonRefrescar;
    private JButton botonAgregar;
    private JButton botonEliminar;
    private JButton botonActivar;

    public PanelCartelera(CarteleraService carteleraService, boolean esAdmin) {
        this.carteleraService = carteleraService;
        this.esAdmin = esAdmin;

        setLayout(new BorderLayout(10, 10));
        crearComponentes();
        cargarPeliculas();
    }

    private void crearComponentes() {

        JLabel titulo = new JLabel("Cartelera de Peliculas");

        modeloLista = new DefaultListModel<>();
        listaPeliculas = new JList<>(modeloLista);
        // envuelvo la lista en un JScrollPane para que tenga scroll si crece
        JScrollPane scroll = new JScrollPane(listaPeliculas);

        JPanel panelBotones = new JPanel(new FlowLayout());

        botonRefrescar = new JButton("Refrescar");
        panelBotones.add(botonRefrescar);

        // los botones de modificacion solo para admin
        if (esAdmin) {
            botonAgregar = new JButton("Agregar Pelicula");
            botonEliminar = new JButton("Eliminar");
            botonActivar = new JButton("Activar/Desactivar");
            panelBotones.add(botonAgregar);
            panelBotones.add(botonEliminar);
            panelBotones.add(botonActivar);
        }

        add(titulo, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        botonRefrescar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarPeliculas();
            }
        });

        if (esAdmin) {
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

            botonActivar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    cambiarEstadoSeleccionada();
                }
            });
        }
    }

    // refresca la lista visual con lo que hay en el service
    private void cargarPeliculas() {
        modeloLista.clear();
        ArrayList<Pelicula> lista = carteleraService.listarTodas();
        for (Pelicula p : lista) {
            modeloLista.addElement(p.toString());
        }
    }

    // dialogo con los campos para crear una pelicula nueva
    private void abrirDialogoAgregar() {

        JTextField campoId = new JTextField();
        JTextField campoTitulo = new JTextField();
        JTextField campoSinopsis = new JTextField();
        JTextField campoDuracion = new JTextField();
        JTextField campoIdioma = new JTextField();
        JTextField campoGenero = new JTextField();
        JTextField campoClasif = new JTextField();
        JTextField campoDirector = new JTextField();

        JPanel panel = new JPanel(new GridLayout(8, 2, 5, 5));
        panel.add(new JLabel("ID:")); panel.add(campoId);
        panel.add(new JLabel("Titulo:")); panel.add(campoTitulo);
        panel.add(new JLabel("Sinopsis:")); panel.add(campoSinopsis);
        panel.add(new JLabel("Duracion (min):")); panel.add(campoDuracion);
        panel.add(new JLabel("Idioma:")); panel.add(campoIdioma);
        panel.add(new JLabel("Genero:")); panel.add(campoGenero);
        panel.add(new JLabel("Clasificacion:")); panel.add(campoClasif);
        panel.add(new JLabel("Director:")); panel.add(campoDirector);

        // showConfirmDialog muestra ese panel adentro de una ventana modal
        int resp = JOptionPane.showConfirmDialog(this, panel, "Nueva Pelicula",
                JOptionPane.OK_CANCEL_OPTION);

        if (resp != JOptionPane.OK_OPTION) return;

        try {
            int id = Integer.parseInt(campoId.getText());
            String titulo = campoTitulo.getText();
            String sinopsis = campoSinopsis.getText();
            int duracion = Integer.parseInt(campoDuracion.getText());
            String idioma = campoIdioma.getText();
            String genero = campoGenero.getText();
            String clasif = campoClasif.getText();
            String director = campoDirector.getText();

            if (!Validador.textoValido(titulo)) {
                JOptionPane.showMessageDialog(this, "El titulo no puede estar vacio.");
                return;
            }

            Pelicula nueva = new Pelicula(id, titulo, sinopsis, duracion, idioma, genero, clasif, director);
            carteleraService.agregarPelicula(nueva);
            cargarPeliculas();
            JOptionPane.showMessageDialog(this, "Pelicula agregada.");

        } catch (NumberFormatException ex) {
            // si ID o duracion no son numeros
            JOptionPane.showMessageDialog(this, "ID y Duracion deben ser numeros.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarSeleccionada() {
        int indice = listaPeliculas.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una pelicula primero.");
            return;
        }

        Pelicula p = carteleraService.listarTodas().get(indice);

        // pido confirmacion para no borrar sin querer
        int conf = JOptionPane.showConfirmDialog(this,
                "Eliminar pelicula '" + p.getTitulo() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            carteleraService.eliminarPelicula(p.getIdPelicula());
            cargarPeliculas();
            JOptionPane.showMessageDialog(this, "Eliminada.");
        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // invierte el estado: si esta activa la desactiva y viceversa
    private void cambiarEstadoSeleccionada() {
        int indice = listaPeliculas.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una pelicula primero.");
            return;
        }

        Pelicula p = carteleraService.listarTodas().get(indice);
        try {
            carteleraService.cambiarEstado(p.getIdPelicula(), !p.isActiva());
            cargarPeliculas();
        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
