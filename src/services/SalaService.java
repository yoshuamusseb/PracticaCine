package services;

import models.Sala;
import utils.CineException;
import utils.JsonHelper;

import java.util.ArrayList;

// CRUD de salas. Mismo patron que CarteleraService pero para Sala.
public class SalaService {

    private ArrayList<Sala> salas;

    public SalaService() {
        this.salas = JsonHelper.cargarSalas();
    }

    public void agregarSala(Sala s) throws CineException {
        if (s == null) throw new CineException("La sala no puede ser nula.");
        for (Sala existente : salas) {
            if (existente.getIdSala() == s.getIdSala()) {
                throw new CineException("Ya existe una sala con el ID " + s.getIdSala());
            }
        }
        salas.add(s);
        JsonHelper.guardarSalas(salas);
    }

    public ArrayList<Sala> listarTodas() {
        return salas;
    }

    public Sala buscarPorId(int id) throws CineException {
        for (Sala s : salas) {
            if (s.getIdSala() == id) return s;
        }
        throw new CineException("No se encontro la sala con ID " + id);
    }

    public void actualizarSala(Sala s) throws CineException {
        for (int i = 0; i < salas.size(); i++) {
            if (salas.get(i).getIdSala() == s.getIdSala()) {
                salas.set(i, s);
                JsonHelper.guardarSalas(salas);
                return;
            }
        }
        throw new CineException("No existe la sala con ID " + s.getIdSala());
    }

    public void eliminarSala(int id) throws CineException {
        for (int i = 0; i < salas.size(); i++) {
            if (salas.get(i).getIdSala() == id) {
                salas.remove(i);
                JsonHelper.guardarSalas(salas);
                return;
            }
        }
        throw new CineException("No se encontro la sala con ID " + id);
    }
}
