package services;

import models.Pelicula;
import utils.CineException;
import utils.JsonHelper;

import java.util.ArrayList;

// Servicio que maneja todo lo de peliculas: agregar, listar, buscar,
// actualizar, eliminar y activar/desactivar (CRUD basico).
// Cada vez que se modifica algo, guardo la lista en el JSON para que persista.
public class CarteleraService {

    // copia en memoria de lo que esta en peliculas.json
    private ArrayList<Pelicula> peliculas;

    public CarteleraService() {
        // al instanciar el servicio cargo automaticamente los datos
        this.peliculas = JsonHelper.cargarPeliculas();
    }

    // agrega una pelicula validando que no exista ID repetido
    public void agregarPelicula(Pelicula p) throws CineException {
        if (p == null) throw new CineException("La pelicula no puede ser nula.");
        for (Pelicula pel : peliculas) {
            if (pel.getIdPelicula() == p.getIdPelicula()) {
                throw new CineException("Ya existe una pelicula con el ID " + p.getIdPelicula());
            }
        }
        peliculas.add(p);
        JsonHelper.guardarPeliculas(peliculas);
    }

    public ArrayList<Pelicula> listarTodas() {
        return peliculas;
    }

    // devuelve solo las que estan activas (en cartelera)
    public ArrayList<Pelicula> listarEnCartelera() {
        ArrayList<Pelicula> activas = new ArrayList<>();
        for (Pelicula p : peliculas) {
            if (p.isActiva()) activas.add(p);
        }
        return activas;
    }

    public Pelicula buscarPorId(int id) throws CineException {
        for (Pelicula p : peliculas) {
            if (p.getIdPelicula() == id) return p;
        }
        throw new CineException("No se encontro la pelicula con ID " + id);
    }

    // busqueda parcial por titulo, sin importar mayusculas
    // ej: "shrek" -> "Shrek 2", "Shrek 3"...
    public ArrayList<Pelicula> buscarPorTitulo(String titulo) {
        ArrayList<Pelicula> encontradas = new ArrayList<>();
        for (Pelicula p : peliculas) {
            if (p.getTitulo().toLowerCase().contains(titulo.toLowerCase())) {
                encontradas.add(p);
            }
        }
        return encontradas;
    }

    // reemplaza la pelicula del mismo ID con la version nueva
    public void actualizarPelicula(Pelicula p) throws CineException {
        for (int i = 0; i < peliculas.size(); i++) {
            if (peliculas.get(i).getIdPelicula() == p.getIdPelicula()) {
                peliculas.set(i, p);
                JsonHelper.guardarPeliculas(peliculas);
                return;
            }
        }
        throw new CineException("No se pudo actualizar, no existe el ID " + p.getIdPelicula());
    }

    public void eliminarPelicula(int id) throws CineException {
        for (int i = 0; i < peliculas.size(); i++) {
            if (peliculas.get(i).getIdPelicula() == id) {
                peliculas.remove(i);
                JsonHelper.guardarPeliculas(peliculas);
                return;
            }
        }
        throw new CineException("No se encontro la pelicula con ID " + id);
    }

    // en vez de borrar la pelicula, la "desactivo" para conservar el historial
    // (asi sus boletos vendidos siguen apareciendo en reportes)
    public void cambiarEstado(int id, boolean activa) throws CineException {
        Pelicula p = buscarPorId(id);
        p.setActiva(activa);
        JsonHelper.guardarPeliculas(peliculas);
    }
}
