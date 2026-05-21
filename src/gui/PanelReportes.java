package gui;

import services.ReporteService;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// El panel mas simple: solo dos botones y un area de texto.
// Cada boton pide un reporte al service y muestra el resultado en el JTextArea.
public class PanelReportes extends JPanel {

    private ReporteService reporteService;
    private JTextArea areaTexto;
    private JButton botonGeneral;
    private JButton botonPeliculas;

    public PanelReportes(ReporteService reporteService) {
        this.reporteService = reporteService;
        setLayout(new BorderLayout(10, 10));
        crearComponentes();
    }

    private void crearComponentes() {

        areaTexto = new JTextArea();
        areaTexto.setEditable(false); // solo lectura
        JScrollPane scroll = new JScrollPane(areaTexto);

        botonGeneral = new JButton("Reporte General");
        botonPeliculas = new JButton("Estadisticas por Pelicula");

        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.add(botonGeneral);
        panelBotones.add(botonPeliculas);

        add(scroll, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        botonGeneral.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                areaTexto.setText(reporteService.reporteGeneral());
            }
        });

        botonPeliculas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                areaTexto.setText(reporteService.estadisticasPorPelicula());
            }
        });
    }
}
