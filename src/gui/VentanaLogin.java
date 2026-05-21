package gui;

import models.Persona;
import services.CarteleraService;
import services.ClienteService;
import services.FuncionService;
import services.LoginService;
import services.ReporteService;
import services.SalaService;
import services.VentaService;
import utils.CineException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Primera ventana de la GUI: pide usuario y contrasena.
// Si el login es correcto, abre VentanaPrincipal y se cierra a si misma.
// Extiende JFrame asi que la clase "es" una ventana.
public class VentanaLogin extends JFrame {

    // componentes visuales
    private JTextField campoUsuario;
    private JPasswordField campoContrasena; // oculta los caracteres con puntos
    private JButton botonEntrar;
    private JButton botonCancelar;

    // los servicios los recibo del Main y los voy a pasar despues
    // a la VentanaPrincipal asi todas las ventanas comparten los mismos datos
    private LoginService loginService;
    private CarteleraService carteleraService;
    private SalaService salaService;
    private FuncionService funcionService;
    private VentaService ventaService;
    private ReporteService reporteService;
    private ClienteService clienteService;

    public VentanaLogin(LoginService loginService, CarteleraService carteleraService,
                        SalaService salaService, FuncionService funcionService,
                        VentaService ventaService, ReporteService reporteService,
                        ClienteService clienteService) {
        this.loginService = loginService;
        this.carteleraService = carteleraService;
        this.salaService = salaService;
        this.funcionService = funcionService;
        this.ventaService = ventaService;
        this.reporteService = reporteService;
        this.clienteService = clienteService;

        configurarVentana();
        crearComponentes();
    }

    private void configurarVentana() {
        setTitle("Cine UNIROMANA - Login");
        setSize(400, 280);
        setLocationRelativeTo(null); // centra en la pantalla
        // DISPOSE_ON_CLOSE = al cerrar esta ventana, NO termina el programa
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void crearComponentes() {

        JLabel titulo = new JLabel("CINE UNIROMANA", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));

        // panel con grid de 2 filas x 2 columnas (etiqueta + campo)
        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 10, 10));
        panelCampos.add(new JLabel("Usuario:"));
        campoUsuario = new JTextField();
        panelCampos.add(campoUsuario);

        panelCampos.add(new JLabel("Contrasena:"));
        campoContrasena = new JPasswordField();
        panelCampos.add(campoContrasena);

        JPanel panelBotones = new JPanel();
        botonEntrar = new JButton("Iniciar Sesion");
        botonCancelar = new JButton("Cancelar");
        panelBotones.add(botonEntrar);
        panelBotones.add(botonCancelar);

        // BorderLayout divide en 5 zonas (NORTH, SOUTH, EAST, WEST, CENTER)
        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        panelCentro.add(titulo, BorderLayout.NORTH);
        panelCentro.add(panelCampos, BorderLayout.CENTER);
        panelCentro.add(panelBotones, BorderLayout.SOUTH);

        add(panelCentro, BorderLayout.CENTER);

        // listeners: que pasa cuando se hace click en cada boton
        botonEntrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                intentarLogin();
            }
        });

        botonCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // cierra esta ventana
            }
        });
    }

    private void intentarLogin() {
        String usuario = campoUsuario.getText();
        // JPasswordField devuelve un array de chars por seguridad,
        // lo convierto a String para usarlo comodo
        String contra = new String(campoContrasena.getPassword());

        if (usuario.isEmpty() || contra.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar usuario y contrasena.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Persona p = loginService.iniciarSesion(usuario, contra);
            JOptionPane.showMessageDialog(this, "Bienvenid@ " + p.getNombre() + " (" + p.getRol() + ")");

            // login OK -> abro la ventana principal con todos los servicios
            VentanaPrincipal principal = new VentanaPrincipal(p, carteleraService, salaService,
                    funcionService, ventaService, reporteService, clienteService);
            principal.setVisible(true);
            dispose(); // cierro la ventana de login

        } catch (CineException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
