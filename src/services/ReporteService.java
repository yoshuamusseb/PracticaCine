package services;

import models.Boleto;
import models.Pelicula;
import utils.CineException;

import java.util.ArrayList;
import java.util.HashMap;

// Genera los reportes que ve el administrador.
// Necesita los otros tres servicios (ventas, funciones y cartelera) porque
// los reportes cruzan datos: boleto -> funcion -> pelicula.
public class ReporteService {

    private VentaService ventaService;
    private FuncionService funcionService;
    private CarteleraService carteleraService;

    public ReporteService(VentaService ventaService, FuncionService funcionService, CarteleraService carteleraService) {
        this.ventaService = ventaService;
        this.funcionService = funcionService;
        this.carteleraService = carteleraService;
    }

    // suma de precios de todos los boletos
    public double totalRecaudado() {
        double total = 0.0;
        for (Boleto b : ventaService.listarTodos()) {
            total += b.getPrecio();
        }
        return total;
    }

    public int totalBoletosVendidos() {
        return ventaService.listarTodos().size();
    }

    // reporte simple: cantidad total y dinero total
    public String reporteGeneral() {
        String reporte = "\n==== REPORTE GENERAL ====\n";
        reporte += "Boletos vendidos: " + totalBoletosVendidos() + "\n";
        reporte += "Total recaudado: $" + totalRecaudado() + "\n";
        reporte += "===========================\n";
        return reporte;
    }

    // desglose por pelicula: cuantos boletos vendio y cuanto recaudo cada una
    //
    // uso HashMap para acumular: la clave es el idPelicula y el valor el contador.
    // un HashMap es como un diccionario clave -> valor.
    public String estadisticasPorPelicula() {

        HashMap<Integer, Integer> contadores = new HashMap<>();
        HashMap<Integer, Double> recaudos = new HashMap<>();

        for (Boleto b : ventaService.listarTodos()) {
            try {
                // del boleto saco la funcion, y de la funcion la pelicula
                int idPelicula = funcionService.buscarPorId(b.getIdFuncion()).getIdPelicula();

                if (contadores.containsKey(idPelicula)) {
                    contadores.put(idPelicula, contadores.get(idPelicula) + 1);
                    recaudos.put(idPelicula, recaudos.get(idPelicula) + b.getPrecio());
                } else {
                    contadores.put(idPelicula, 1);
                    recaudos.put(idPelicula, b.getPrecio());
                }
            } catch (CineException e) {
                // si la funcion ya fue borrada, ignoro ese boleto
            }
        }

        String reporte = "\n==== ESTADISTICAS POR PELICULA ====\n";

        if (contadores.isEmpty()) {
            reporte += "No hay ventas registradas todavia.\n";
            return reporte;
        }

        // recorro las claves del map (los ids de peliculas)
        for (Integer idPel : contadores.keySet()) {
            try {
                Pelicula p = carteleraService.buscarPorId(idPel);
                reporte += p.getTitulo() + " -> Boletos: " + contadores.get(idPel)
                        + " | Recaudado: $" + recaudos.get(idPel) + "\n";
            } catch (CineException e) {
                reporte += "Pelicula ID " + idPel + " (no encontrada)\n";
            }
        }
        reporte += "====================================\n";
        return reporte;
    }
}
