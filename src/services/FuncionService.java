package services;

import models.Funcion;
import models.Pelicula;
import utils.CineException;
import utils.JsonHelper;

import java.util.ArrayList;

// Servicio para gestionar las funciones programadas.
// Lo mas interesante: la validacion de TRASLAPES de horario.
// No se puede programar dos funciones en la misma sala si se solapan.
//
// Necesita el CarteleraService para saber la duracion de las peliculas
// (sin eso no puedo calcular cuando termina una funcion).
public class FuncionService {

    private ArrayList<Funcion> funciones;
    private CarteleraService carteleraService;

    // recibe el CarteleraService en el constructor (inyeccion de dependencias)
    public FuncionService(CarteleraService carteleraService) {
        this.funciones = JsonHelper.cargarFunciones();
        this.carteleraService = carteleraService;
    }

    // agrega una funcion validando todo:
    //  - ID unico
    //  - que la pelicula exista
    //  - que no se solape con otra funcion en la misma sala/fecha
    public void agregarFuncion(Funcion nueva) throws CineException {

        if (nueva == null) throw new CineException("La funcion no puede ser nula.");

        // ID unico
        for (Funcion f : funciones) {
            if (f.getIdFuncion() == nueva.getIdFuncion()) {
                throw new CineException("Ya existe una funcion con el ID " + nueva.getIdFuncion());
            }
        }

        // la pelicula tiene que existir (si no, buscarPorId lanza excepcion)
        Pelicula pel = carteleraService.buscarPorId(nueva.getIdPelicula());

        // traslapes solo me importan si comparten sala y fecha
        for (Funcion f : funciones) {
            if (f.getIdSala() == nueva.getIdSala() && f.getFecha().equals(nueva.getFecha())) {
                if (hayTraslape(f, nueva, pel.getDuracion())) {
                    throw new CineException("La funcion se traslapa con otra en la misma sala.");
                }
            }
        }

        funciones.add(nueva);
        JsonHelper.guardarFunciones(funciones);
    }

    // chequea si dos funciones se solapan
    // paso las horas a minutos del dia y calculo el fin de cada una sumando
    // la duracion de su pelicula. dos intervalos se cruzan si:
    //    inicioA < finB  Y  inicioB < finA
    private boolean hayTraslape(Funcion existente, Funcion nueva, int duracionNueva) {
        try {
            int inicioExist = horaAMinutos(existente.getHora());
            int inicioNueva = horaAMinutos(nueva.getHora());

            Pelicula pelExistente = carteleraService.buscarPorId(existente.getIdPelicula());
            int finExist = inicioExist + pelExistente.getDuracion();
            int finNueva = inicioNueva + duracionNueva;

            if (inicioNueva < finExist && inicioExist < finNueva) {
                return true;
            }
            return false;
        } catch (Exception e) {
            // si la fecha/hora vienen mal, mejor asumir que no hay traslape
            return false;
        }
    }

    // "17:30" -> 17*60 + 30 = 1050
    private int horaAMinutos(String hora) {
        String[] partes = hora.split(":");
        int h = Integer.parseInt(partes[0]);
        int m = Integer.parseInt(partes[1]);
        return h * 60 + m;
    }

    public ArrayList<Funcion> listarTodas() {
        return funciones;
    }

    // todas las funciones de una pelicula (para mostrar sus horarios)
    public ArrayList<Funcion> listarPorPelicula(int idPelicula) {
        ArrayList<Funcion> resultado = new ArrayList<>();
        for (Funcion f : funciones) {
            if (f.getIdPelicula() == idPelicula) resultado.add(f);
        }
        return resultado;
    }

    public Funcion buscarPorId(int id) throws CineException {
        for (Funcion f : funciones) {
            if (f.getIdFuncion() == id) return f;
        }
        throw new CineException("No se encontro la funcion con ID " + id);
    }

    public void eliminarFuncion(int id) throws CineException {
        for (int i = 0; i < funciones.size(); i++) {
            if (funciones.get(i).getIdFuncion() == id) {
                funciones.remove(i);
                JsonHelper.guardarFunciones(funciones);
                return;
            }
        }
        throw new CineException("No existe la funcion con ID " + id);
    }

    // lo llama VentaService cuando se vende un boleto, para guardar
    // la funcion con el asiento marcado como ocupado
    public void guardarCambios() {
        JsonHelper.guardarFunciones(funciones);
    }
}
