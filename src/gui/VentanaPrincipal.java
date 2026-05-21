package gui;

import models.Administrador;
import models.Persona;
import services.CarteleraService;
import services.ClienteService;
import services.FuncionService;
import services.ReporteService;
import services.SalaService;
import services.VentaService;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;

// Ventana principal que aparece despues del login.
// Tiene una pestana por modulo (Cartelera, Ventas, Salas, etc).
// Las pestanas que se muestran dependen del rol:
//   - admin: todas
//   - cajero: solo cartelera y ventas
public class VentanaPrincipal extends JFrame {

    private Persona usuarioActivo;

    private CarteleraService carteleraService;
    private SalaService salaService;
    private FuncionService funcionService;
    private VentaService ventaService;
    private ReporteService reporteService;
    private ClienteService clienteService;

    public VentanaPrincipal(Persona usuarioActivo, CarteleraService carteleraService,
                            SalaService salaService, FuncionService funcionService,
                            VentaService ventaService, ReporteService reporteService,
                            ClienteService clienteService) {
        this.usuarioActivo = usuarioActivo;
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
        // muestro nombre y rol del usuario en el titulo
        setTitle("Cine UNIROMANA - " + usuarioActivo.getNombre() + " (" + usuarioActivo.getRol() + ")");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void crearComponentes() {

        JLabel etiquetaUsuario = new JLabel("Usuario: " + usuarioActivo.getNombre()
                + " | Rol: " + usuarioActivo.getRol(), SwingConstants.LEFT);
        etiquetaUsuario.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(etiquetaUsuario, BorderLayout.WEST);

        JTabbedPane pestanas = new JTabbedPane();

        // instanceof = chequea el tipo real del objeto en runtime (polimorfismo)
        boolean esAdmin = usuarioActivo instanceof Administrador;

        // pestanas que ven todos (admin y cajero)
        PanelCartelera panelCart = new PanelCartelera(carteleraService, esAdmin);
        PanelVentas panelVent = new PanelVentas(carteleraService, salaService, funcionService, ventaService, clienteService);

        pestanas.addTab("Cartelera", panelCart);
        pestanas.addTab("Ventas", panelVent);

        // pestanas extra solo para admin
        if (esAdmin) {
            PanelSalas panelSal = new PanelSalas(salaService);
            PanelFunciones panelFun = new PanelFunciones(funcionService, carteleraService, salaService);
            PanelClientes panelCli = new PanelClientes(clienteService);
            PanelReportes panelRep = new PanelReportes(reporteService);

            pestanas.addTab("Salas", panelSal);
            pestanas.addTab("Funciones", panelFun);
            pestanas.addTab("Clientes", panelCli);
            pestanas.addTab("Reportes", panelRep);
        }

        add(panelSuperior, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);
    }
}
