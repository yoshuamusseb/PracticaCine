package services;

import models.Boleto;
import models.Funcion;
import models.Sala;
import utils.CineException;
import utils.JsonHelper;

import java.util.ArrayList;

// El servicio mas importante: maneja la venta de boletos.
// Calcula precio, valida que el asiento este libre, crea el boleto,
// marca el asiento como ocupado y guarda todo.
//
// Reglas del negocio:
//   - Precios base: Nino 150, Adulto 250, Mayor 175
//   - Recargos por sala: 3D +50, Dolby +100
//   - Miercoles: 50% de descuento sobre el total
public class VentaService {

    private ArrayList<Boleto> boletos;
    private FuncionService funcionService;
    private SalaService salaService;

    // constantes de precios. static final = no cambian
    public static final double PRECIO_NINO = 150.0;
    public static final double PRECIO_ADULTO = 250.0;
    public static final double PRECIO_MAYOR = 175.0;

    public static final double RECARGO_3D = 50.0;
    public static final double RECARGO_DOLBY = 100.0;

    public VentaService(FuncionService funcionService, SalaService salaService) {
        this.boletos = JsonHelper.cargarBoletos();
        this.funcionService = funcionService;
        this.salaService = salaService;
    }

    // calcula el precio final aplicando recargo de sala y descuento de miercoles
    // ej: adulto en 3D un miercoles = (250 + 50) / 2 = 150
    public double calcularPrecio(String categoria, String tipoSala, String fecha) {

        double precio = 0.0;

        // precio base segun edad
        if (categoria.equalsIgnoreCase("Nino")) {
            precio = PRECIO_NINO;
        } else if (categoria.equalsIgnoreCase("Mayor")) {
            precio = PRECIO_MAYOR;
        } else {
            precio = PRECIO_ADULTO; // por defecto adulto
        }

        // recargo por tipo de sala
        if (tipoSala.equalsIgnoreCase("3D")) {
            precio += RECARGO_3D;
        } else if (tipoSala.equalsIgnoreCase("Dolby")) {
            precio += RECARGO_DOLBY;
        }

        // si es miercoles, mitad de precio
        if (esMiercoles(fecha)) {
            precio = precio / 2;
        }

        return precio;
    }

    // uso LocalDate de Java para no calcular el dia de la semana a mano
    private boolean esMiercoles(String fecha) {
        try {
            String[] partes = fecha.split("/");
            int dia = Integer.parseInt(partes[0]);
            int mes = Integer.parseInt(partes[1]);
            int anio = Integer.parseInt(partes[2]);
            java.time.LocalDate f = java.time.LocalDate.of(anio, mes, dia);
            return f.getDayOfWeek() == java.time.DayOfWeek.WEDNESDAY;
        } catch (Exception e) {
            return false;
        }
    }

    // sobrecarga: si no hay cliente registrado, idCliente = 0
    public Boleto venderBoleto(int idFuncion, String asiento, String categoria, String nombreCliente) throws CineException {
        return venderBoleto(idFuncion, 0, asiento, categoria, nombreCliente);
    }

    // version completa de venta:
    //   1. valida que la funcion exista
    //   2. valida que el asiento este libre
    //   3. valida que la sala no este llena
    //   4. calcula precio
    //   5. crea el boleto, lo guarda, marca el asiento como ocupado
    public Boleto venderBoleto(int idFuncion, int idCliente, String asiento, String categoria, String nombreCliente) throws CineException {

        Funcion funcion = funcionService.buscarPorId(idFuncion);

        if (!funcion.asientoDisponible(asiento)) {
            throw new CineException("El asiento " + asiento + " ya esta ocupado.");
        }

        Sala sala = salaService.buscarPorId(funcion.getIdSala());

        if (funcion.getAsientosOcupados().size() >= sala.getCapacidad()) {
            throw new CineException("La sala esta llena, no hay asientos disponibles.");
        }

        double precio = calcularPrecio(categoria, sala.getTipo(), funcion.getFecha());

        int nuevoId = generarIdBoleto();
        String fechaVenta = funcion.getFecha();
        Boleto b = new Boleto(nuevoId, idFuncion, idCliente, asiento, categoria, precio, fechaVenta, nombreCliente);

        funcion.ocuparAsiento(asiento);
        funcionService.guardarCambios();

        boletos.add(b);
        JsonHelper.guardarBoletos(boletos);

        return b;
    }

    // ID nuevo = max actual + 1
    private int generarIdBoleto() {
        int max = 0;
        for (Boleto b : boletos) {
            if (b.getIdBoleto() > max) max = b.getIdBoleto();
        }
        return max + 1;
    }

    // arma el mapa de asientos como texto plano (para consola)
    //   L = libre, X = ocupado
    //   las filas se etiquetan con letras (A, B, C...) y las columnas con numeros
    public String mapaAsientos(int idFuncion) throws CineException {

        Funcion funcion = funcionService.buscarPorId(idFuncion);
        Sala sala = salaService.buscarPorId(funcion.getIdSala());

        String mapa = "\n==== MAPA DE ASIENTOS - " + sala.getNombre() + " ====\n";
        mapa += "      ";

        // encabezado: numeros de columna
        for (int c = 1; c <= sala.getColumnas(); c++) {
            mapa += String.format("%3d ", c);
        }
        mapa += "\n";

        // por cada fila imprimo su letra y luego L/X por cada columna
        for (int f = 0; f < sala.getFilas(); f++) {
            char letra = (char) ('A' + f); // 0 -> A, 1 -> B, etc
            mapa += "  " + letra + "  ";
            for (int c = 1; c <= sala.getColumnas(); c++) {
                String codigo = letra + "" + c;
                if (funcion.asientoDisponible(codigo)) {
                    mapa += "  L ";
                } else {
                    mapa += "  X ";
                }
            }
            mapa += "\n";
        }

        mapa += "\n  L = Libre   X = Ocupado\n";
        return mapa;
    }

    public ArrayList<Boleto> listarTodos() {
        return boletos;
    }

    public ArrayList<Boleto> listarPorFuncion(int idFuncion) {
        ArrayList<Boleto> resultado = new ArrayList<>();
        for (Boleto b : boletos) {
            if (b.getIdFuncion() == idFuncion) resultado.add(b);
        }
        return resultado;
    }

    // arma el ticket en texto para imprimirlo o mostrarlo en pantalla
    public String generarTicket(Boleto b) {
        String ticket = "\n";
        ticket += "============================\n";
        ticket += "      CINE UNIROMANA\n";
        ticket += "============================\n";
        ticket += "Ticket #" + b.getIdBoleto() + "\n";
        ticket += "Cliente: " + b.getNombreCliente() + "\n";
        ticket += "Funcion: " + b.getIdFuncion() + "\n";
        ticket += "Asiento: " + b.getAsiento() + "\n";
        ticket += "Categoria: " + b.getCategoria() + "\n";
        ticket += "Precio: $" + b.getPrecio() + "\n";
        ticket += "Fecha: " + b.getFechaVenta() + "\n";
        ticket += "============================\n";
        ticket += "      Gracias por su compra\n";
        ticket += "============================\n";
        return ticket;
    }
}
